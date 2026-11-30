using System;
using System.Net;
using System.Net.Http;
using System.Reflection;
using System.Runtime.InteropServices;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>
    /// Cliente da API da ParceleCart.
    /// <para>
    /// O login acontece na primeira chamada e o token é renovado sozinho. Crie o cliente
    /// <b>uma vez</b> e reaproveite em toda a aplicação (ele é seguro para várias threads).
    /// </para>
    /// <example>
    /// <code>
    /// var parcelecart = new ParceleCartClient(new ParceleCartOptions
    /// {
    ///     ClientId = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_ID"),
    ///     ClientSecret = Environment.GetEnvironmentVariable("PARCELECART_CLIENT_SECRET"),
    ///     Environment = ParceleCartEnvironment.Sandbox,
    /// });
    /// var link = await parcelecart.PaymentLinks.CreateAsync(request);
    /// </code>
    /// </example>
    /// </summary>
    public class ParceleCartClient : IDisposable
    {
        /// <summary>Endereço do ambiente de testes.</summary>
        public const string SandboxUrl = "https://api-sandbox.parcelecart.com.br";

        /// <summary>Endereço do ambiente de produção.</summary>
        public const string ProductionUrl = "https://api.parcelecart.com.br";

        private readonly HttpClient _httpClient;
        private readonly bool _ownsHttpClient;

        /// <summary>Versão do SDK (a mesma do pacote NuGet), enviada no <c>User-Agent</c>.</summary>
        public static string SdkVersion { get; } = ReadVersion();

        /// <summary>Valor do cabeçalho <c>User-Agent</c> enviado em toda chamada.</summary>
        public static string UserAgent { get; } = "parcelecart-sdk-csharp/" + SdkVersion;

        /// <summary>Cria o cliente e confere as opções (erro claro antes de qualquer chamada).</summary>
        /// <param name="options">Credenciais, ambiente e ajustes.</param>
        /// <exception cref="ArgumentNullException">Sem opções.</exception>
        /// <exception cref="ArgumentException">Opção faltando ou inválida.</exception>
        public ParceleCartClient(ParceleCartOptions options)
        {
            if (options == null) throw new ArgumentNullException(nameof(options), "Informe as opções do cliente.");
            var clientId = options.ClientId;
            var clientSecret = options.ClientSecret;
            if (string.IsNullOrWhiteSpace(clientId)) throw new ArgumentException("Informe o ClientId.", nameof(options));
            if (string.IsNullOrWhiteSpace(clientSecret)) throw new ArgumentException("Informe o ClientSecret.", nameof(options));

            BaseUrl = ResolveBaseUrl(options);

            if (options.Timeout <= TimeSpan.Zero && options.Timeout != System.Threading.Timeout.InfiniteTimeSpan)
            {
                throw new ArgumentException("Timeout deve ser maior que zero.", nameof(options));
            }
            if (options.MaxRetries < 0) throw new ArgumentException("MaxRetries deve ser maior ou igual a zero.", nameof(options));
            if (options.HttpClient != null && options.HttpMessageHandler != null)
            {
                throw new ArgumentException("Informe HttpClient ou HttpMessageHandler, não os dois.", nameof(options));
            }

            Tls.EnableTls12OnNetFramework();

            if (options.HttpClient != null)
            {
                _httpClient = options.HttpClient;
                _ownsHttpClient = false;
            }
            else
            {
                var handler = options.HttpMessageHandler ?? CreateDefaultHandler();
                // O tempo máximo é controlado por requisição pelo SDK (opção Timeout).
                _httpClient = new HttpClient(handler, disposeHandler: options.HttpMessageHandler == null)
                {
                    Timeout = System.Threading.Timeout.InfiniteTimeSpan,
                };
                _ownsHttpClient = true;
            }

            var transport = new Transport(_httpClient, BaseUrl, options.Timeout, options.MaxRetries, UserAgent, options.RetryDelay);

            // O segredo fica só nesta função de login: não vira propriedade do cliente.
            var tokens = new TokenManager(async cancellationToken =>
            {
                var spec = RequestSpec.Post("/v1/auth/login", new AuthLoginRequest { ClientId = clientId, ClientSecret = clientSecret }, authenticated: false);
                var response = await transport.SendAsync(spec, null, cancellationToken).ConfigureAwait(false);
                var login = Requester.Parse<AuthLoginResponse>(response, spec);
                if (string.IsNullOrEmpty(login?.Token))
                {
                    throw new AuthenticationException("ParceleCart não devolveu o token no login", response.Status);
                }
                return login.Token;
            });

            var requester = new Requester(transport, tokens);
            Auth = new AuthResource(requester);
            PaymentLinks = new PaymentLinksResource(requester);
            Charges = new ChargesResource(requester);
            Orders = new OrdersResource(requester);
            Sales = new SalesResource(requester);
            Receivables = new ReceivablesResource(requester);
            Simulator = new SimulatorResource(requester);
        }

        /// <summary>Endereço da API usado por este cliente.</summary>
        public string BaseUrl { get; }

        /// <summary>Autenticação manual (opcional: o cliente já cuida do token).</summary>
        public AuthResource Auth { get; }

        /// <summary>Links de pagamento.</summary>
        public PaymentLinksResource PaymentLinks { get; }

        /// <summary>Cobranças: cartão de crédito, Pix QR Code e Bolepix.</summary>
        public ChargesResource Charges { get; }

        /// <summary>Pedidos.</summary>
        public OrdersResource Orders { get; }

        /// <summary>Vendas.</summary>
        public SalesResource Sales { get; }

        /// <summary>Recebíveis.</summary>
        public ReceivablesResource Receivables { get; }

        /// <summary>Simulador de taxas.</summary>
        public SimulatorResource Simulator { get; }

        /// <summary>Libera o <see cref="HttpClient"/> criado pelo SDK (o injetado pela aplicação não é descartado).</summary>
        public void Dispose()
        {
            Dispose(true);
            GC.SuppressFinalize(this);
        }

        /// <summary>Libera os recursos.</summary>
        /// <param name="disposing"><c>true</c> quando chamado por <see cref="Dispose()"/>.</param>
        protected virtual void Dispose(bool disposing)
        {
            if (disposing && _ownsHttpClient) _httpClient.Dispose();
        }

        /// <summary>Texto seguro para log: só o endereço (sem segredo nem token).</summary>
        public override string ToString() => $"ParceleCartClient({BaseUrl})";

        private static string ResolveBaseUrl(ParceleCartOptions options)
        {
            if (options.BaseUrl != null)
            {
                var text = options.BaseUrl.Trim();
                if (!Uri.TryCreate(text, UriKind.Absolute, out var uri) || (uri.Scheme != "http" && uri.Scheme != "https"))
                {
                    throw new ArgumentException("BaseUrl deve começar com http:// ou https://.", nameof(options));
                }
                return text.TrimEnd('/');
            }
            switch (options.Environment)
            {
                case null:
                    throw new ArgumentException("Informe o Environment: Sandbox ou Production.", nameof(options));
                case ParceleCartEnvironment.Sandbox:
                    return SandboxUrl;
                case ParceleCartEnvironment.Production:
                    return ProductionUrl;
                default:
                    throw new ArgumentException("Environment inválido: use Sandbox ou Production.", nameof(options));
            }
        }

        // Redirecionamento nunca é seguido: um 307 reenviaria o corpo (dados do cartão) para outro
        // endereço. A resposta 3xx vira ParceleCartException com o status.
        private static HttpMessageHandler CreateDefaultHandler()
        {
#if NET8_0_OR_GREATER
            return new SocketsHttpHandler
            {
                AllowAutoRedirect = false,
                // Renova as conexões de tempos em tempos (respeita mudança de DNS num cliente de vida longa).
                PooledConnectionLifetime = TimeSpan.FromMinutes(5),
                AutomaticDecompression = DecompressionMethods.GZip | DecompressionMethods.Deflate,
            };
#else
            var handler = new HttpClientHandler { AllowAutoRedirect = false };
            if (handler.SupportsAutomaticDecompression)
            {
                handler.AutomaticDecompression = DecompressionMethods.GZip | DecompressionMethods.Deflate;
            }
            return handler;
#endif
        }

        private static string ReadVersion()
        {
            var assembly = typeof(ParceleCartClient).GetTypeInfo().Assembly;
            var informational = assembly.GetCustomAttribute<AssemblyInformationalVersionAttribute>()?.InformationalVersion;
            var version = string.IsNullOrEmpty(informational) ? assembly.GetName().Version?.ToString(3) ?? "0.0.0" : informational;
            var plus = version.IndexOf('+');
            return plus >= 0 ? version.Substring(0, plus) : version;
        }
    }

    /// <summary>TLS 1.2 no .NET Framework.</summary>
    internal static class Tls
    {
        /// <summary>
        /// .NET Framework antigo (ou app compilado para 4.6.x) pode não oferecer TLS 1.2, e a API
        /// recusa versões anteriores. Acrescenta TLS 1.2 ao que já estiver ligado (ver
        /// <see cref="WithTls12"/>). Fora do .NET Framework não faz nada.
        /// </summary>
        public static void EnableTls12OnNetFramework()
        {
#if NETFRAMEWORK || NETSTANDARD2_0
            try
            {
#if NETSTANDARD2_0
                // O build netstandard2.0 também roda fora do .NET Framework (ex.: .NET 5–9): confere antes.
                // O build net462 já é .NET Framework (e o RuntimeInformation nem existe no 4.6.2).
                if (!RuntimeInformation.FrameworkDescription.StartsWith(".NET Framework", StringComparison.OrdinalIgnoreCase)) return;
#endif
                var current = ServicePointManager.SecurityProtocol;
                var wanted = WithTls12(current);
                if (wanted != current) ServicePointManager.SecurityProtocol = wanted;
            }
            catch (NotSupportedException)
            {
                // Plataforma sem ServicePointManager configurável (inclui PlatformNotSupportedException):
                // segue com o padrão dela.
            }
#endif
        }

        /// <summary>
        /// Protocolos que o processo deve usar:
        /// <list type="bullet">
        /// <item><c>SystemDefault</c> (0, padrão do .NET Framework 4.7+): não mexe; quem escolhe é o
        /// Windows (fixar TLS 1.2 desligaria o TLS 1.3 do processo inteiro).</item>
        /// <item>Lista fixa sem TLS 1.2 (app compilado para 4.5/4.6): acrescenta TLS 1.2.</item>
        /// <item>Lista que já tem TLS 1.2: não mexe.</item>
        /// </list>
        /// </summary>
        internal static SecurityProtocolType WithTls12(SecurityProtocolType current)
        {
            if (current == 0 || (current & SecurityProtocolType.Tls12) != 0) return current;
            return current | SecurityProtocolType.Tls12;
        }
    }
}

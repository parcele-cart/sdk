using System;
using System.Collections.Generic;
using System.Globalization;
using System.IO;
using System.Net;
using System.Net.Http;
using System.Net.Http.Headers;
using System.Net.Sockets;
using System.Text;
using System.Threading;
using System.Threading.Tasks;
using Newtonsoft.Json;
using Newtonsoft.Json.Linq;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>Uma requisição para a API.</summary>
    internal sealed class RequestSpec
    {
        private RequestSpec(HttpMethod method, string path, QueryString query, object body, bool authenticated)
        {
            Method = method;
            Path = path;
            Query = query;
            Body = body;
            Authenticated = authenticated;
        }

        public HttpMethod Method { get; }

        /// <summary>Caminho a partir da raiz da API, já com os parâmetros de caminho codificados.</summary>
        public string Path { get; }

        public QueryString Query { get; }

        /// <summary>Objeto enviado como JSON; <c>null</c> = sem corpo.</summary>
        public object Body { get; }

        /// <summary><c>false</c> só nas rotas de autenticação, que não levam <c>Authorization</c>.</summary>
        public bool Authenticated { get; }

        public static RequestSpec Get(string path, QueryString query = null) =>
            new RequestSpec(HttpMethod.Get, path, query, null, true);

        public static RequestSpec Post(string path, object body = null, bool authenticated = true) =>
            new RequestSpec(HttpMethod.Post, path, null, body, authenticated);
    }

    /// <summary>Resposta 2xx: status e corpo bruto.</summary>
    internal sealed class ApiResponse
    {
        public ApiResponse(int status, string body)
        {
            Status = status;
            Body = body;
        }

        public int Status { get; }

        public string Body { get; }
    }

    /// <summary>
    /// Envia requisições: tempo máximo, retentativas de <c>GET</c> e tradução de erros.
    /// Não conhece o login; só recebe o token pronto.
    /// </summary>
    internal sealed class Transport
    {
        private readonly HttpClient _http;
        private readonly string _baseUrl;
        private readonly TimeSpan _timeout;
        private readonly int _maxRetries;
        private readonly string _userAgent;
        private readonly Func<TimeSpan, CancellationToken, Task> _delay;
        private readonly Random _random = new Random();

        public Transport(
            HttpClient http,
            string baseUrl,
            TimeSpan timeout,
            int maxRetries,
            string userAgent,
            Func<TimeSpan, CancellationToken, Task> delay = null)
        {
            _http = http;
            _baseUrl = baseUrl.TrimEnd('/');
            _timeout = timeout;
            _maxRetries = maxRetries;
            _userAgent = userAgent;
            _delay = delay ?? Task.Delay;
        }

        /// <summary>Status que justificam repetir um <c>GET</c>.</summary>
        private static bool IsRetryable(int status) => status == 429 || status == 502 || status == 503 || status == 504;

        /// <summary>Espera da retentativa: 0,5 s, 1 s, 2 s…, com variação de ±20%.</summary>
        private TimeSpan Backoff(int attempt)
        {
            double jitter;
            lock (_random) jitter = 0.8 + _random.NextDouble() * 0.4;
            return TimeSpan.FromMilliseconds(500 * Math.Pow(2, attempt) * jitter);
        }

        public Uri BuildUri(RequestSpec spec)
        {
            return new Uri(_baseUrl + spec.Path + (spec.Query?.ToString() ?? string.Empty), UriKind.Absolute);
        }

        public async Task<ApiResponse> SendAsync(RequestSpec spec, string token, CancellationToken cancellationToken)
        {
            var uri = BuildUri(spec);
            // Serializa antes de qualquer chamada: erro no corpo (ex.: enum Unknown) não chega à rede.
            var payload = spec.Body == null ? null : Encoding.UTF8.GetBytes(Json.Serialize(spec.Body));
            // POST nunca é repetido aqui: repetir uma cobrança pode cobrar duas vezes.
            var retries = spec.Method == HttpMethod.Get ? _maxRetries : 0;

            for (var attempt = 0; ; attempt++)
            {
                cancellationToken.ThrowIfCancellationRequested();
                int status;
                string text;
                Exception failure = null;
                var timedOut = false;

                using (var request = BuildRequest(spec.Method, uri, payload, token))
                using (var timeout = CancellationTokenSource.CreateLinkedTokenSource(cancellationToken))
                {
                    timeout.CancelAfter(_timeout);
                    status = 0;
                    text = null;
                    try
                    {
                        using (var response = await _http.SendAsync(request, HttpCompletionOption.ResponseContentRead, timeout.Token).ConfigureAwait(false))
                        {
                            status = (int)response.StatusCode;
                            text = response.Content == null
                                ? string.Empty
                                : await response.Content.ReadAsStringAsync().ConfigureAwait(false);
                        }
                    }
                    catch (OperationCanceledException ex) when (!cancellationToken.IsCancellationRequested)
                    {
                        // Tempo esgotado: o nosso ou o do HttpClient injetado. Cancelamento de quem chamou passa direto.
                        failure = ex;
                        timedOut = true;
                    }
                    catch (Exception ex) when (IsNetworkFailure(ex))
                    {
                        failure = ex;
                    }
                }

                if (failure != null)
                {
                    if (attempt < retries)
                    {
                        await _delay(Backoff(attempt), cancellationToken).ConfigureAwait(false);
                        continue;
                    }
                    throw timedOut
                        ? new ConnectionException($"Sem resposta da ParceleCart em {FormatSeconds(_timeout)} s", failure)
                        : new ConnectionException($"Não foi possível conectar à ParceleCart: {Describe(failure)}", failure);
                }

                if (IsRetryable(status) && attempt < retries)
                {
                    await _delay(Backoff(attempt), cancellationToken).ConfigureAwait(false);
                    continue;
                }

                if (status < 200 || status >= 300) throw ErrorFromResponse(status, text);
                return new ApiResponse(status, text ?? string.Empty);
            }
        }

        private HttpRequestMessage BuildRequest(HttpMethod method, Uri uri, byte[] payload, string token)
        {
            var request = new HttpRequestMessage(method, uri);
            request.Headers.Accept.Add(new MediaTypeWithQualityHeaderValue("application/json"));
            request.Headers.TryAddWithoutValidation("User-Agent", _userAgent);
            // .NET Framework manda "Expect: 100-continue" e espera antes do corpo; a API não precisa disso.
            request.Headers.ExpectContinue = false;
            if (token != null) request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
            if (payload != null)
            {
                var content = new ByteArrayContent(payload);
                content.Headers.ContentType = new MediaTypeHeaderValue("application/json");
                request.Content = content;
            }
            return request;
        }

        private static bool IsNetworkFailure(Exception ex) =>
            ex is HttpRequestException || ex is IOException || ex is WebException || ex is SocketException;

        /// <summary>Mensagem da falha com a causa mais interna (no .NET Framework é lá que aparece o TLS).</summary>
        private static string Describe(Exception ex)
        {
            var message = ex.Message;
            var inner = ex.GetBaseException();
            if (inner != ex && !string.IsNullOrEmpty(inner.Message) && !message.Contains(inner.Message))
            {
                message = $"{message} ({inner.Message})";
            }
            return message;
        }

        private static string FormatSeconds(TimeSpan timeout) =>
            timeout.TotalSeconds.ToString("0.###", CultureInfo.InvariantCulture);

        // ----------------------------------------------------------------- erros

        /// <summary>Monta o erro certo para uma resposta HTTP fora de 2xx.</summary>
        internal static ParceleCartException ErrorFromResponse(int status, string text)
        {
            var body = TryParse(text);
            var messages = ExtractMessages(body, text);
            string apiPath = null;
            if (body is JObject obj && obj["path"] is JValue pathValue && pathValue.Type == JTokenType.String)
            {
                apiPath = (string)pathValue;
            }
            var message = $"ParceleCart respondeu {status}" + (messages.Count > 0 ? ": " + string.Join("; ", messages) : string.Empty);
            var raw = string.IsNullOrEmpty(text) ? null : text;

            switch (status)
            {
                case 400:
                    return new BadRequestException(message, status, messages, apiPath, raw);
                case 401:
                    return new AuthenticationException(message, status, messages, apiPath, raw);
                case 404:
                    return new NotFoundException(message, status, messages, apiPath, raw);
                default:
                    return new ParceleCartException(message, status, messages, apiPath, raw);
            }
        }

        /// <summary>Lê o JSON sem converter textos de data (as mensagens ficam como vieram).</summary>
        internal static JToken TryParse(string text)
        {
            if (string.IsNullOrWhiteSpace(text)) return null;
            try
            {
                using (var reader = new JsonTextReader(new StringReader(text)) { DateParseHandling = DateParseHandling.None })
                {
                    var token = JToken.ReadFrom(reader);
                    while (reader.Read())
                    {
                        if (reader.TokenType != JsonToken.Comment) return null;
                    }
                    return token;
                }
            }
            catch (JsonException)
            {
                return null;
            }
        }

        /// <summary>Mensagens do envelope de erro da API (<c>message</c> em lista ou texto).</summary>
        internal static IReadOnlyList<string> ExtractMessages(JToken body, string text)
        {
            var result = new List<string>();
            if (body is JObject obj)
            {
                var message = obj["message"];
                if (message is JArray array)
                {
                    foreach (var item in array)
                    {
                        result.Add(item.Type == JTokenType.String ? (string)item : item.ToString(Formatting.None));
                    }
                    return result;
                }
                if (message != null && message.Type == JTokenType.String && ((string)message).Length > 0)
                {
                    result.Add((string)message);
                    return result;
                }
                var error = obj["error"];
                if (error != null && error.Type == JTokenType.String && ((string)error).Length > 0)
                {
                    result.Add((string)error);
                }
                return result;
            }

            string loose = null;
            if (body != null && body.Type == JTokenType.String) loose = (string)body;
            else if (body == null) loose = text;
            if (!string.IsNullOrWhiteSpace(loose))
            {
                var trimmed = loose.Trim();
                result.Add(trimmed.Length > 500 ? trimmed.Substring(0, 500) : trimmed);
            }
            return result;
        }
    }
}

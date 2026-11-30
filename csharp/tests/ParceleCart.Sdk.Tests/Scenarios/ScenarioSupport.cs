using System;
using System.Collections.Concurrent;
using System.Collections.Generic;
using System.Globalization;
using System.Linq;
using System.Threading.Tasks;
using Xunit;
using Xunit.Abstractions;
using Xunit.Sdk;

namespace ParceleCart.Sdk.Tests.Scenarios
{
    /// <summary>O que um cenário precisa para rodar (regras de ../../../scenarios/README.md).</summary>
    public enum ScenarioRequirement
    {
        /// <summary>Variáveis definidas e ambiente permitido ("Produção: sim").</summary>
        Enabled,

        /// <summary>Gera cobrança no banco: nunca em produção ("Produção: não").</summary>
        OutsideProduction,

        /// <summary>Cartão (E16, E17): ligado com PARCELECART_E2E_CARD=1 e nunca em produção.</summary>
        Card,

        /// <summary>Bolepix (E18): ligado com PARCELECART_E2E_BOLEPIX=1 e nunca em produção.</summary>
        Bolepix,
    }

    /// <summary>Configuração lida só das variáveis de ambiente (credenciais nunca no código).</summary>
    internal static class ScenarioSettings
    {
        private static string Env(string name)
        {
            var value = Environment.GetEnvironmentVariable(name);
            return string.IsNullOrWhiteSpace(value) ? null : value.Trim();
        }

        public static string ClientId => Env("PARCELECART_CLIENT_ID");
        public static string ClientSecret => Env("PARCELECART_CLIENT_SECRET");
        public static string EnvironmentName => Env("PARCELECART_ENVIRONMENT");
        public static string BaseUrl => Env("PARCELECART_BASE_URL");

        public static bool Configured => ClientId != null && ClientSecret != null && (BaseUrl != null || EnvironmentName != null);

        public static bool IsProduction => IsProductionTarget(EnvironmentName, BaseUrl);

        /// <summary>Host de produção da API.</summary>
        internal const string ProductionHost = "api.parcelecart.com.br";

        /// <summary>
        /// Produção = <c>PARCELECART_ENVIRONMENT=production</c> ou URL cujo host (sem maiúsculas,
        /// porta ou ponto final) é <c>api.parcelecart.com.br</c>. URL que não dá para ler, mas
        /// menciona o host, conta como produção (na dúvida, recusa).
        /// </summary>
        internal static bool IsProductionTarget(string environmentName, string baseUrl)
        {
            if (string.Equals(environmentName?.Trim(), "production", StringComparison.OrdinalIgnoreCase)) return true;
            if (string.IsNullOrWhiteSpace(baseUrl)) return false;
            if (!Uri.TryCreate(baseUrl.Trim(), UriKind.Absolute, out var uri))
            {
                return baseUrl.IndexOf(ProductionHost, StringComparison.OrdinalIgnoreCase) >= 0;
            }
            var host = uri.Host.ToLowerInvariant().TrimEnd('.');
            return host == ProductionHost;
        }

        public static bool ProductionBlocked => IsProduction && Env("PARCELECART_E2E_ALLOW_PRODUCTION") != "1";

        /// <summary>Por que o cenário não roda; <c>null</c> = roda.</summary>
        public static string SkipReason(ScenarioRequirement requirement)
        {
            if (!Configured)
            {
                return "Pulado: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e PARCELECART_ENVIRONMENT (ou PARCELECART_BASE_URL).";
            }
            if (ProductionBlocked)
            {
                return "Produção recusada. Para rodar os cenários seguros em produção: PARCELECART_E2E_ALLOW_PRODUCTION=1.";
            }
            switch (requirement)
            {
                case ScenarioRequirement.OutsideProduction:
                    return IsProduction ? "Nunca roda em produção (gera cobrança)." : null;
                case ScenarioRequirement.Card:
                    if (IsProduction) return "Cartão nunca roda em produção.";
                    return Env("PARCELECART_E2E_CARD") == "1" ? null : "Cartão desligado: ligue com PARCELECART_E2E_CARD=1.";
                case ScenarioRequirement.Bolepix:
                    if (IsProduction) return "Bolepix nunca roda em produção.";
                    return Env("PARCELECART_E2E_BOLEPIX") == "1" ? null : "Bolepix desligado: ligue com PARCELECART_E2E_BOLEPIX=1.";
                default:
                    return null;
            }
        }

        public static ParceleCartOptions Options(string secret = null)
        {
            var options = new ParceleCartOptions { ClientId = ClientId, ClientSecret = secret ?? ClientSecret };
            if (BaseUrl != null)
            {
                options.BaseUrl = BaseUrl;
            }
            else
            {
                switch (EnvironmentName.ToLowerInvariant())
                {
                    case "sandbox":
                        options.Environment = ParceleCartEnvironment.Sandbox;
                        break;
                    case "production":
                        options.Environment = ParceleCartEnvironment.Production;
                        break;
                    default:
                        throw new InvalidOperationException("PARCELECART_ENVIRONMENT deve ser 'sandbox' ou 'production'.");
                }
            }
            return options;
        }

        public static string Card(string suffix) => Env("PARCELECART_E2E_CARD_" + suffix);

        public static string Document => Env("PARCELECART_E2E_DOCUMENT") ?? string.Empty;
    }

    /// <summary>
    /// Fato de cenário: sem as variáveis (ou fora das regras de segurança) aparece como pulado
    /// já na descoberta, sem criar o cliente e sem nenhuma chamada de rede.
    /// </summary>
    [XunitTestCaseDiscoverer("Xunit.Sdk.SkippableFactDiscoverer", "Xunit.SkippableFact")]
    public sealed class ScenarioFactAttribute : SkippableFactAttribute
    {
        private ScenarioRequirement _requires = ScenarioRequirement.Enabled;

        // Sem argumentos no construtor: o descobridor do SkippableFact lê o primeiro argumento
        // como a lista de exceções que pulam o teste.
        public ScenarioFactAttribute()
        {
            Skip = ScenarioSettings.SkipReason(_requires);
        }

        /// <summary>O que o cenário precisa para rodar. Padrão: variáveis definidas e ambiente permitido.</summary>
        public ScenarioRequirement Requires
        {
            get => _requires;
            set
            {
                _requires = value;
                Skip = ScenarioSettings.SkipReason(value);
            }
        }
    }

    /// <summary>Roda os cenários na ordem do catálogo (E01, E02…): os do link dependem do E04.</summary>
    public sealed class ScenarioOrderer : ITestCaseOrderer
    {
        public IEnumerable<TTestCase> OrderTestCases<TTestCase>(IEnumerable<TTestCase> testCases)
            where TTestCase : ITestCase =>
            testCases.OrderBy(test => test.TestMethod.Method.Name, StringComparer.Ordinal);
    }

    /// <summary>
    /// Estado compartilhado de uma rodada: cliente, datas de São Paulo, prefixo dos pedidos e
    /// links abertos. No fim, cancela todo link que ficou aberto, mesmo se um cenário falhou.
    /// </summary>
    public sealed class ScenarioContext : IAsyncLifetime
    {
        private readonly IMessageSink _log;
        private readonly ConcurrentDictionary<string, bool> _openLinks = new ConcurrentDictionary<string, bool>();

        public ScenarioContext(IMessageSink log)
        {
            _log = log;
            var now = TimeZoneInfo.ConvertTime(DateTimeOffset.UtcNow, SaoPaulo());
            Today = now.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture);
            Tomorrow = now.AddDays(1).ToString("yyyy-MM-dd", CultureInfo.InvariantCulture);
            WeekAgo = now.AddDays(-7).ToString("yyyy-MM-dd", CultureInfo.InvariantCulture);
            Year = now.ToString("yyyy", CultureInfo.InvariantCulture);
            Month = now.ToString("MM", CultureInfo.InvariantCulture);
            Day = now.ToString("dd", CultureInfo.InvariantCulture);
            RunTag = "SDK-E2E-CSHARP-" + DateTime.UtcNow.ToString("yyyyMMddHHmmss", CultureInfo.InvariantCulture);
            if (ScenarioSettings.SkipReason(ScenarioRequirement.Enabled) == null)
            {
                Client = new ParceleCartClient(ScenarioSettings.Options());
            }
        }

        public ParceleCartClient Client { get; }

        /// <summary>Prefixo dos pedidos desta rodada, para achar no banco.</summary>
        public string RunTag { get; }

        public string Today { get; }
        public string Tomorrow { get; }
        public string WeekAgo { get; }
        public string Year { get; }
        public string Month { get; }
        public string Day { get; }

        public string LinkId { get; set; }
        public string SaleId { get; set; }
        public string PaidCardLinkId { get; set; }

        public void TrackOpenLink(string id)
        {
            if (!string.IsNullOrEmpty(id)) _openLinks[id] = true;
        }

        public void ForgetLink(string id)
        {
            if (id != null) _openLinks.TryRemove(id, out _);
        }

        public Task InitializeAsync() => Task.CompletedTask;

        public async Task DisposeAsync()
        {
            if (Client == null) return;
            foreach (var id in _openLinks.Keys.ToList())
            {
                try
                {
                    await Client.PaymentLinks.CancelAsync(id).ConfigureAwait(false);
                }
                catch (Exception ex)
                {
                    _log.OnMessage(new DiagnosticMessage($"[cenários] Não consegui cancelar o link {id}: {ex.Message}"));
                }
            }
            Client.Dispose();
        }

        /// <summary>"Hoje" e "amanhã" no fuso de São Paulo (IANA no Linux/macOS/.NET 6+, Windows no .NET Framework).</summary>
        private static TimeZoneInfo SaoPaulo()
        {
            foreach (var id in new[] { "America/Sao_Paulo", "E. South America Standard Time" })
            {
                try
                {
                    return TimeZoneInfo.FindSystemTimeZoneById(id);
                }
                catch (TimeZoneNotFoundException)
                {
                }
                catch (InvalidTimeZoneException)
                {
                }
            }
            // Sem horário de verão desde 2019: UTC-3 fixo.
            return TimeZoneInfo.CreateCustomTimeZone("BRT", TimeSpan.FromHours(-3), "BRT", "BRT");
        }
    }
}

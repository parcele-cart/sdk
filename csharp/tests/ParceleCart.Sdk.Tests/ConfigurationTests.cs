using System;
using System.IO;
using System.Net.Http;
using System.Text.RegularExpressions;
using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    public class ConfigurationTests
    {
        private static ParceleCartOptions Valid(Action<ParceleCartOptions> change = null)
        {
            var options = new ParceleCartOptions { ClientId = "a", ClientSecret = "b", Environment = ParceleCartEnvironment.Sandbox };
            change?.Invoke(options);
            return options;
        }

        private static string ErrorFor(Action<ParceleCartOptions> change) =>
            Assert.ThrowsAny<ArgumentException>(() => new ParceleCartClient(Valid(change))).Message;

        [Fact(DisplayName = "U17 usa a URL do ambiente")]
        public void U17_EnvironmentUrls()
        {
            Assert.Equal("https://api-sandbox.parcelecart.com.br", new ParceleCartClient(Valid()).BaseUrl);
            Assert.Equal(
                "https://api.parcelecart.com.br",
                new ParceleCartClient(Valid(o => o.Environment = ParceleCartEnvironment.Production)).BaseUrl);
            Assert.Equal(
                "https://homolog.exemplo/api",
                new ParceleCartClient(Valid(o => { o.Environment = null; o.BaseUrl = "https://homolog.exemplo/api/"; })).BaseUrl);
        }

        [Fact(DisplayName = "U17 recusa opções faltando ou inválidas")]
        public void U17_InvalidOptions_ClearErrors()
        {
            Assert.Throws<ArgumentNullException>(() => new ParceleCartClient(null));
            Assert.StartsWith("Informe o ClientId.", ErrorFor(o => o.ClientId = ""));
            Assert.StartsWith("Informe o ClientSecret.", ErrorFor(o => o.ClientSecret = " "));
            Assert.StartsWith("Informe o Environment: Sandbox ou Production.", ErrorFor(o => o.Environment = null));
            Assert.StartsWith("Environment inválido", ErrorFor(o => o.Environment = (ParceleCartEnvironment)99));
            Assert.StartsWith("BaseUrl deve começar com http:// ou https://.", ErrorFor(o => o.BaseUrl = "api.teste"));
            Assert.StartsWith("BaseUrl", ErrorFor(o => o.BaseUrl = "ftp://api.teste"));
            Assert.StartsWith("Timeout deve ser maior que zero.", ErrorFor(o => o.Timeout = TimeSpan.Zero));
            Assert.StartsWith("MaxRetries deve ser maior ou igual a zero.", ErrorFor(o => o.MaxRetries = -1));
            Assert.StartsWith(
                "Informe HttpClient ou HttpMessageHandler, não os dois.",
                ErrorFor(o => { o.HttpClient = new HttpClient(); o.HttpMessageHandler = new FakeHandler(); }));
        }

        [Fact(DisplayName = "U17 SdkVersion é a mesma do .csproj e vai no User-Agent")]
        public void U17_VersionMatchesProject()
        {
            var csproj = File.ReadAllText(SdkProjectFile());
            var version = Regex.Match(csproj, "<Version>([^<]+)</Version>").Groups[1].Value;

            Assert.Equal(version, ParceleCartClient.SdkVersion);
            Assert.Equal("parcelecart-sdk-csharp/" + version, ParceleCartClient.UserAgent);
        }

        [Fact(DisplayName = "U17 HttpClient injetado é usado e não é descartado pelo SDK")]
        public async Task U17_InjectedHttpClient_UsedAndNotDisposed()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "payment-link-cancel"));
            var http = new HttpClient(fake) { BaseAddress = new Uri("https://ignorado.local/") };

            using (var parcelecart = new ParceleCartClient(new ParceleCartOptions
            {
                ClientId = "a",
                ClientSecret = "b",
                BaseUrl = TestClient.Base,
                HttpClient = http,
            }))
            {
                await parcelecart.PaymentLinks.CancelAsync("x");
            }

            Assert.Equal(TestClient.Base + "/v1/payment-link/cancel/x", fake.Calls[1].Url);
            Assert.False(fake.Disposed);
            http.Dispose();
            Assert.True(fake.Disposed);
        }

        [Fact(DisplayName = "U17 HttpMessageHandler injetado não é descartado pelo SDK")]
        public void U17_InjectedHandler_NotDisposed()
        {
            var fake = new FakeHandler();
            var parcelecart = TestClient.Create(fake);
            parcelecart.Dispose();
            Assert.False(fake.Disposed);
        }

        // Sobe a partir da pasta de saída dos testes até achar o .csproj do SDK. Não usa
        // [CallerFilePath]: na CI (ContinuousIntegrationBuild) o caminho vira "/_/...".
        private static string SdkProjectFile()
        {
            for (var dir = new DirectoryInfo(AppContext.BaseDirectory); dir != null; dir = dir.Parent)
            {
                var candidate = Path.Combine(dir.FullName, "src", "ParceleCart.Sdk", "ParceleCart.Sdk.csproj");
                if (File.Exists(candidate)) return candidate;
            }
            throw new FileNotFoundException("ParceleCart.Sdk.csproj não encontrado acima de " + AppContext.BaseDirectory);
        }
    }
}

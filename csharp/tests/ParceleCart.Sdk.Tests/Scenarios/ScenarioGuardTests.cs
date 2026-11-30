using Xunit;

namespace ParceleCart.Sdk.Tests.Scenarios
{
    /// <summary>
    /// Guarda dos cenários E: o que conta como produção. Roda no <c>dotnet test</c> padrão
    /// (não é E2E e não chama nada).
    /// </summary>
    public class ScenarioGuardTests
    {
        [Theory(DisplayName = "Guarda E2E: variações da URL de produção são reconhecidas")]
        [InlineData("https://api.parcelecart.com.br")]
        [InlineData("https://api.parcelecart.com.br/")]
        [InlineData("https://api.parcelecart.com.br/v1")]
        [InlineData("HTTPS://API.PARCELECART.COM.BR")]
        [InlineData("https://api.parcelecart.com.br:443")]
        [InlineData("https://api.parcelecart.com.br:443/")]
        [InlineData("https://api.parcelecart.com.br./")]
        [InlineData("http://api.parcelecart.com.br")]
        [InlineData(" https://api.parcelecart.com.br ")]
        public void Guard_ProductionUrls_AreProduction(string baseUrl)
        {
            Assert.True(ScenarioSettings.IsProductionTarget(null, baseUrl));
        }

        [Theory(DisplayName = "Guarda E2E: outros hosts não são produção")]
        [InlineData("https://api.parcelecart.com.br.evil.test")]
        [InlineData("https://api-sandbox.parcelecart.com.br")]
        [InlineData("https://release-v2.parcelecart.com.br")]
        [InlineData("http://127.0.0.1:8080")]
        public void Guard_OtherHosts_AreNotProduction(string baseUrl)
        {
            Assert.False(ScenarioSettings.IsProductionTarget("sandbox", baseUrl));
        }

        [Fact(DisplayName = "Guarda E2E: PARCELECART_ENVIRONMENT=production é produção; URL ilegível que cita o host também")]
        public void Guard_EnvironmentAndUnreadableUrl()
        {
            Assert.True(ScenarioSettings.IsProductionTarget("production", null));
            Assert.True(ScenarioSettings.IsProductionTarget(" Production ", null));
            Assert.False(ScenarioSettings.IsProductionTarget("sandbox", null));
            Assert.True(ScenarioSettings.IsProductionTarget(null, "api.parcelecart.com.br"));
        }
    }
}

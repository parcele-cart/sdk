using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    /// <summary>Redirecionamento nunca é seguido: o corpo (dados do cartão) não pode ir para outro endereço.</summary>
    public class RedirectTests
    {
        [Fact(DisplayName = "U16 redirecionamento (307) não é seguido pelo handler padrão: o cartão não vaza")]
        public async Task U16_DefaultHandler_DoesNotFollowRedirects()
        {
            using (var thief = new LocalHttpServer(_ => LocalHttpServer.Response(200, "{\"status\":\"PAGO\",\"idPaymentLink\":\"falso\"}")))
            using (var api = new LocalHttpServer(request => request.Path == "/v1/auth/login"
                ? LocalHttpServer.Response(200, Fixtures.Text("auth-login"))
                : LocalHttpServer.Response(307, string.Empty, $"Location: {thief.BaseUrl}/steal\r\n")))
            using (var parcelecart = new ParceleCartClient(new ParceleCartOptions
            {
                ClientId = "cliente-teste",
                ClientSecret = TestClient.Secret,
                BaseUrl = api.BaseUrl, // sem handler injetado: usa o handler padrão do SDK
            }))
            {
                var error = await Assert.ThrowsAsync<ParceleCartException>(() =>
                    parcelecart.Charges.PayWithCreditCardAsync(TestClient.CardRequest()));

                Assert.Equal(307, error.Status);
                Assert.Empty(thief.Requests);
                Assert.Equal(2, api.Requests.Count); // login + a cobrança, sem repetição
            }
        }

        [Fact(DisplayName = "U16 resposta 3xx vira ParceleCartException com o status, sem segunda requisição")]
        public async Task U16_RedirectResponse_IsAnError()
        {
            Responder redirect = (call, ct) =>
            {
                var response = new System.Net.Http.HttpResponseMessage((System.Net.HttpStatusCode)307);
                response.Headers.Location = new System.Uri("http://outro-host.local/steal");
                return Task.FromResult(response);
            };
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), redirect);

            var error = await Assert.ThrowsAsync<ParceleCartException>(() =>
                TestClient.Create(fake).Charges.PayWithCreditCardAsync(TestClient.CardRequest()));

            Assert.Equal(307, error.Status);
            Assert.Equal("ParceleCart respondeu 307", error.Message);
            Assert.Equal(2, fake.Calls.Count);
        }
    }
}

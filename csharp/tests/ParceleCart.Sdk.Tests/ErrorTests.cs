using System.Threading.Tasks;
using Newtonsoft.Json;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    public class ErrorTests
    {
        [Fact(DisplayName = "U08 400 vira BadRequestException com as mensagens da API")]
        public async Task U08_BadRequest_CarriesApiMessages()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(400, "error-400"));

            var error = await Assert.ThrowsAsync<BadRequestException>(() =>
                TestClient.Create(fake).PaymentLinks.CreateAsync(new PaymentLinkRequest { ValueLiquid = 0, ExpirationDate = "x" }));

            Assert.IsAssignableFrom<ParceleCartException>(error);
            Assert.Equal(400, error.Status);
            Assert.Equal(Fixtures.Json("error-400")["message"].ToObject<string[]>(), error.Messages);
            Assert.Equal("/v1/payment-link", error.ApiPath);
            Assert.Equal(
                "ParceleCart respondeu 400: valueLiquid deve ser maior que zero; expirationDate deve estar no formato AAAA-MM-DD",
                error.Message);
            Assert.Contains("statusCode", error.ResponseBody);
        }

        [Fact(DisplayName = "U08 aceita message em texto solto e corpo que não é JSON")]
        public async Task U08_LooseMessageAndNonJsonBody()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Json(500, new { message = "Erro interno" }),
                Respond.Text(500, "<html>Bad Gateway</html>"),
                Respond.Json(422, new { error = "Unprocessable" }));
            var parcelecart = TestClient.Create(fake, o => o.MaxRetries = 0);
            var request = new OrderUpsertRequest { IdTypeAllocated = "x", TypeAllocated = TypeAllocated.Payments };

            var first = await Assert.ThrowsAsync<ParceleCartException>(() => parcelecart.Orders.UpsertAsync(request));
            var second = await Assert.ThrowsAsync<ParceleCartException>(() => parcelecart.Orders.UpsertAsync(request));
            var third = await Assert.ThrowsAsync<ParceleCartException>(() => parcelecart.Orders.UpsertAsync(request));

            Assert.Equal(new[] { "Erro interno" }, first.Messages);
            Assert.Equal(typeof(ParceleCartException), first.GetType());
            Assert.Equal(500, second.Status);
            Assert.Equal(new[] { "<html>Bad Gateway</html>" }, second.Messages);
            Assert.Equal("<html>Bad Gateway</html>", second.ResponseBody);
            Assert.Equal(new[] { "Unprocessable" }, third.Messages);
            Assert.Equal("ParceleCart respondeu 422: Unprocessable", third.Message);
        }

        [Fact(DisplayName = "U08 resposta 2xx que não é JSON vira ParceleCartException")]
        public async Task U08_SuccessWithNonJsonBody_Throws()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Text(200, "ok"));

            var error = await Assert.ThrowsAsync<ParceleCartException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Equal("ParceleCart respondeu 200 com um corpo que não é JSON", error.Message);
            Assert.Equal(200, error.Status);
        }

        [Fact(DisplayName = "U08 resposta 2xx com JSON em formato inesperado vira ParceleCartException")]
        public async Task U08_SuccessWithUnexpectedShape_Throws()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(200, new { valueLiquid = new[] { 1 } }));

            var error = await Assert.ThrowsAsync<ParceleCartException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.StartsWith("ParceleCart respondeu 200 com um JSON em formato inesperado", error.Message);
        }

        [Fact(DisplayName = "U09 404 vira NotFoundException")]
        public async Task U09_NotFound()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(404, "error-404"));

            var error = await Assert.ThrowsAsync<NotFoundException>(() => TestClient.Create(fake).PaymentLinks.GetAsync("inexistente"));

            Assert.Equal(404, error.Status);
            Assert.Equal(new[] { "Link de pagamento não encontrado" }, error.Messages);
        }

        [Fact(DisplayName = "U16 o número do cartão, o CVV e o segredo nunca aparecem no erro")]
        public async Task U16_CardDataAndSecret_NeverInError()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(400, "error-400"));

            var error = await Assert.ThrowsAsync<BadRequestException>(() =>
                TestClient.Create(fake).Charges.PayWithCreditCardAsync(TestClient.CardRequest()));

            var dumps = new[] { error.Message, error.ToString(), error.ResponseBody, JsonConvert.SerializeObject(error) };
            foreach (var dump in dumps)
            {
                Assert.DoesNotContain("4111111111111111", dump);
                Assert.DoesNotContain("7319", dump);
                Assert.DoesNotContain(TestClient.Secret, dump);
                Assert.DoesNotContain(Fixtures.LoginToken, dump);
            }
        }

        [Fact(DisplayName = "U16 o segredo e o token não aparecem no cliente nem nas opções")]
        public async Task U16_SecretAndToken_NotInClientOrOptions()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "payment-link-cancel"));
            ParceleCartOptions options = null;
            var parcelecart = TestClient.Create(fake, o => options = o);
            await parcelecart.PaymentLinks.CancelAsync("a");

            var dumps = new[] { parcelecart.ToString(), options.ToString(), JsonConvert.SerializeObject(parcelecart) };
            foreach (var dump in dumps)
            {
                Assert.DoesNotContain(TestClient.Secret, dump);
                Assert.DoesNotContain(Fixtures.LoginToken, dump);
            }
            Assert.Contains("ClientSecret = ***", options.ToString());
        }

        [Fact(DisplayName = "U16 falha de formato na resposta do login não carrega o corpo (pode ter o token)")]
        public async Task U16_LoginParseFailure_DoesNotCarryBody()
        {
            var body = "{\"token\":{\"valor\":\"" + Fixtures.LoginToken + "\"}}";
            var fake = new FakeHandler(Respond.Json(200, body));

            var error = await Assert.ThrowsAsync<ParceleCartException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Null(error.ResponseBody);
            Assert.Null(error.InnerException);
            Assert.DoesNotContain(Fixtures.LoginToken, error.ToString());
        }
    }
}

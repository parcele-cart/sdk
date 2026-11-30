using System;
using System.Linq;
using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    public class AuthenticationTests
    {
        private static PaymentLinkRequest LinkRequest() => new PaymentLinkRequest
        {
            ValueLiquid = 15075,
            ExpirationDate = "2026-12-31",
            Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123" } } },
        };

        [Fact(DisplayName = "U01 faz login na primeira chamada e manda o Bearer no recurso")]
        public async Task U01_FirstCall_LogsInAndSendsBearer()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "payment-link-create"));
            var link = await TestClient.Create(fake).PaymentLinks.CreateAsync(LinkRequest());

            Assert.Contains("/link/", link.PaymentUrl);
            var calls = fake.Calls;
            Assert.Equal(2, calls.Count);
            Assert.Equal("POST", calls[0].Method);
            Assert.Equal(TestClient.Base + "/v1/auth/login", calls[0].Url);
            Assert.Equal($"{{\"clientId\":\"cliente-teste\",\"clientSecret\":\"{TestClient.Secret}\"}}", calls[0].Body);
            Assert.Null(calls[0].Header("Authorization"));
            Assert.Equal("Bearer " + Fixtures.LoginToken, calls[1].Header("Authorization"));
            Assert.Equal("parcelecart-sdk-csharp/" + ParceleCartClient.SdkVersion, calls[1].Header("User-Agent"));
            Assert.Equal("application/json", calls[1].Header("Accept"));
            Assert.Equal("application/json", calls[1].Header("Content-Type"));
        }

        [Fact(DisplayName = "U01 auth.Login e auth.RefreshToken não levam Authorization")]
        public async Task U01_AuthRoutes_HaveNoAuthorization()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Json(200, new { newToken = Fixtures.RenewedToken, message = "ok", isValidRequest = true }));
            var parcelecart = TestClient.Create(fake);

            var login = await parcelecart.Auth.LoginAsync(new AuthLoginRequest { ClientId = "x", ClientSecret = "y" });
            var refreshed = await parcelecart.Auth.RefreshTokenAsync(new RefreshTokenRequest { Token = login.Token });

            Assert.Equal(Fixtures.LoginToken, login.Token);
            Assert.Equal(Fixtures.RenewedToken, refreshed.NewToken);
            Assert.True(refreshed.IsValidRequest);
            Assert.All(fake.Calls, call => Assert.Null(call.Header("Authorization")));
        }

        [Fact(DisplayName = "U02 reaproveita o token na segunda chamada")]
        public async Task U02_SecondCall_ReusesToken()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Fixture(200, "payment-link-cancel"),
                Respond.Fixture(200, "payment-link-cancel"));
            var parcelecart = TestClient.Create(fake);

            await parcelecart.PaymentLinks.CancelAsync("a");
            await parcelecart.PaymentLinks.CancelAsync("b");

            Assert.Equal(1, fake.LoginCount);
            Assert.Equal(3, fake.Calls.Count);
        }

        [Fact(DisplayName = "U03 chamadas simultâneas compartilham um único login")]
        public async Task U03_ConcurrentCalls_ShareOneLogin()
        {
            var gate = new TaskCompletionSource<bool>(TaskCreationOptions.RunContinuationsAsynchronously);
            var fake = new FakeHandler(
                Respond.Gated(gate.Task, Respond.Fixture(200, "auth-login")),
                Respond.Fixture(200, "payment-link-cancel"),
                Respond.Fixture(200, "payment-link-cancel"),
                Respond.Fixture(200, "payment-link-cancel"));
            var parcelecart = TestClient.Create(fake);

            var calls = new[] { "a", "b", "c" }.Select(id => Task.Run(() => parcelecart.PaymentLinks.CancelAsync(id))).ToArray();
            await Task.Delay(100);
            gate.SetResult(true);
            await Task.WhenAll(calls);

            Assert.Equal(1, fake.LoginCount);
            Assert.Equal(4, fake.Calls.Count);
        }

        [Fact(DisplayName = "U03 login que falha é compartilhado: um login só, o mesmo erro para todos")]
        public async Task U03_FailedLogin_IsSharedToo()
        {
            var gate = new TaskCompletionSource<bool>(TaskCreationOptions.RunContinuationsAsynchronously);
            var fake = new FakeHandler(Respond.Gated(gate.Task, Respond.Fixture(401, "error-401")));
            var parcelecart = TestClient.Create(fake);

            var calls = new[] { "a", "b" }.Select(id => Task.Run(() => parcelecart.Sales.GetAsync(id))).ToArray();
            await Task.Delay(100);
            gate.SetResult(true);

            foreach (var call in calls) await Assert.ThrowsAsync<AuthenticationException>(() => call);
            Assert.Single(fake.Calls);
        }

        [Fact(DisplayName = "U04 com 401 no recurso, faz login de novo e repete uma única vez")]
        public async Task U04_Unauthorized_RelogsAndRetriesOnce()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Fixture(401, "error-401"),
                Respond.Fixture(200, "auth-login-renewed"),
                Respond.Fixture(200, "credit-card-pay"));
            var result = await TestClient.Create(fake).Charges.PayWithCreditCardAsync(TestClient.CardRequest());

            Assert.Equal(CreditCardChargeStatus.Pago, result.Status);
            Assert.Equal(
                new[] { "/v1/auth/login", "/v1/payment/credit-card/pay", "/v1/auth/login", "/v1/payment/credit-card/pay" },
                fake.Calls.Select(c => c.Uri.AbsolutePath).ToArray());
            Assert.Equal("Bearer " + Fixtures.RenewedToken, fake.Calls[3].Header("Authorization"));
            Assert.Equal(fake.Calls[1].Body, fake.Calls[3].Body);
        }

        [Fact(DisplayName = "U05 com 401 de novo depois do novo login, lança AuthenticationException sem laço")]
        public async Task U05_UnauthorizedAgain_ThrowsWithoutLoop()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Fixture(401, "error-401"),
                Respond.Fixture(200, "auth-login-renewed"),
                Respond.Fixture(401, "error-401"));

            var error = await Assert.ThrowsAsync<AuthenticationException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Equal(401, error.Status);
            Assert.Equal(4, fake.Calls.Count);
        }

        [Fact(DisplayName = "U06 com 401 no próprio login, lança AuthenticationException sem laço")]
        public async Task U06_UnauthorizedLogin_ThrowsWithoutLoop()
        {
            var fake = new FakeHandler(Respond.Fixture(401, "error-401"));

            var error = await Assert.ThrowsAsync<AuthenticationException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Equal(401, error.Status);
            Assert.Equal(new[] { "Credenciais inválidas" }, error.Messages);
            Assert.Equal("/v1/auth/login", error.ApiPath);
            Assert.Single(fake.Calls);
        }

        [Fact(DisplayName = "U06 login sem token na resposta vira AuthenticationException")]
        public async Task U06_LoginWithoutToken_Throws()
        {
            var fake = new FakeHandler(Respond.Json(200, new { }));

            var error = await Assert.ThrowsAsync<AuthenticationException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Equal("ParceleCart não devolveu o token no login", error.Message);
            Assert.Single(fake.Calls);
        }

        [Fact(DisplayName = "U07 renova antes de vencer quando faltam menos de 60 s")]
        public async Task U07_TokenNearExpiry_RenewsBeforeCall()
        {
            var nearExpiry = TestJwt.Create("quase-vencendo", DateTimeOffset.UtcNow.ToUnixTimeSeconds() + 30);
            var fake = new FakeHandler(
                Respond.Json(200, new { token = nearExpiry }),
                Respond.Fixture(200, "payment-link-cancel"),
                Respond.Fixture(200, "auth-login"),
                Respond.Fixture(200, "payment-link-cancel"));
            var parcelecart = TestClient.Create(fake);

            await parcelecart.PaymentLinks.CancelAsync("a");
            await parcelecart.PaymentLinks.CancelAsync("b");

            Assert.Equal(2, fake.LoginCount);
            Assert.Equal("Bearer " + nearExpiry, fake.Calls[1].Header("Authorization"));
            Assert.Equal("Bearer " + Fixtures.LoginToken, fake.Calls[3].Header("Authorization"));
        }

        [Fact(DisplayName = "U07 token sem exp legível vale 240 minutos")]
        public async Task U07_TokenWithoutExp_UsesDefaultLifetime()
        {
            var fake = new FakeHandler(
                Respond.Json(200, new { token = "token-opaco" }),
                Respond.Fixture(200, "payment-link-cancel"),
                Respond.Fixture(200, "payment-link-cancel"));
            var parcelecart = TestClient.Create(fake);

            await parcelecart.PaymentLinks.CancelAsync("a");
            await parcelecart.PaymentLinks.CancelAsync("b");

            Assert.Equal(1, fake.LoginCount);
            Assert.Null(Internal.Jwt.ReadExpiry("token-opaco"));
            Assert.Equal(DateTimeOffset.FromUnixTimeSeconds(4102444800), Internal.Jwt.ReadExpiry(Fixtures.LoginToken));
        }
    }
}

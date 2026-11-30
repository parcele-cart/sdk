using System;
using System.Linq;
using System.Threading;
using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    public class RetryTests
    {
        [Fact(DisplayName = "U10 repete GET em 503")]
        public async Task U10_Get503_IsRetried()
        {
            var delays = new TestClient.Delays();
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Json(503, new { message = "indisponível" }),
                Respond.Fixture(200, "receivable-monthly"));

            var days = await TestClient.Create(fake, o => o.MaxRetries = 1, delays).Receivables.GetMonthlyAsync(2026, 12);

            Assert.Equal(2, days.Count);
            Assert.Equal(3, fake.Calls.Count);
            var delay = Assert.Single(delays.Items);
            Assert.InRange(delay.TotalMilliseconds, 400, 600);
        }

        [Theory(DisplayName = "U10 repete GET em 429, 502, 503 e 504; espera 0,5 s e depois 1 s")]
        [InlineData(429)]
        [InlineData(502)]
        [InlineData(503)]
        [InlineData(504)]
        public async Task U10_RetryableStatuses_BackOffThenGiveUp(int status)
        {
            var delays = new TestClient.Delays();
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Json(status, new { message = "tente de novo" }),
                Respond.Json(status, new { message = "tente de novo" }),
                Respond.Json(status, new { message = "tente de novo" }));

            var error = await Assert.ThrowsAsync<ParceleCartException>(() =>
                TestClient.Create(fake, null, delays).Sales.GetAsync("venda-1"));

            Assert.Equal(status, error.Status);
            Assert.Equal(4, fake.Calls.Count); // login + 1 tentativa + 2 repetições (MaxRetries padrão = 2)
            Assert.Equal(2, delays.Items.Count);
            Assert.InRange(delays.Items[0].TotalMilliseconds, 400, 600);
            Assert.InRange(delays.Items[1].TotalMilliseconds, 800, 1200);
        }

        [Fact(DisplayName = "U10 GET com 500 não é repetido")]
        public async Task U10_Get500_IsNotRetried()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(500, new { message = "erro" }));

            await Assert.ThrowsAsync<ParceleCartException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Equal(2, fake.Calls.Count);
        }

        [Fact(DisplayName = "U11 não repete POST em 503")]
        public async Task U11_Post503_IsNotRetried()
        {
            var delays = new TestClient.Delays();
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(503, new { message = "indisponível" }));

            var error = await Assert.ThrowsAsync<ParceleCartException>(() =>
                TestClient.Create(fake, o => o.MaxRetries = 2, delays).Charges.PayWithCreditCardAsync(TestClient.CardRequest()));

            Assert.Equal(503, error.Status);
            Assert.Equal(2, fake.Calls.Count);
            Assert.Empty(delays.Items);
        }

        [Fact(DisplayName = "U11 não repete POST em falha de rede")]
        public async Task U11_PostNetworkFailure_IsNotRetried()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.NetworkFailure());

            await Assert.ThrowsAsync<ConnectionException>(() =>
                TestClient.Create(fake, o => o.MaxRetries = 2).Charges.PayWithCreditCardAsync(TestClient.CardRequest()));

            Assert.Equal(2, fake.Calls.Count);
        }

        [Fact(DisplayName = "U12 repete GET em falha de rede e desiste depois de MaxRetries")]
        public async Task U12_NetworkFailure_RetriedThenConnectionException()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.NetworkFailure(), Respond.NetworkFailure());

            var error = await Assert.ThrowsAsync<ConnectionException>(() =>
                TestClient.Create(fake, o => o.MaxRetries = 1).Sales.GetAsync("venda-1"));

            Assert.Equal(0, error.Status);
            Assert.Equal("Não foi possível conectar à ParceleCart: falha de rede", error.Message);
            Assert.IsType<System.Net.Http.HttpRequestException>(error.InnerException);
            Assert.Equal(3, fake.Calls.Count);
        }

        [Fact(DisplayName = "U12 tempo esgotado vira ConnectionException")]
        public async Task U12_Timeout_IsConnectionException()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Hang());

            var error = await Assert.ThrowsAsync<ConnectionException>(() =>
                TestClient.Create(fake, o => { o.Timeout = TimeSpan.FromMilliseconds(50); o.MaxRetries = 0; }).Sales.GetAsync("venda-1"));

            Assert.Equal(0, error.Status);
            Assert.Equal("Sem resposta da ParceleCart em 0.05 s", error.Message);
        }

        [Fact(DisplayName = "U12 cancelamento de quem chama não vira ConnectionException nem é repetido")]
        public async Task U12_CallerCancellation_IsOperationCanceled()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Hang());
            var parcelecart = TestClient.Create(fake);

            using (var cancellation = new CancellationTokenSource(TimeSpan.FromMilliseconds(100)))
            {
                var error = await Record.ExceptionAsync(() => parcelecart.Sales.GetAsync("venda-1", cancellation.Token));

                Assert.IsAssignableFrom<OperationCanceledException>(error);
                Assert.Equal(2, fake.Calls.Count);
            }
        }

        [Fact(DisplayName = "U12 falha de rede no login vira ConnectionException")]
        public async Task U12_LoginNetworkFailure_IsConnectionException()
        {
            var fake = new FakeHandler(Respond.NetworkFailure("Nome não resolvido"));

            var error = await Assert.ThrowsAsync<ConnectionException>(() => TestClient.Create(fake).Sales.GetAsync("venda-1"));

            Assert.Equal("Não foi possível conectar à ParceleCart: Nome não resolvido", error.Message);
            Assert.Single(fake.Calls);
            Assert.Equal("/v1/auth/login", fake.Calls.Single().Uri.AbsolutePath);
        }
    }
}

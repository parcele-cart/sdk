using System;
using System.Collections.Concurrent;
using System.Net.Http;
using System.Threading;
using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    /// <summary>
    /// Versões síncronas (código legado, WinForms, VB.NET): mesmas regras do U01 e sem travar
    /// numa thread de tela.
    /// </summary>
    public class SyncTests
    {
        /// <summary>
        /// Simula a thread de tela do WinForms bloqueada esperando o resultado: o que for
        /// postado nela nunca roda. Se o SDK precisasse voltar para ela, a chamada travaria.
        /// </summary>
        private sealed class BlockedUiContext : SynchronizationContext
        {
            public readonly ConcurrentQueue<SendOrPostCallback> Posted = new ConcurrentQueue<SendOrPostCallback>();

            public override void Post(SendOrPostCallback d, object state) => Posted.Enqueue(d);

            public override void Send(SendOrPostCallback d, object state) => Posted.Enqueue(d);
        }

        /// <summary>Handler "mal-comportado": espera sem ConfigureAwait(false), como muito código legado.</summary>
        private static Responder Slow(Responder inner) => async (call, ct) =>
        {
            await Task.Delay(20, ct);
            return await inner(call, ct);
        };

        private static T RunOnBlockedUiThread<T>(Func<T> action)
        {
            T result = default(T);
            Exception error = null;
            var thread = new Thread(() =>
            {
                SynchronizationContext.SetSynchronizationContext(new BlockedUiContext());
                try
                {
                    result = action();
                }
                catch (Exception ex)
                {
                    error = ex;
                }
            })
            { IsBackground = true };
            thread.Start();
            Assert.True(thread.Join(TimeSpan.FromSeconds(15)), "A chamada síncrona travou na thread de tela.");
            if (error != null) throw error;
            return result;
        }

        [Fact(DisplayName = "U01 versão síncrona: login, Bearer e resultado")]
        public void U01_Sync_LogsInAndReturnsResult()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "payment-link-create"));

            var link = TestClient.Create(fake).PaymentLinks.Create(new PaymentLinkRequest
            {
                ValueLiquid = 15075,
                ExpirationDate = "2026-12-31",
                Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123" } } },
            });

            Assert.Equal(PaymentLinkStatus.Pendente, link.Status);
            Assert.Equal("Bearer " + Fixtures.LoginToken, fake.Calls[1].Header("Authorization"));
        }

        [Fact(DisplayName = "U01 versão síncrona não trava numa thread de tela (WinForms)")]
        public void U01_Sync_DoesNotDeadlockOnUiThread()
        {
            var fake = new FakeHandler(Slow(Respond.Fixture(200, "auth-login")), Slow(Respond.Fixture(200, "payment-link-cancel")));
            var parcelecart = TestClient.Create(fake);

            var result = RunOnBlockedUiThread(() => parcelecart.PaymentLinks.Cancel("a"));

            Assert.Contains("cancelado", result.Message);
        }

        [Fact(DisplayName = "U01 .Result na versão assíncrona não trava (ConfigureAwait(false) em todo o SDK)")]
        public void U01_AsyncResult_DoesNotDeadlockOnUiThread()
        {
            Responder WellBehaved(Responder inner) => async (call, ct) =>
            {
                await Task.Delay(20, ct).ConfigureAwait(false);
                return await inner(call, ct).ConfigureAwait(false);
            };
            var fake = new FakeHandler(WellBehaved(Respond.Fixture(200, "auth-login")), WellBehaved(Respond.Fixture(200, "receivable-monthly")));
            var parcelecart = TestClient.Create(fake);

            var days = RunOnBlockedUiThread(() => parcelecart.Receivables.GetMonthlyAsync(2026, 12).Result);

            Assert.Equal(2, days.Count);
        }

        [Fact(DisplayName = "U08 versão síncrona lança a exceção original, não AggregateException")]
        public void U08_Sync_ThrowsOriginalException()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(400, "error-400"));
            var parcelecart = TestClient.Create(fake);

            var error = Assert.Throws<BadRequestException>(() => RunOnBlockedUiThread(() =>
                parcelecart.PaymentLinks.Create(new PaymentLinkRequest { ValueLiquid = 0, ExpirationDate = "x" })));

            Assert.Equal(2, error.Messages.Count);
        }

        [Fact(DisplayName = "U15 versão síncrona do Upsert")]
        public void U15_Sync_Upsert()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(200));

            TestClient.Create(fake).Orders.Upsert(new OrderUpsertRequest { IdTypeAllocated = "l", TypeAllocated = TypeAllocated.Sales });

            Assert.Equal("{\"idTypeAllocated\":\"l\",\"typeAllocated\":\"SALES\"}", fake.Calls[1].Body);
        }
    }
}

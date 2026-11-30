using System;
using System.Net;
using ParceleCart.Sdk.Internal;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    public class HardeningTests
    {
        // Valores numéricos do enum (alguns nomes são obsoletos no .NET moderno).
        private const SecurityProtocolType SystemDefault = 0;
        private const SecurityProtocolType Ssl3 = (SecurityProtocolType)48;
        private const SecurityProtocolType Tls10 = (SecurityProtocolType)192;
        private const SecurityProtocolType Tls12 = (SecurityProtocolType)3072;
        private const SecurityProtocolType Tls13 = (SecurityProtocolType)12288;

        [Fact(DisplayName = "U12 TLS: SystemDefault (padrão do .NET Framework 4.7+) fica como está")]
        public void U12_Tls_SystemDefaultIsKept()
        {
            Assert.Equal(SystemDefault, Tls.WithTls12(SystemDefault));
        }

        [Fact(DisplayName = "U12 TLS: lista fixa sem TLS 1.2 ganha TLS 1.2; lista com TLS 1.2 fica como está")]
        public void U12_Tls_FixedListGetsTls12()
        {
            Assert.Equal(Ssl3 | Tls10 | Tls12, Tls.WithTls12(Ssl3 | Tls10));
            Assert.Equal(Tls12, Tls.WithTls12(Tls12));
            Assert.Equal(Tls12 | Tls13, Tls.WithTls12(Tls12 | Tls13));
        }

        [Theory(DisplayName = "U13 parâmetros de caminho \".\" e \"..\" são recusados antes de chamar a API")]
        [InlineData(".")]
        [InlineData("..")]
        [InlineData(" .. ")]
        public void U13_DotSegments_RejectedBeforeCall(string id)
        {
            var fake = new FakeHandler();
            var parcelecart = TestClient.Create(fake);

            var error = Assert.Throws<ArgumentException>(() => parcelecart.PaymentLinks.Cancel(id));
            Assert.StartsWith("Informe o id do link de pagamento:", error.Message);
            Assert.Throws<ArgumentException>(() => parcelecart.Sales.Get(id));
            Assert.Throws<ArgumentException>(() => { _ = parcelecart.Receivables.GetMonthlyAsync("2026", id); });
            Assert.Empty(fake.Calls);
        }
    }
}

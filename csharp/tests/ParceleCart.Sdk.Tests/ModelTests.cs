using System;
using System.Globalization;
using System.Threading;
using System.Threading.Tasks;
using Newtonsoft.Json;
using ParceleCart.Sdk.Internal;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    /// <summary>JSON dos modelos: mesmos nomes e valores da API (cenário U13).</summary>
    public class ModelTests
    {
        [Fact(DisplayName = "U13 corpo com os nomes da API, sem nulos e centavos sem casas decimais")]
        public void U13_RequestJson_UsesApiNames()
        {
            var json = Json.Serialize(new PaymentLinkRequest
            {
                ValueLiquid = 15075,
                ExpirationDate = "2026-12-31",
                Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-123" } } },
            });

            Assert.Equal("{\"valueLiquid\":15075,\"expirationDate\":\"2026-12-31\",\"orders\":[{\"orderIds\":[\"PEDIDO-123\"]}]}", json);
        }

        [Fact(DisplayName = "U13 lista de enums vai com o texto da API")]
        public void U13_EnumList_UsesApiText()
        {
            var json = Json.Serialize(new PaymentLinkRequest
            {
                ValueLiquid = 100,
                ExpirationDate = "2026-12-31",
                Orders = new[] { new OrderInput { OrderIds = new[] { "P" } } },
                AvailableLinkMethods = new[] { LinkMethod.PixQrCode, LinkMethod.Card },
                Notifications = new EmailNotification { Email = new EmailNotificationEmail { To = new[] { "cliente@exemplo.com" } } },
            });

            Assert.Contains("\"availableLinkMethods\":[\"PIX_QR_CODE\",\"CARD\"]", json);
            Assert.Contains("\"notifications\":{\"email\":{\"to\":[\"cliente@exemplo.com\"]}}", json);
        }

        [Fact(DisplayName = "U13 cultura pt-BR do Windows não muda números nem datas")]
        public void U13_Culture_DoesNotChangeJson()
        {
            var previous = CultureInfo.CurrentCulture;
            try
            {
                CultureInfo.CurrentCulture = new CultureInfo("pt-BR");
                CultureInfo.CurrentUICulture = new CultureInfo("pt-BR");
                var json = Json.Serialize(new PaymentLinkRequest { ValueLiquid = 150.75m, ExpirationDate = "2026-12-31" });
                Assert.Equal("{\"valueLiquid\":150.75,\"expirationDate\":\"2026-12-31\"}", json);

                var link = Json.Deserialize<PaymentLink>(Fixtures.Text("payment-link-create"));
                Assert.Equal(150.75m, link.ValueLiquid);
            }
            finally
            {
                CultureInfo.CurrentCulture = previous;
                CultureInfo.CurrentUICulture = previous;
            }
        }

        [Fact(DisplayName = "U13 resposta: valores, enums e null como a API mandou")]
        public void U13_ResponseJson_Parsed()
        {
            var link = Json.Deserialize<PaymentLink>(Fixtures.Text("payment-link-create"));

            Assert.Equal("8f1c2a4e-0000-4000-8000-000000000001", link.Id);
            Assert.Equal(150.75m, link.ValueLiquid);
            Assert.Equal("2026-12-31", link.ExpirationDate);
            Assert.Equal(PaymentLinkStatus.Pendente, link.Status);
            Assert.Equal("CARD,PIX_QR_CODE,BOLETO", link.AvailableLinkMethods);
            Assert.Null(link.UrlRedirect);
            Assert.Equal(link.PaymentUrl, link.QrCode.PaymentUrl);
        }

        [Fact(DisplayName = "U13 campo e valor de enum desconhecidos não quebram a resposta")]
        public void U13_UnknownFieldsAndEnumValues_AreTolerated()
        {
            var detail = Json.Deserialize<PaymentLinkDetail>(
                "{\"id\":\"x\",\"status\":\"NOVO_STATUS\",\"campoNovo\":{\"a\":1},\"payments\":[{\"type\":\"CRIPTO\",\"createdAt\":\"2026-09-01T10:00:00.000Z\"}],\"paymentDate\":null}");

            Assert.Equal("x", detail.Id);
            Assert.Equal(PaymentLinkStatus.Unknown, detail.Status);
            Assert.Equal(PaymentInstrument.Unknown, detail.Payments[0].Type);
            Assert.Equal("2026-09-01T10:00:00.000Z", detail.Payments[0].CreatedAt);
            Assert.Null(detail.PaymentDate);
        }

        [Fact(DisplayName = "U13 enum com acento e espaço vai e volta igual")]
        public void U13_EnumWithAccentAndSpace_RoundTrips()
        {
            var node = Json.Deserialize<SaleListNode>("{\"typeOfSale\":\"POS\",\"status\":\"ESTORNADA\"}");
            Assert.Equal(TypeOfSale.Pos, node.TypeOfSale);
            Assert.Equal(SaleStatus.Estornada, node.Status);

            Assert.Equal("ELO DÉBITO", ApiEnum.ToText(Brand.EloDebito, "brand"));
            Assert.Equal(Brand.EloDebito, ApiEnum.FromText(typeof(Brand), "ELO DÉBITO"));
            Assert.Equal(SaleTypeOfPayment.CreditoAVista, ApiEnum.FromText(typeof(SaleTypeOfPayment), "Crédito à Vista"));
        }

        [Fact(DisplayName = "U13 enum Unknown (obrigatório não informado) é recusado antes de chamar a API")]
        public async Task U13_UnknownEnum_RejectedBeforeCall()
        {
            var error = Assert.Throws<ArgumentException>(() => Json.Serialize(new FeeSimulationRequest { Value = 10000 }));
            Assert.StartsWith("Informe typeOut", error.Message);

            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"));
            await Assert.ThrowsAsync<ArgumentException>(() =>
                TestClient.Create(fake).Simulator.ConsultPaymentFeesAsync(new FeeSimulationRequest { Value = 10000 }));
            Assert.Single(fake.Calls); // só o login; a simulação não saiu
        }

        [Fact(DisplayName = "U13 obrigatórios com padrão da API já nascem preenchidos")]
        public void U13_RequiredDefaults()
        {
            var payment = new BoletoPixRequestPayment();
            Assert.True(payment.ShowPixOnPDF);
            Assert.True(payment.ShowDocument);
            Assert.True(payment.ShowImagesBase64);
            Assert.Equal(CreditCardPaymentMethod.CreditCard, new CreditCardChargeRequestPayment().PaymentMethod);
            Assert.Equal(0, new CreditCardChargeRequestPayment().Installment); // padrão numérico (18) não é aplicado
        }

        [Fact(DisplayName = "U13 allOf: Order herda de OrderInput")]
        public void U13_AllOf_Inheritance()
        {
            var result = Json.Deserialize<BolepixResult>(
                "{\"paymentLink\":{\"paymentLinkId\":\"l1\",\"orders\":[{\"id\":\"o1\",\"orderIds\":[\"P1\"],\"description\":\"d\"}]},\"errors\":[]}");

            Order order = result.PaymentLink.Orders[0];
            OrderInput asInput = order;
            Assert.Equal("o1", order.Id);
            Assert.Equal(new[] { "P1" }, asInput.OrderIds);
            Assert.Equal("d", asInput.Description);
            Assert.Empty(result.Errors);
        }

        [Fact(DisplayName = "U13 simulador: nomes da API em maiúsculas viram propriedades PascalCase")]
        public void U13_FeeSimulation_Parsed()
        {
            var fees = Json.Deserialize<FeeSimulationResult>(
                "{\"CREDIT_CARD\":[{\"installment\":1,\"installment_amount\":104.99,\"total_amount\":104.99}],\"DEBIT\":{\"installment\":1},\"PIX\":{\"total_effective_cost\":0.99}}");

            Assert.Equal(1, fees.CreditCard[0].Installment);
            Assert.Equal(104.99m, fees.CreditCard[0].InstallmentAmount);
            Assert.NotNull(fees.Debit);
            Assert.Equal(0.99m, fees.Pix.TotalEffectiveCost);
        }

        [Fact(DisplayName = "U13 JsonConvert.DefaultSettings da aplicação não muda o que vai para a API")]
        public void U13_GlobalJsonSettings_Ignored()
        {
            var previous = JsonConvert.DefaultSettings;
            try
            {
                JsonConvert.DefaultSettings = () => new JsonSerializerSettings
                {
                    NullValueHandling = NullValueHandling.Include,
                    Formatting = Formatting.Indented,
                };
                Assert.Equal("{\"value\":10000,\"typeOut\":\"PRICE\"}", Json.Serialize(new FeeSimulationRequest { Value = 10000, TypeOut = TypeOut.Price }));

                // E o enum continua saindo com o texto da API mesmo no JSON da aplicação (útil para log).
                Assert.Contains("\"typeOut\": \"PRICE\"", JsonConvert.SerializeObject(new FeeSimulationRequest { TypeOut = TypeOut.Price }));
            }
            finally
            {
                JsonConvert.DefaultSettings = previous;
            }
        }
    }
}

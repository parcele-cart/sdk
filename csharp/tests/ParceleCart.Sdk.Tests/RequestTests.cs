using System;
using System.Linq;
using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests
{
    public class RequestTests
    {
        [Fact(DisplayName = "U13 parâmetros de consulta: mesmos nomes, vazios ficam de fora")]
        public async Task U13_QueryParameters_NamesAndEmptyValues()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "payment-link-list"));

            var page = await TestClient.Create(fake).PaymentLinks.ListAsync(new ListPaymentLinksParams
            {
                DateType = DateType.Creation,
                StartDate = "2026-09-01",
                EndDate = "2026-09-30",
                StartTime = "00:00:00",
                EndTime = "23:59:59",
                Page = 2,
                Order = string.Empty,
                Status = null,
            });

            Assert.Equal(PaymentLinkStatus.Pendente, page.Edges[0].Node.Status);
            Assert.False(page.PageInfo.HasNextPage);
            Assert.Equal(
                "/v1/payment-link/list?page=2&dateType=CREATION&startDate=2026-09-01&endDate=2026-09-30&startTime=00%3A00%3A00&endTime=23%3A59%3A59",
                fake.Calls[1].PathAndQuery);
            Assert.Equal("GET", fake.Calls[1].Method);
            Assert.Null(fake.Calls[1].Body);
        }

        [Fact(DisplayName = "U13 enums vão com o texto exato da API (acentos e espaços codificados)")]
        public async Task U13_QueryEnums_UseApiText()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(200, new { edges = new object[0] }));

            await TestClient.Create(fake).Sales.ListAsync(new ListSalesParams
            {
                OrderOrientation = OrderOrientation.Desc,
                OrderField = SaleOrderField.DateOfSale,
                StartDate = "2026-09-01",
                EndDate = "2026-09-30",
                StartTime = "00:00:00",
                EndTime = "23:59:59",
                Status = SaleStatus.Confirmada,
                TypeOfPayment = SaleTypeOfPayment.CreditoAVista,
                Brand = Brand.EloDebito,
                Installment = 3,
            });

            var query = fake.Calls[1].Uri.Query;
            Assert.StartsWith("?orderOrientation=DESC&orderField=dateOfSale&startDate=2026-09-01", query);
            Assert.Contains("&status=CONFIRMADA&typeOfPayment=Cr%C3%A9dito%20%C3%A0%20Vista&installment=3&brand=ELO%20D%C3%89BITO", query);
        }

        [Fact(DisplayName = "U13 enum obrigatório não informado é recusado antes de chamar a API")]
        public async Task U13_MissingRequiredEnum_RejectedBeforeCall()
        {
            var fake = new FakeHandler();

            var error = await Assert.ThrowsAsync<ArgumentException>(() => TestClient.Create(fake).PaymentLinks.ListAsync(new ListPaymentLinksParams
            {
                StartDate = "2026-09-01",
                EndDate = "2026-09-30",
                StartTime = "00:00:00",
                EndTime = "23:59:59",
            }));

            Assert.StartsWith("Informe dateType", error.Message);
            Assert.Empty(fake.Calls);
        }

        [Fact(DisplayName = "U13 parâmetros de caminho são codificados")]
        public async Task U13_PathParameters_AreEncoded()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(200, new { }), Respond.Json(200, new { }));
            var parcelecart = TestClient.Create(fake);

            await parcelecart.PaymentLinks.GetAsync("a/b c");
            await parcelecart.Sales.GetAsync(" venda?1 ");

            Assert.Equal(TestClient.Base + "/v1/payment-link/a%2Fb%20c", fake.Calls[1].Url);
            Assert.Equal(TestClient.Base + "/v1/sale/venda%3F1", fake.Calls[2].Url);
        }

        [Fact(DisplayName = "U13 cancel não manda corpo nem Content-Type")]
        public async Task U13_Cancel_HasNoBody()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "payment-link-cancel"));

            var result = await TestClient.Create(fake).PaymentLinks.CancelAsync("link-1");

            Assert.Contains("cancelado", result.Message);
            Assert.Equal("POST", fake.Calls[1].Method);
            Assert.Equal("/v1/payment-link/cancel/link-1", fake.Calls[1].Uri.AbsolutePath);
            Assert.Null(fake.Calls[1].Body);
            Assert.Null(fake.Calls[1].Header("Content-Type"));
        }

        [Fact(DisplayName = "U13 cada recurso chama a rota da documentação")]
        public async Task U13_EveryOperation_UsesDocumentedRoute()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Json(200, new { }), // receipt-pdf
                Respond.Json(200, new { }), // boleto-pix
                Respond.Json(200, new { }), // pix-qrcode
                Respond.Json(200, new { }), // simulator
                Respond.Json(200, new { })); // refresh-token
            var parcelecart = TestClient.Create(fake);

            await parcelecart.PaymentLinks.GetReceiptPdfAsync("link-1");
            await parcelecart.Charges.CreateBoletoPixAsync(new BoletoPixRequest
            {
                Customer = new Customer { Name = "Maria", Email = "maria@exemplo.com", Document = "00000000000" },
                Payment = new BoletoPixRequestPayment { DueDate = "2026-12-20", ValueLiquid = 25000 },
            });
            await parcelecart.Charges.GeneratePixQrCodeAsync(new PixQrCodeRequest
            {
                PaymentLink = new PixQrCodeRequestPaymentLink { ExpirationDate = "2026-12-31", ValueLiquid = 5000 },
            });
            await parcelecart.Simulator.ConsultPaymentFeesAsync(new FeeSimulationRequest { Value = 10000, TypeOut = TypeOut.Cents });
            await parcelecart.Auth.RefreshTokenAsync(new RefreshTokenRequest { Token = "t" });

            Assert.Equal(
                new[]
                {
                    "POST /v1/auth/login",
                    "GET /v1/payment-link/receipt-pdf/link-1",
                    "POST /v1/payment-link/add-payment-boleto-pix",
                    "POST /v1/payment/pix-qrcode/generate",
                    "POST /v1/simulator/consult-payment-fees",
                    "POST /v1/auth/refresh-token",
                },
                fake.Calls.Select(c => $"{c.Method} {c.Uri.AbsolutePath}").ToArray());
            Assert.Equal(
                "{\"customer\":{\"name\":\"Maria\",\"email\":\"maria@exemplo.com\",\"document\":\"00000000000\"},"
                + "\"payment\":{\"dueDate\":\"2026-12-20\",\"valueLiquid\":25000,\"showPixOnPDF\":true,\"showDocument\":true,\"showImagesBase64\":true}}",
                fake.Calls[2].Body);
            Assert.Equal("{\"value\":10000,\"typeOut\":\"CENTS\"}", fake.Calls[4].Body);
        }

        [Fact(DisplayName = "U14 recebíveis: número ganha dois dígitos, texto passa como veio")]
        public async Task U14_Receivables_PadNumbersKeepText()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(200, new { }), Respond.Json(200, new object[0]), Respond.Json(200, new { }));
            var parcelecart = TestClient.Create(fake);

            await parcelecart.Receivables.GetDailyAsync(2026, 9, 2);
            await parcelecart.Receivables.GetMonthlyAsync("2026", "11");
            await parcelecart.Receivables.GetDailyAsync("2026", "9", "2");

            Assert.Equal(TestClient.Base + "/v1/receivable/date/2026/09/02", fake.Calls[1].Url);
            Assert.Equal(TestClient.Base + "/v1/receivable/2026/11", fake.Calls[2].Url);
            Assert.Equal(TestClient.Base + "/v1/receivable/date/2026/9/2", fake.Calls[3].Url);
        }

        [Fact(DisplayName = "U14 recebíveis: data impossível é recusada antes de chamar a API")]
        public void U14_Receivables_InvalidNumbersRejected()
        {
            var fake = new FakeHandler();
            var parcelecart = TestClient.Create(fake);

            var month = Assert.Throws<ArgumentOutOfRangeException>(() => { _ = parcelecart.Receivables.GetDailyAsync(2026, 13, 1); });
            Assert.Equal("month", month.ParamName);
            Assert.StartsWith("O mês deve estar entre 1 e 12.", month.Message);
            Assert.Throws<ArgumentOutOfRangeException>(() => { _ = parcelecart.Receivables.GetMonthlyAsync(2026, 0); });
            Assert.Throws<ArgumentOutOfRangeException>(() => parcelecart.Receivables.GetDaily(2026, 2, 32));
            Assert.Throws<ArgumentException>(() => { _ = parcelecart.Receivables.GetMonthlyAsync("2026", " "); });
            Assert.Empty(fake.Calls);
        }

        [Fact(DisplayName = "U14 recebíveis do mês voltam como lista")]
        public async Task U14_MonthlyReceivables_ParsedAsList()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Fixture(200, "receivable-monthly"));

            var days = await TestClient.Create(fake).Receivables.GetMonthlyAsync(2026, 12);

            Assert.Equal(2, days.Count);
            Assert.Equal("2026-12-01", days[0].Day);
            Assert.Equal("R$ 1.250,00", days[0].Value);
        }

        [Fact(DisplayName = "U15 orders.Upsert envia o JSON e aceita corpo vazio")]
        public async Task U15_OrdersUpsert_SendsJsonAcceptsEmptyBody()
        {
            var fake = new FakeHandler(Respond.Fixture(200, "auth-login"), Respond.Json(200));

            await TestClient.Create(fake).Orders.UpsertAsync(new OrderUpsertRequest
            {
                IdTypeAllocated = "link-1",
                TypeAllocated = TypeAllocated.Payments,
                Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-1" }, Description = "Pedido de teste" } },
            });

            Assert.Equal(
                "{\"idTypeAllocated\":\"link-1\",\"typeAllocated\":\"PAYMENTS\",\"orders\":[{\"orderIds\":[\"PEDIDO-1\"],\"description\":\"Pedido de teste\"}]}",
                fake.Calls[1].Body);
            Assert.Equal("application/json", fake.Calls[1].Header("Content-Type"));
        }

        [Fact(DisplayName = "U15 feePayer é opcional: vai como veio e, sem ele, fica de fora")]
        public async Task U15_FeePayer_OptionalSentAsGiven()
        {
            var fake = new FakeHandler(
                Respond.Fixture(200, "auth-login"),
                Respond.Json(201, "{\"idPaymentLink\":\"link-1\",\"status\":\"PAGO\",\"feePayer\":\"ESTABLISHMENT\"}"),
                Respond.Fixture(201, "credit-card-pay"),
                Respond.Json(200, new { }),
                Respond.Json(200, new { }));
            var parcelecart = TestClient.Create(fake);
            var withFeePayer = TestClient.CardRequest();
            withFeePayer.Payment.FeePayer = CreditCardChargeRequestPaymentFeePayer.Establishment;

            var result = await parcelecart.Charges.PayWithCreditCardAsync(withFeePayer);
            await parcelecart.Charges.PayWithCreditCardAsync(TestClient.CardRequest());
            await parcelecart.Simulator.ConsultPaymentFeesAsync(new FeeSimulationRequest
            {
                Value = 10000,
                TypeOut = TypeOut.Cents,
                FeePayer = FeeSimulationRequestFeePayer.Customer,
            });
            await parcelecart.Simulator.ConsultPaymentFeesAsync(new FeeSimulationRequest { Value = 10000, TypeOut = TypeOut.Cents });

            Assert.Equal(CreditCardChargeResultFeePayer.Establishment, result.FeePayer);
            Assert.Equal("ESTABLISHMENT", (string)Newtonsoft.Json.Linq.JObject.Parse(fake.Calls[1].Body)["payment"]["feePayer"]);
            Assert.Null(Newtonsoft.Json.Linq.JObject.Parse(fake.Calls[2].Body)["payment"]["feePayer"]);
            Assert.Equal("{\"value\":10000,\"typeOut\":\"CENTS\",\"feePayer\":\"CUSTOMER\"}", fake.Calls[3].Body);
            Assert.Equal("{\"value\":10000,\"typeOut\":\"CENTS\"}", fake.Calls[4].Body);
        }

        [Fact(DisplayName = "U17 id vazio é recusado antes de chamar a API (já na chamada, antes da Task)")]
        public void U17_EmptyId_RejectedBeforeCall()
        {
            var fake = new FakeHandler();
            var parcelecart = TestClient.Create(fake);

            var error = Assert.Throws<ArgumentException>(() => { _ = parcelecart.Sales.GetAsync("  "); });
            Assert.StartsWith("Informe o id da venda.", error.Message);
            Assert.Equal("id", error.ParamName);
            Assert.Throws<ArgumentException>(() => parcelecart.PaymentLinks.Get(null));
            Assert.Throws<ArgumentNullException>(() => { _ = parcelecart.PaymentLinks.CreateAsync(null); });
            Assert.Throws<ArgumentNullException>(() => parcelecart.Orders.Upsert(null));
            Assert.Throws<ArgumentNullException>(() => parcelecart.Sales.List(null));
            Assert.Empty(fake.Calls);
        }
    }
}

// Cenários contra a API de verdade (sandbox ou release-v2).
// Catálogo e regras: ../../../../scenarios/README.md.
// Rodar: dotnet test --filter Category=E2E (com as variáveis PARCELECART_*).
// Sem as variáveis, tudo aparece como pulado e nada é chamado.
using System;
using System.Linq;
using System.Threading.Tasks;
using Xunit;

namespace ParceleCart.Sdk.Tests.Scenarios
{
    [Trait("Category", "E2E")]
    [TestCaseOrderer("ParceleCart.Sdk.Tests.Scenarios.ScenarioOrderer", "ParceleCart.Sdk.Tests")]
    public class ApiScenarios : IClassFixture<ScenarioContext>
    {
        private readonly ScenarioContext _run;

        public ApiScenarios(ScenarioContext run)
        {
            _run = run;
        }

        private ParceleCartClient Api => _run.Client;

        [ScenarioFact(DisplayName = "E01 login válido")]
        public async Task E01_ValidLogin()
        {
            var login = await Api.Auth.LoginAsync(new AuthLoginRequest
            {
                ClientId = ScenarioSettings.ClientId,
                ClientSecret = ScenarioSettings.ClientSecret,
            });

            Assert.False(string.IsNullOrEmpty(login.Token));
            Assert.Equal(3, login.Token.Split('.').Length);
        }

        [ScenarioFact(DisplayName = "E02 login inválido")]
        public async Task E02_InvalidLogin()
        {
            using (var wrong = new ParceleCartClient(ScenarioSettings.Options("segredo-invalido-cenario-e02")))
            {
                var error = await Assert.ThrowsAsync<AuthenticationException>(() => wrong.Sales.ListAsync(new ListSalesParams
                {
                    StartDate = _run.Today,
                    EndDate = _run.Today,
                    StartTime = "00:00:00",
                    EndTime = "23:59:59",
                }));
                Assert.Equal(401, error.Status);
            }
        }

        [ScenarioFact(DisplayName = "E03 simulador de taxas")]
        public async Task E03_FeeSimulator()
        {
            var fees = await Api.Simulator.ConsultPaymentFeesAsync(new FeeSimulationRequest { Value = 10000, TypeOut = TypeOut.Cents });

            Assert.True((fees.CreditCard?.Count ?? 0) >= 1, "Esperava ao menos uma condição de crédito.");
            Assert.NotNull(fees.Debit);
            Assert.NotNull(fees.Pix);
        }

        [ScenarioFact(DisplayName = "E04 criar link")]
        public async Task E04_CreateLink()
        {
            var link = await Api.PaymentLinks.CreateAsync(new PaymentLinkRequest
            {
                ValueLiquid = 100,
                ExpirationDate = _run.Tomorrow,
                Orders = new[] { new OrderInput { OrderIds = new[] { _run.RunTag + "-E04" }, Description = "Cenário E04 do SDK" } },
                AvailableLinkMethods = new[] { LinkMethod.PixQrCode, LinkMethod.Card },
            });
            _run.TrackOpenLink(link.Id);

            Assert.False(string.IsNullOrEmpty(link.Id));
            Assert.Matches("^https?://", link.PaymentUrl);
            Assert.Equal(PaymentLinkStatus.Pendente, link.Status);
            _run.LinkId = link.Id;
        }

        [ScenarioFact(DisplayName = "E05 consultar link")]
        public async Task E05_GetLink()
        {
            Skip.If(_run.LinkId == null, "Depende do E04.");
            var detail = await Api.PaymentLinks.GetAsync(_run.LinkId);

            Assert.Equal(_run.LinkId, detail.Id);
            Assert.Equal(PaymentLinkStatus.Pendente, detail.Status);
            Assert.Contains(_run.RunTag + "-E04", detail.Orders.SelectMany(order => order.OrderIds));
        }

        [ScenarioFact(DisplayName = "E06 listar links")]
        public async Task E06_ListLinks()
        {
            Skip.If(_run.LinkId == null, "Depende do E04.");
            var page = await Api.PaymentLinks.ListAsync(new ListPaymentLinksParams
            {
                DateType = DateType.Creation,
                StartDate = _run.Today,
                EndDate = _run.Today,
                StartTime = "00:00:00",
                EndTime = "23:59:59",
                OrderField = PaymentLinkOrderField.CreatedAt,
                OrderOrientation = OrderOrientation.Desc,
                Limit = 50,
            });

            Assert.NotNull(page.PageInfo);
            Assert.Contains(_run.LinkId, page.Edges.Select(edge => edge.Node?.Id));
        }

        [ScenarioFact(DisplayName = "E07 associar pedido")]
        public async Task E07_UpsertOrder()
        {
            Skip.If(_run.LinkId == null, "Depende do E04.");
            await Api.Orders.UpsertAsync(new OrderUpsertRequest
            {
                IdTypeAllocated = _run.LinkId,
                TypeAllocated = TypeAllocated.Payments,
                Orders = new[] { new OrderInput { OrderIds = new[] { _run.RunTag + "-E07" }, Description = "Cenário E07 do SDK" } },
            });
            var detail = await Api.PaymentLinks.GetAsync(_run.LinkId);

            Assert.Contains(_run.RunTag + "-E07", detail.Orders.SelectMany(order => order.OrderIds));
        }

        [ScenarioFact(DisplayName = "E08 cancelar link")]
        public async Task E08_CancelLink()
        {
            Skip.If(_run.LinkId == null, "Depende do E04.");
            var result = await Api.PaymentLinks.CancelAsync(_run.LinkId);
            Assert.False(string.IsNullOrEmpty(result.Message));
            _run.ForgetLink(_run.LinkId);

            var detail = await Api.PaymentLinks.GetAsync(_run.LinkId);
            Assert.Equal(PaymentLinkStatus.Cancelado, detail.Status);
        }

        [ScenarioFact(DisplayName = "E09 link inexistente")]
        public async Task E09_MissingLink()
        {
            var error = await Assert.ThrowsAsync<NotFoundException>(() => Api.PaymentLinks.GetAsync("00000000-0000-4000-8000-000000000000"));
            Assert.Equal(404, error.Status);
        }

        [ScenarioFact(DisplayName = "E10 dados inválidos")]
        public async Task E10_InvalidData()
        {
            // Sem Orders e com data inválida: quem valida é a API (o SDK não barra o corpo).
            var error = await Assert.ThrowsAsync<BadRequestException>(() =>
                Api.PaymentLinks.CreateAsync(new PaymentLinkRequest { ValueLiquid = 100, ExpirationDate = "data-invalida" }));
            Assert.NotEmpty(error.Messages);
        }

        [ScenarioFact(Requires = ScenarioRequirement.OutsideProduction, DisplayName = "E11 Pix QR Code")]
        public async Task E11_PixQrCode()
        {
            var pix = await Api.Charges.GeneratePixQrCodeAsync(new PixQrCodeRequest
            {
                PaymentLink = new PixQrCodeRequestPaymentLink
                {
                    ExpirationDate = _run.Tomorrow,
                    ValueLiquid = 100,
                    Orders = new[] { new OrderInput { OrderIds = new[] { _run.RunTag + "-E11" } } },
                },
            });
            _run.TrackOpenLink(pix.IdPaymentLink);

            Assert.False(string.IsNullOrEmpty(pix.IdPaymentLink));
            Assert.False(string.IsNullOrEmpty(pix.PixQrCode?.Emv));
        }

        [ScenarioFact(DisplayName = "E12 listar vendas")]
        public async Task E12_ListSales()
        {
            var page = await Api.Sales.ListAsync(new ListSalesParams
            {
                StartDate = _run.WeekAgo,
                EndDate = _run.Today,
                StartTime = "00:00:00",
                EndTime = "23:59:59",
                Limit = 5,
            });

            Assert.NotNull(page.PageInfo);
            _run.SaleId = page.Edges?.FirstOrDefault()?.Node?.Id;
        }

        [ScenarioFact(DisplayName = "E13 consultar venda")]
        public async Task E13_GetSale()
        {
            Skip.If(_run.SaleId == null, "O E12 não trouxe vendas.");
            var sale = await Api.Sales.GetAsync(_run.SaleId);
            Assert.Equal(_run.SaleId, sale.Id);
        }

        [ScenarioFact(DisplayName = "E14 recebíveis do mês")]
        public async Task E14_MonthlyReceivables()
        {
            var days = await Api.Receivables.GetMonthlyAsync(_run.Year, _run.Month);
            Assert.NotNull(days);
        }

        [ScenarioFact(DisplayName = "E15 recebíveis do dia")]
        public async Task E15_DailyReceivables()
        {
            var receivables = await Api.Receivables.GetDailyAsync(_run.Year, _run.Month, _run.Day);
            Assert.NotNull(receivables);
        }

        [ScenarioFact(Requires = ScenarioRequirement.Card, DisplayName = "E16 cobrança no cartão")]
        public async Task E16_CreditCardCharge()
        {
            var result = await Api.Charges.PayWithCreditCardAsync(new CreditCardChargeRequest
            {
                Customer = new Customer { Name = "Cliente Teste SDK", Email = "sdk-e2e@example.com", Document = ScenarioSettings.Document },
                Payment = new CreditCardChargeRequestPayment { Installment = 1 },
                CardInfo = new CardInfo
                {
                    Number = ScenarioSettings.Card("NUMBER") ?? string.Empty,
                    HolderName = ScenarioSettings.Card("HOLDER") ?? "CLIENTE TESTE",
                    Month = int.Parse(ScenarioSettings.Card("MONTH") ?? "12"),
                    Year = int.Parse(ScenarioSettings.Card("YEAR") ?? (DateTime.UtcNow.Year + 2).ToString()),
                    Cvv = ScenarioSettings.Card("CVV") ?? string.Empty,
                },
                PaymentLink = new CreditCardChargeRequestPaymentLink
                {
                    ValueBrute = 100,
                    Orders = new[] { new OrderInput { OrderIds = new[] { _run.RunTag + "-E16" } } },
                    ExpirationDate = _run.Tomorrow,
                },
            });

            // Marca o link antes de conferir: se o status vier inesperado, ele ainda é cancelado no fim.
            _run.TrackOpenLink(result.IdPaymentLink);
            if (result.Status == CreditCardChargeStatus.Pago)
            {
                _run.ForgetLink(result.IdPaymentLink); // pago não se cancela
                _run.PaidCardLinkId = result.IdPaymentLink;
            }

            Assert.False(string.IsNullOrEmpty(result.IdPaymentLink));
            Assert.NotNull(result.Status);
            Assert.NotEqual(CreditCardChargeStatus.Unknown, result.Status);
        }

        [ScenarioFact(Requires = ScenarioRequirement.Card, DisplayName = "E17 comprovante")]
        public async Task E17_Receipt()
        {
            Skip.If(_run.PaidCardLinkId == null, "O E16 não terminou pago.");
            var receipt = await Api.PaymentLinks.GetReceiptPdfAsync(_run.PaidCardLinkId);
            Assert.Matches("^https?://", receipt.UrlPdf);
        }

        [ScenarioFact(Requires = ScenarioRequirement.Bolepix, DisplayName = "E18 Bolepix")]
        public async Task E18_Bolepix()
        {
            var result = await Api.Charges.CreateBoletoPixAsync(new BoletoPixRequest
            {
                Customer = new Customer { Name = "Cliente Teste SDK", Email = "sdk-e2e@example.com", Document = ScenarioSettings.Document },
                Payment = new BoletoPixRequestPayment
                {
                    DueDate = _run.Tomorrow,
                    ValueLiquid = 500,
                    Orders = new[] { new OrderInput { OrderIds = new[] { _run.RunTag + "-E18" } } },
                    ShowPixOnPDF = true,
                    ShowDocument = true,
                    ShowImagesBase64 = false,
                },
            });
            var id = result.PaymentLink?.PaymentLinkId;
            _run.TrackOpenLink(id);

            Assert.False(string.IsNullOrEmpty(id));
        }
    }
}

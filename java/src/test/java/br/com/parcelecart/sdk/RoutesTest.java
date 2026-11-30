package br.com.parcelecart.sdk;

import static br.com.parcelecart.sdk.FakeApi.fixture;
import static br.com.parcelecart.sdk.FakeApi.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.com.parcelecart.sdk.model.AuthLoginRequest;
import br.com.parcelecart.sdk.model.BolepixResult;
import br.com.parcelecart.sdk.model.BoletoPixRequest;
import br.com.parcelecart.sdk.model.BoletoPixRequestPayment;
import br.com.parcelecart.sdk.model.CreditCardChargeResult;
import br.com.parcelecart.sdk.model.Customer;
import br.com.parcelecart.sdk.model.DateType;
import br.com.parcelecart.sdk.model.FeeSimulationRequest;
import br.com.parcelecart.sdk.model.FeeSimulationResult;
import br.com.parcelecart.sdk.model.OrderUpsertRequest;
import br.com.parcelecart.sdk.model.PixQrCodeRequest;
import br.com.parcelecart.sdk.model.PixQrCodeRequestPaymentLink;
import br.com.parcelecart.sdk.model.PixQrCodeResult;
import br.com.parcelecart.sdk.model.RefreshTokenRequest;
import br.com.parcelecart.sdk.model.TypeAllocated;
import br.com.parcelecart.sdk.model.TypeOut;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Rotas do contrato")
class RoutesTest {

    private final FakeApi api = new FakeApi();

    @AfterEach
    void stop() {
        api.close();
    }

    @Test
    @DisplayName("U13 os 16 métodos chamam o método HTTP e a rota da tabela do contrato")
    void allSixteenRoutes() {
        api.withLogin()
                .on("POST /v1/auth/refresh-token", json(200, "{\"newToken\":\"t\"}"))
                .on("POST /v1/payment-link", fixture(200, "payment-link-create"))
                .on("GET /v1/payment-link/list", fixture(200, "payment-link-list"))
                .on("GET /v1/payment-link/l1", json(200, "{\"id\":\"l1\",\"payments\":[{\"id_sale\":null,\"type\":\"PIX\"}]}"))
                .on("GET /v1/payment-link/receipt-pdf/l1", json(200, "{\"urlPdf\":\"https://x/r.pdf\",\"data\":"
                        + "{\"header\":{\"title\":\"Comprovante\"},\"body\":[{\"title\":\"Pagamento\",\"content\":"
                        + "[{\"key\":\"Valor\",\"value\":\"R$ 1,00\",\"isLarge\":true}]}]}}"))
                .on("POST /v1/payment-link/cancel/l1", fixture(200, "payment-link-cancel"))
                .on("POST /v1/payment-link/add-payment-boleto-pix", json(200, "{\"paymentLink\":{\"paymentLinkId\":\"l2\","
                        + "\"imageBase64\":{\"qrCode\":{\"pix\":\"abc\"}}},\"payment\":{\"boleto\":{\"bankLine\":\"123\"}},"
                        + "\"errors\":[]}"))
                .on("POST /v1/payment/pix-qrcode/generate", json(200, "{\"idPaymentLink\":\"l3\",\"pixQrCode\":"
                        + "{\"emv\":\"000201\",\"qrcode\":{\"base64\":\"aGk=\"}},\"errors\":[\"aviso\"]}"))
                .on("POST /v1/payment/credit-card/pay", fixture(201, "credit-card-pay"))
                .on("POST /v1/order", FakeApi.empty(200))
                .on("GET /v1/sale/list", json(200, "{\"pageInfo\":{},\"edges\":[{\"cursor\":\"MQ==\",\"node\":{\"id\":\"s1\"}}]}"))
                .on("GET /v1/sale/s1", json(200, "{\"id\":\"s1\",\"fee_tr\":\"1,99%\",\"endToEnd\":null}"))
                .on("GET /v1/receivable/date/2026/09/02", json(200, "{\"cardReceivables\":[{\"brand\":\"VISA\","
                        + "\"creditValue\":\"R$ 10,00\"}],\"pixReceivables\":\"R$ 0,00\"}"))
                .on("GET /v1/receivable/2026/12", fixture(200, "receivable-monthly"))
                .on("POST /v1/simulator/consult-payment-fees", json(200, "{\"CREDIT_CARD\":[{\"installment\":1,"
                        + "\"installment_amount\":100.5,\"total_effective_cost\":2.1}],\"DEBIT\":{\"installment\":1},"
                        + "\"PIX\":{\"total_amount\":100}}"));
        ParceleCart parcelecart = TestSupport.client(api);

        assertNotNull(parcelecart.auth().login(new AuthLoginRequest().clientId("a").clientSecret("b")).getToken());
        assertEquals("t", parcelecart.auth().refreshToken(new RefreshTokenRequest().token("x")).getNewToken());
        assertEquals("8f1c2a4e-0000-4000-8000-000000000001",
                parcelecart.paymentLinks().create(TestSupport.paymentLinkRequest()).getId());
        assertEquals(1, parcelecart.paymentLinks().list(PaymentLinkListParams.builder()
                .dateType(DateType.CREATION).startDate("2026-09-01").endDate("2026-09-30")
                .startTime("00:00:00").endTime("23:59:59").build()).getEdges().size());
        assertNull(parcelecart.paymentLinks().get("l1").getPayments().get(0).getId_sale());
        assertEquals(Boolean.TRUE, parcelecart.paymentLinks().getReceiptPdf("l1").getData().getBody().get(0)
                .getContent().get(0).getIsLarge());
        assertNotNull(parcelecart.paymentLinks().cancel("l1").getMessage());
        BolepixResult bolepix = parcelecart.charges().createBoletoPix(new BoletoPixRequest()
                .customer(new Customer().name("Cliente Teste").email("cliente@exemplo.com").document("00000000000"))
                .payment(new BoletoPixRequestPayment().dueDate("2026-12-31").valueLiquid(500)
                        .showPixOnPDF(true).showDocument(true).showImagesBase64(false)));
        assertEquals("abc", bolepix.getPaymentLink().getImageBase64().getQrCode().getPix());
        assertEquals("123", bolepix.getPayment().getBoleto().getBankLine());
        PixQrCodeResult pix = parcelecart.charges().generatePixQrCode(new PixQrCodeRequest()
                .paymentLink(new PixQrCodeRequestPaymentLink().expirationDate("2026-12-31").valueLiquid(100)));
        assertEquals("aGk=", pix.getPixQrCode().getQrcode().getBase64());
        assertEquals(List.of("aviso"), pix.getErrors());
        CreditCardChargeResult card = parcelecart.charges().payWithCreditCard(TestSupport.cardRequest());
        assertEquals(CreditCardChargeResult.Status.PAGO, card.getStatus());
        parcelecart.orders().upsert(new OrderUpsertRequest().idTypeAllocated("l1").typeAllocated(TypeAllocated.SALES));
        assertEquals("s1", parcelecart.sales().list(SaleListParams.builder()
                .startDate("2026-09-01").endDate("2026-09-30").startTime("00:00:00").endTime("23:59:59").build()).getEdges().get(0).getNode().getId());
        assertEquals("1,99%", parcelecart.sales().get("s1").getFee_tr());
        assertEquals("VISA", parcelecart.receivables().getDaily(2026, 9, 2).getCardReceivables().get(0).getBrand());
        assertEquals(2, parcelecart.receivables().getMonthly(2026, 12).size());
        FeeSimulationResult fees = parcelecart.simulator().consultPaymentFees(
                new FeeSimulationRequest().value(10000).typeOut(TypeOut.CENTS));
        assertEquals(new BigDecimal("100.5"), fees.getCREDIT_CARD().get(0).getInstallment_amount());
        assertEquals(new BigDecimal("100"), fees.getPIX().getTotal_amount());

        List<String> routes = api.requests().stream().map(FakeApi.Recorded::route).collect(Collectors.toList());
        assertEquals(List.of(
                "POST /v1/auth/login",
                "POST /v1/auth/refresh-token",
                "POST /v1/auth/login",
                "POST /v1/payment-link",
                "GET /v1/payment-link/list",
                "GET /v1/payment-link/l1",
                "GET /v1/payment-link/receipt-pdf/l1",
                "POST /v1/payment-link/cancel/l1",
                "POST /v1/payment-link/add-payment-boleto-pix",
                "POST /v1/payment/pix-qrcode/generate",
                "POST /v1/payment/credit-card/pay",
                "POST /v1/order",
                "GET /v1/sale/list",
                "GET /v1/sale/s1",
                "GET /v1/receivable/date/2026/09/02",
                "GET /v1/receivable/2026/12",
                "POST /v1/simulator/consult-payment-fees"), routes);
    }
}

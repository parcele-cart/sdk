package br.com.parcelecart.sdk;

import static br.com.parcelecart.sdk.FakeApi.fixture;
import static br.com.parcelecart.sdk.FakeApi.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.parcelecart.sdk.model.Brand;
import br.com.parcelecart.sdk.model.CreditCardChargeRequest;
import br.com.parcelecart.sdk.model.CreditCardChargeRequestPayment;
import br.com.parcelecart.sdk.model.CreditCardChargeResult;
import br.com.parcelecart.sdk.model.FeeSimulationRequest;
import br.com.parcelecart.sdk.model.LinkMethod;
import br.com.parcelecart.sdk.model.DateType;
import br.com.parcelecart.sdk.model.OrderInput;
import br.com.parcelecart.sdk.model.OrderOrientation;
import br.com.parcelecart.sdk.model.OrderUpsertRequest;
import br.com.parcelecart.sdk.model.PaymentLinkListResponse;
import br.com.parcelecart.sdk.model.PaymentLinkStatus;
import br.com.parcelecart.sdk.model.SaleStatus;
import br.com.parcelecart.sdk.model.TypeAllocated;
import br.com.parcelecart.sdk.model.TypeOfSale;
import br.com.parcelecart.sdk.model.TypeOut;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Montagem das requisições")
class RequestBuildingTest {

    private final FakeApi api = new FakeApi();

    @AfterEach
    void stop() {
        api.close();
    }

    @Test
    @DisplayName("U13 parâmetros de consulta: mesmos nomes, vazios ficam de fora")
    void paymentLinkQuery() {
        api.withLogin().on("GET /v1/payment-link/list", fixture(200, "payment-link-list"));

        PaymentLinkListResponse page = TestSupport.client(api).paymentLinks().list(PaymentLinkListParams.builder()
                .dateType(DateType.CREATION)
                .startDate("2026-09-01")
                .endDate("2026-09-30")
                .startTime("00:00:00")
                .endTime("23:59:59")
                .page(2)
                .status(null)
                .order("")
                .build());

        assertEquals(PaymentLinkStatus.PENDENTE, page.getEdges().get(0).getNode().getStatus());
        assertEquals(1, page.getPageInfo().getTotalItems());
        FakeApi.Recorded call = api.requests("GET /v1/payment-link/list").get(0);
        // Ordem da documentação: orderOrientation, orderField, page, limit, dateType, startDate...
        assertEquals("page=2&dateType=CREATION&startDate=2026-09-01&endDate=2026-09-30&startTime=00:00:00"
                + "&endTime=23:59:59", call.decodedQuery);
        assertNull(call.header("Content-Type"));
        assertEquals("", call.body);
    }

    @Test
    @DisplayName("U13 vendas: todos os filtros com os nomes da documentação e texto codificado")
    void saleQueryWithAllFilters() {
        api.withLogin().on("GET /v1/sale/list", json(200, "{\"pageInfo\":{\"totalItems\":0},\"edges\":[]}"));

        TestSupport.client(api).sales().list(SaleListParams.builder()
                .orderOrientation(OrderOrientation.DESC)
                .orderField(SaleListParams.OrderField.DATE_OF_SALE)
                .page(1)
                .limit(5)
                .startDate("2026-09-01")
                .endDate("2026-09-30")
                .startTime("00:00:00")
                .endTime("23:59:59")
                .status(SaleStatus.CONFIRMADA)
                .order("PEDIDO 1&2")
                .typeOfPayment(SaleListParams.TypeOfPayment.CREDITO_A_VISTA)
                .typeOfSale(TypeOfSale.LINK)
                .installment(3)
                .minValueLiquid("1000")
                .maxValueLiquid("50000")
                .minValueBrute("1100")
                .maxValueBrute("51000")
                .brand(Brand.ELO_DEBITO)
                .build());

        FakeApi.Recorded call = api.requests("GET /v1/sale/list").get(0);
        assertEquals("orderOrientation=DESC&orderField=dateOfSale&page=1&limit=5&startDate=2026-09-01"
                + "&endDate=2026-09-30&startTime=00%3A00%3A00&endTime=23%3A59%3A59&status=CONFIRMADA"
                + "&order=PEDIDO%201%262&typeOfPayment=Cr%C3%A9dito%20%C3%A0%20Vista&typeOfSale=LINK"
                + "&installment=3&minValueLiquid=1000&maxValueLiquid=50000&minValueBrute=1100"
                + "&maxValueBrute=51000&brand=ELO%20D%C3%89BITO", call.rawQuery);
    }

    @Test
    @DisplayName("U13 enum UNKNOWN não pode ir como filtro")
    void unknownEnumIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> SaleListParams.builder().startDate("2026-09-01").endDate("2026-09-30")
                        .startTime("00:00:00").endTime("23:59:59").status(SaleStatus.UNKNOWN).build());
        assertTrue(error.getMessage().contains("UNKNOWN"), error.getMessage());
    }

    @Test
    @DisplayName("U17 filtro obrigatório faltando na listagem é recusado antes de chamar a API")
    void missingRequiredFiltersAreRejected() {
        assertEquals("Informe o dateType (DateType.DUE_DATE, CREATION, UPDATE ou PAYMENT_DATE).",
                assertThrows(IllegalArgumentException.class, () -> PaymentLinkListParams.builder()
                        .startDate("2026-09-01").endDate("2026-09-30").startTime("00:00:00").endTime("23:59:59")
                        .build()).getMessage());
        assertEquals("Informe o startDate, no formato AAAA-MM-DD.",
                assertThrows(IllegalArgumentException.class, () -> PaymentLinkListParams.builder()
                        .dateType(DateType.CREATION).endDate("2026-09-30").startTime("00:00:00").endTime("23:59:59")
                        .build()).getMessage());
        assertEquals("Informe o endTime, no formato HH:mm:ss.",
                assertThrows(IllegalArgumentException.class, () -> PaymentLinkListParams.builder()
                        .dateType(DateType.CREATION).startDate("2026-09-01").endDate("2026-09-30")
                        .startTime("00:00:00").endTime("  ").build()).getMessage());
        assertEquals("Informe o startDate, no formato AAAA-MM-DD.",
                assertThrows(IllegalArgumentException.class, () -> SaleListParams.builder().build()).getMessage());
        assertEquals("Informe o endDate, no formato AAAA-MM-DD.",
                assertThrows(IllegalArgumentException.class, () -> SaleListParams.builder()
                        .startDate("2026-09-01").startTime("00:00:00").endTime("23:59:59").build()).getMessage());
        assertEquals("Informe o startTime, no formato HH:mm:ss.",
                assertThrows(IllegalArgumentException.class, () -> SaleListParams.builder()
                        .startDate("2026-09-01").endDate("2026-09-30").startTime("").endTime("23:59:59")
                        .build()).getMessage());
        assertTrue(api.requests().isEmpty());
    }

    @Test
    @DisplayName("U17 enum UNKNOWN no corpo é recusado antes de chamar a API")
    void unknownEnumInBodyIsRejected() {
        api.withLogin().on("POST /v1/simulator/consult-payment-fees", json(200, "{}"))
                .on("POST /v1/payment/credit-card/pay", json(201, "{}"));
        ParceleCart parcelecart = TestSupport.client(api);

        IllegalArgumentException simulator = assertThrows(IllegalArgumentException.class,
                () -> parcelecart.simulator().consultPaymentFees(
                        new FeeSimulationRequest().value(10000).typeOut(TypeOut.UNKNOWN)));
        CreditCardChargeRequest card = TestSupport.cardRequest();
        card.getPayment().paymentMethod(CreditCardChargeRequestPayment.PaymentMethod.UNKNOWN);
        IllegalArgumentException nested = assertThrows(IllegalArgumentException.class,
                () -> parcelecart.charges().payWithCreditCard(card));
        IllegalArgumentException inList = assertThrows(IllegalArgumentException.class,
                () -> parcelecart.paymentLinks().create(TestSupport.paymentLinkRequest()
                        .availableLinkMethods(List.of(LinkMethod.CARD, LinkMethod.UNKNOWN))));

        assertEquals("O valor UNKNOWN de TypeOut não pode ser enviado à API: use um dos valores conhecidos.",
                simulator.getMessage());
        assertEquals("O valor UNKNOWN de CreditCardChargeRequestPayment.PaymentMethod não pode ser enviado à API: "
                + "use um dos valores conhecidos.", nested.getMessage());
        assertTrue(inList.getMessage().contains("LinkMethod"));
        assertFalse(nested.getMessage().contains(TestSupport.CARD_NUMBER));
        assertTrue(api.requests().isEmpty(), "nenhuma chamada deveria ter saído");
    }

    @Test
    @DisplayName("U13 parâmetros de caminho são codificados")
    void pathIsEncoded() {
        api.withLogin().on("GET /v1/payment-link/a%2Fb%20c", json(200, "{}"))
                .on("GET /v1/sale/%C3%A7%3F%23", json(200, "{}"));
        ParceleCart parcelecart = TestSupport.client(api);

        parcelecart.paymentLinks().get("a/b c");
        parcelecart.sales().get("ç?#");

        assertEquals(1, api.count("GET /v1/payment-link/a%2Fb%20c"));
        assertEquals(1, api.count("GET /v1/sale/%C3%A7%3F%23"));
    }

    @Test
    @DisplayName("U13 cancel não manda corpo nem Content-Type")
    void cancelHasNoBody() {
        api.withLogin().on("POST /v1/payment-link/cancel/link-1", fixture(200, "payment-link-cancel"));

        String message = TestSupport.client(api).paymentLinks().cancel("link-1").getMessage();

        assertTrue(message.contains("cancelado"));
        FakeApi.Recorded call = api.requests("POST /v1/payment-link/cancel/link-1").get(0);
        assertEquals("", call.body);
        assertNull(call.header("Content-Type"));
    }

    @Test
    @DisplayName("U14 recebíveis: número ganha dois dígitos, texto passa como veio")
    void receivablePaths() {
        api.withLogin().on("GET /v1/receivable/date/2026/09/02", json(200, "{\"pixReceivables\":\"R$ 0,00\"}"))
                .on("GET /v1/receivable/2026/11", json(200, "[]"))
                .on("GET /v1/receivable/date/2026/12/31", json(200, "{}"))
                .on("GET /v1/receivable/2026/01", json(200, "[]"));
        ParceleCart parcelecart = TestSupport.client(api);

        assertEquals("R$ 0,00", parcelecart.receivables().getDaily(2026, 9, 2).getPixReceivables());
        assertTrue(parcelecart.receivables().getMonthly("2026", "11").isEmpty());
        parcelecart.receivables().getDaily(" 2026 ", "12", "31");
        parcelecart.receivables().getMonthly(2026, 1);

        List<String> routes = api.requests().stream().map(FakeApi.Recorded::route)
                .filter(r -> !r.equals(FakeApi.LOGIN)).collect(java.util.stream.Collectors.toList());
        assertEquals(List.of("GET /v1/receivable/date/2026/09/02", "GET /v1/receivable/2026/11",
                "GET /v1/receivable/date/2026/12/31", "GET /v1/receivable/2026/01"), routes);
    }

    @Test
    @DisplayName("U15 orders.upsert envia o JSON e aceita corpo vazio")
    void upsertSendsJsonAndAcceptsEmptyBody() {
        api.withLogin().on("POST /v1/order", FakeApi.empty(200), FakeApi.empty(204));
        OrderUpsertRequest request = new OrderUpsertRequest()
                .idTypeAllocated("link-1")
                .typeAllocated(TypeAllocated.PAYMENTS)
                .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-1")).description("Pedido de teste")));
        ParceleCart parcelecart = TestSupport.client(api);

        parcelecart.orders().upsert(request);
        parcelecart.orders().upsert(request);

        FakeApi.Recorded call = api.requests("POST /v1/order").get(0);
        assertEquals("application/json", call.header("Content-Type"));
        assertEquals(TestSupport.json("{\"idTypeAllocated\":\"link-1\",\"typeAllocated\":\"PAYMENTS\","
                + "\"orders\":[{\"orderIds\":[\"PEDIDO-1\"],\"description\":\"Pedido de teste\"}]}"),
                TestSupport.json(call.body));
    }

    @Test
    @DisplayName("U15 feePayer é opcional: vai como veio e, sem ele, fica de fora")
    void feePayerIsOptional() {
        api.withLogin()
                .on("POST /v1/payment/credit-card/pay",
                        json(201, "{\"idPaymentLink\":\"link-1\",\"status\":\"PAGO\",\"feePayer\":\"ESTABLISHMENT\"}"),
                        json(201, "{\"idPaymentLink\":\"link-2\",\"status\":\"PAGO\"}"))
                .on("POST /v1/simulator/consult-payment-fees", json(200, "{}"), json(200, "{}"));
        ParceleCart parcelecart = TestSupport.client(api);
        CreditCardChargeRequest withFeePayer = TestSupport.cardRequest();
        withFeePayer.getPayment().feePayer(CreditCardChargeRequestPayment.FeePayer.ESTABLISHMENT);

        CreditCardChargeResult result = parcelecart.charges().payWithCreditCard(withFeePayer);
        parcelecart.charges().payWithCreditCard(TestSupport.cardRequest());
        parcelecart.simulator().consultPaymentFees(new FeeSimulationRequest().value(10000).typeOut(TypeOut.CENTS)
                .feePayer(FeeSimulationRequest.FeePayer.CUSTOMER));
        parcelecart.simulator().consultPaymentFees(new FeeSimulationRequest().value(10000).typeOut(TypeOut.CENTS));

        assertEquals(CreditCardChargeResult.FeePayer.ESTABLISHMENT, result.getFeePayer());
        List<FakeApi.Recorded> cards = api.requests("POST /v1/payment/credit-card/pay");
        assertEquals("ESTABLISHMENT", TestSupport.json(cards.get(0).body).get("payment").get("feePayer").asText());
        assertFalse(TestSupport.json(cards.get(1).body).get("payment").has("feePayer"));
        List<FakeApi.Recorded> simulations = api.requests("POST /v1/simulator/consult-payment-fees");
        assertEquals(TestSupport.json("{\"value\":10000,\"typeOut\":\"CENTS\",\"feePayer\":\"CUSTOMER\"}"),
                TestSupport.json(simulations.get(0).body));
        assertFalse(TestSupport.json(simulations.get(1).body).has("feePayer"));
    }
}

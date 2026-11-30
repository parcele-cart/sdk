package br.com.parcelecart.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.parcelecart.sdk.model.Brand;
import br.com.parcelecart.sdk.model.BolepixResult;
import br.com.parcelecart.sdk.model.BoletoPixRequestPayment;
import br.com.parcelecart.sdk.model.CreditCardChargeRequestPayment;
import br.com.parcelecart.sdk.model.FeeSimulationCondition;
import br.com.parcelecart.sdk.model.FeeSimulationResult;
import br.com.parcelecart.sdk.model.LinkMethod;
import br.com.parcelecart.sdk.model.Order;
import br.com.parcelecart.sdk.model.OrderInput;
import br.com.parcelecart.sdk.model.PaymentLink;
import br.com.parcelecart.sdk.model.PaymentLinkListResponse;
import br.com.parcelecart.sdk.model.PaymentLinkRequest;
import br.com.parcelecart.sdk.model.PaymentLinkStatus;
import br.com.parcelecart.sdk.model.ReceivableMonthlyItem;
import br.com.parcelecart.sdk.model.SaleDetail;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Modelos gerados do openapi.json")
class ModelsTest {

    private final ObjectMapper sdk = Json.newMapper();

    @Test
    @DisplayName("Modelos: lê os fixtures com os nomes e unidades da API")
    void readsFixtures() throws Exception {
        PaymentLink link = sdk.readValue(FakeApi.fixtureText("payment-link-create"), PaymentLink.class);
        assertEquals(new BigDecimal("150.75"), link.getValueLiquid());
        assertEquals("2026-12-31", link.getExpirationDate());
        assertEquals("CARD,PIX_QR_CODE,BOLETO", link.getAvailableLinkMethods());
        assertNull(link.getUrlRedirect());

        PaymentLinkListResponse page = sdk.readValue(FakeApi.fixtureText("payment-link-list"), PaymentLinkListResponse.class);
        assertEquals("MQ==", page.getEdges().get(0).getCursor());
        assertEquals(Boolean.FALSE, page.getPageInfo().getHasNextPage());

        List<ReceivableMonthlyItem> days = sdk.readValue(FakeApi.fixtureText("receivable-monthly"),
                new TypeReference<List<ReceivableMonthlyItem>>() { });
        assertEquals("R$ 0,00", days.get(1).getValue());
    }

    @Test
    @DisplayName("Modelos: campo e valor de enum desconhecidos não quebram a leitura")
    void toleratesUnknownFieldsAndEnums() throws Exception {
        String body = "{\"id\":\"l1\",\"status\":\"STATUS_NOVO\",\"campoNovo\":{\"a\":1}}";

        PaymentLink viaSdk = sdk.readValue(body, PaymentLink.class);
        // Também com um ObjectMapper padrão, do jeito que o integrador talvez use.
        PaymentLink viaPlainMapper = new ObjectMapper().readValue(body, PaymentLink.class);

        assertEquals(PaymentLinkStatus.UNKNOWN, viaSdk.getStatus());
        assertEquals(viaSdk, viaPlainMapper);
        assertEquals(PaymentLinkStatus.PAGO, PaymentLinkStatus.fromValue("PAGO"));
        assertNull(PaymentLinkStatus.fromValue(null));
    }

    @Test
    @DisplayName("Modelos: com um ObjectMapper próprio, UNKNOWN vira null (repassar a resposta não quebra)")
    void unknownWithPlainMapperIsNull() throws Exception {
        PaymentLink link = sdk.readValue("{\"id\":\"l1\",\"status\":\"STATUS_NOVO\"}", PaymentLink.class);

        String json = new ObjectMapper().writeValueAsString(link);

        assertEquals(TestSupport.json("{\"id\":\"l1\",\"status\":null}"), TestSupport.json(json));
    }

    @Test
    @DisplayName("Modelos: enum envia o texto exato da API, com acento e espaço")
    void enumsUseApiText() throws Exception {
        assertEquals("\"ELO DÉBITO\"", sdk.writeValueAsString(Brand.ELO_DEBITO));
        assertEquals(Brand.ELO_CREDITO, sdk.readValue("\"ELO CREDITO\"", Brand.class));
        assertEquals("CREDIT_CARD", CreditCardChargeRequestPayment.PaymentMethod.CREDIT_CARD.getValue());
        assertEquals("PIX_QR_CODE", LinkMethod.PIX_QR_CODE.toString());
    }

    @Test
    @DisplayName("Modelos: requisição sem nulos e valor em centavos sem notação científica")
    void serializesRequests() throws Exception {
        PaymentLinkRequest request = new PaymentLinkRequest()
                .valueLiquid(new BigDecimal("1.5075E+4"))
                .expirationDate("2026-12-31")
                .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-123")).type("ORDER")))
                .availableLinkMethods(List.of(LinkMethod.CARD, LinkMethod.PIX_QR_CODE));

        JsonNode json = TestSupport.json(sdk.writeValueAsString(request));

        assertEquals(TestSupport.json("{\"valueLiquid\":15075,\"expirationDate\":\"2026-12-31\","
                + "\"orders\":[{\"orderIds\":[\"PEDIDO-123\"],\"type\":\"ORDER\"}],"
                + "\"availableLinkMethods\":[\"CARD\",\"PIX_QR_CODE\"]}"), json);
        assertTrue(sdk.writeValueAsString(request).contains("\"valueLiquid\":15075"));
    }

    @Test
    @DisplayName("Modelos: boolean e enum com default começam com o padrão; número não")
    void booleanAndEnumDefaults() throws Exception {
        BoletoPixRequestPayment boleto = new BoletoPixRequestPayment().dueDate("2026-12-20").valueLiquid(25000);
        CreditCardChargeRequestPayment card = new CreditCardChargeRequestPayment();

        assertEquals(Boolean.TRUE, boleto.getShowPixOnPDF());
        assertEquals(Boolean.TRUE, boleto.getShowDocument());
        assertEquals(Boolean.TRUE, boleto.getShowImagesBase64());
        assertEquals(CreditCardChargeRequestPayment.PaymentMethod.CREDIT_CARD, card.getPaymentMethod());
        assertNull(card.getInstallment(), "installment (padrão 18 na API) não pode ser preenchido sozinho");
        assertNull(new OrderInput().getOrderIds());

        assertEquals(TestSupport.json("{\"dueDate\":\"2026-12-20\",\"valueLiquid\":25000,\"showPixOnPDF\":true,"
                + "\"showDocument\":true,\"showImagesBase64\":true}"), TestSupport.json(sdk.writeValueAsString(boleto)));
        assertEquals(TestSupport.json("{\"paymentMethod\":\"CREDIT_CARD\",\"installment\":3}"),
                TestSupport.json(sdk.writeValueAsString(card.installment(3))));
        // Quem quiser deixar a API decidir pode limpar o campo.
        assertEquals(TestSupport.json("{\"showDocument\":true,\"showImagesBase64\":false}"),
                TestSupport.json(sdk.writeValueAsString(new BoletoPixRequestPayment().showPixOnPDF(null)
                        .showImagesBase64(false))));
    }

    @Test
    @DisplayName("Modelos: nomes da API sem renomear (snake_case e maiúsculas)")
    void keepsApiNames() throws Exception {
        FeeSimulationResult fees = new FeeSimulationResult()
                .CREDIT_CARD(List.of(new FeeSimulationCondition().installment(2).installment_amount(new BigDecimal("50.5"))))
                .PIX(new FeeSimulationCondition().total_amount(new BigDecimal("100")));
        String json = new ObjectMapper().writeValueAsString(fees);

        assertEquals(TestSupport.json("{\"CREDIT_CARD\":[{\"installment_amount\":50.5,\"installment\":2}],"
                + "\"PIX\":{\"total_amount\":100}}"), TestSupport.json(json));
        assertEquals(fees, sdk.readValue(json, FeeSimulationResult.class));
        assertEquals("2,5%", sdk.readValue("{\"fee_tr\":\"2,5%\"}", SaleDetail.class).getFee_tr());
    }

    @Test
    @DisplayName("Modelos: Order (allOf) herda de OrderInput e encadeia setters")
    void orderExtendsOrderInput() throws Exception {
        Order order = new Order().orderIds(List.of("A")).description("Pedido").id("p1");
        assertInstanceOf(OrderInput.class, order);
        assertEquals(TestSupport.json("{\"orderIds\":[\"A\"],\"description\":\"Pedido\",\"id\":\"p1\"}"),
                TestSupport.json(sdk.writeValueAsString(order)));

        BolepixResult result = sdk.readValue(
                "{\"paymentLink\":{\"orders\":[{\"id\":\"p1\",\"orderIds\":[\"A\"],\"description\":\"Pedido\"}]}}",
                BolepixResult.class);
        assertEquals(order, result.getPaymentLink().getOrders().get(0));
        assertNotEquals(new OrderInput().orderIds(List.of("A")), new Order().orderIds(List.of("A")));
        assertFalse(order.toString().isEmpty());
    }
}

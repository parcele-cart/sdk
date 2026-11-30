package br.com.parcelecart.sdk;

import static br.com.parcelecart.sdk.FakeApi.LOGIN;
import static br.com.parcelecart.sdk.FakeApi.fixture;
import static br.com.parcelecart.sdk.FakeApi.json;
import static br.com.parcelecart.sdk.TestSupport.CARD_NUMBER;
import static br.com.parcelecart.sdk.TestSupport.CVV;
import static br.com.parcelecart.sdk.TestSupport.SECRET;
import static br.com.parcelecart.sdk.TestSupport.TOKEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.parcelecart.sdk.exception.BadRequestException;
import br.com.parcelecart.sdk.exception.ConnectionException;
import br.com.parcelecart.sdk.exception.NotFoundException;
import br.com.parcelecart.sdk.exception.ParceleCartException;
import br.com.parcelecart.sdk.model.AuthLoginRequest;
import br.com.parcelecart.sdk.model.AuthLoginResponse;
import br.com.parcelecart.sdk.model.CreditCardChargeRequest;
import br.com.parcelecart.sdk.model.CreditCardChargeResult;
import br.com.parcelecart.sdk.model.OrderUpsertRequest;
import br.com.parcelecart.sdk.model.TypeAllocated;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Erros e dados sensíveis")
class ErrorsTest {

    private final FakeApi api = new FakeApi();

    @AfterEach
    void stop() {
        api.close();
    }

    @Test
    @DisplayName("U08 400 vira BadRequestException com as mensagens da API")
    void badRequest() {
        api.withLogin().on("POST /v1/payment-link", fixture(400, "error-400"));

        BadRequestException error = assertThrows(BadRequestException.class,
                () -> TestSupport.client(api).paymentLinks().create(TestSupport.paymentLinkRequest()));

        assertInstanceOf(ParceleCartException.class, error);
        assertEquals(400, error.getStatus());
        assertEquals(List.of("valueLiquid deve ser maior que zero", "expirationDate deve estar no formato AAAA-MM-DD"),
                error.getMessages());
        assertEquals("/v1/payment-link", error.getPath());
        assertEquals("ParceleCart respondeu 400: valueLiquid deve ser maior que zero; "
                + "expirationDate deve estar no formato AAAA-MM-DD", error.getMessage());
        assertEquals(TestSupport.json(FakeApi.fixtureText("error-400")), TestSupport.json(error.getBody()));
    }

    @Test
    @DisplayName("U08 aceita message em texto solto e corpo que não é JSON")
    void looseMessagesAndNonJsonBody() {
        api.withLogin().on("POST /v1/order", json(500, "{\"message\":\"Erro interno\"}"),
                FakeApi.text(500, "<html>Bad Gateway</html>"), FakeApi.empty(502));
        ParceleCart parcelecart = TestSupport.client(api);
        OrderUpsertRequest request = new OrderUpsertRequest().idTypeAllocated("x").typeAllocated(TypeAllocated.PAYMENTS);

        ParceleCartException first = assertThrows(ParceleCartException.class, () -> parcelecart.orders().upsert(request));
        ParceleCartException second = assertThrows(ParceleCartException.class, () -> parcelecart.orders().upsert(request));
        ParceleCartException third = assertThrows(ParceleCartException.class, () -> parcelecart.orders().upsert(request));

        assertEquals(ParceleCartException.class, first.getClass());
        assertEquals(List.of("Erro interno"), first.getMessages());
        assertEquals(500, second.getStatus());
        assertEquals(List.of("<html>Bad Gateway</html>"), second.getMessages());
        assertEquals("<html>Bad Gateway</html>", second.getBody());
        assertNull(second.getPath());
        assertEquals("ParceleCart respondeu 502", third.getMessage());
        assertTrue(third.getMessages().isEmpty());
        assertNull(third.getBody());
    }

    @Test
    @DisplayName("U08 campo error só é usado quando message não vem (como no Node)")
    void errorFieldFallback() {
        api.withLogin().on("POST /v1/order",
                json(400, "{\"message\":[],\"error\":\"Bad Request\",\"statusCode\":400}"),
                json(400, "{\"error\":\"Bad Request\",\"statusCode\":400}"),
                json(400, "{\"message\":\"\",\"error\":\"Bad Request\"}"));
        ParceleCart parcelecart = TestSupport.client(api);
        OrderUpsertRequest request = new OrderUpsertRequest().idTypeAllocated("x").typeAllocated(TypeAllocated.PAYMENTS);

        BadRequestException emptyList = assertThrows(BadRequestException.class, () -> parcelecart.orders().upsert(request));
        BadRequestException noMessage = assertThrows(BadRequestException.class, () -> parcelecart.orders().upsert(request));
        BadRequestException emptyText = assertThrows(BadRequestException.class, () -> parcelecart.orders().upsert(request));

        assertTrue(emptyList.getMessages().isEmpty());
        assertEquals("ParceleCart respondeu 400", emptyList.getMessage());
        assertEquals(List.of("Bad Request"), noMessage.getMessages());
        assertEquals(List.of("Bad Request"), emptyText.getMessages());
    }

    @Test
    @DisplayName("U08 resposta 2xx que não é JSON vira ParceleCartException")
    void successWithInvalidJson() {
        api.withLogin().on("GET /v1/sale/venda-1", FakeApi.text(200, "ok"));

        ParceleCartException error = assertThrows(ParceleCartException.class,
                () -> TestSupport.client(api).sales().get("venda-1"));

        assertEquals("ParceleCart respondeu 200 com um corpo que não é JSON", error.getMessage());
        assertEquals(200, error.getStatus());
    }

    @Test
    @DisplayName("U08 resultado de negócio em 2xx é devolvido, não lançado")
    void businessResultIsReturned() {
        api.withLogin().on("POST /v1/payment/credit-card/pay",
                json(201, "{\"idPaymentLink\":\"l1\",\"status\":\"CANCELADO\",\"message\":\"Cartão recusado\"}"));

        CreditCardChargeResult result = TestSupport.client(api).charges().payWithCreditCard(TestSupport.cardRequest());

        assertEquals(CreditCardChargeResult.Status.CANCELADO, result.getStatus());
        assertEquals("Cartão recusado", result.getMessage());
    }

    @Test
    @DisplayName("U09 404 vira NotFoundException")
    void notFound() {
        api.withLogin().on("GET /v1/payment-link/inexistente", fixture(404, "error-404"));

        NotFoundException error = assertThrows(NotFoundException.class,
                () -> TestSupport.client(api).paymentLinks().get("inexistente"));

        assertEquals(404, error.getStatus());
        assertEquals(List.of("Link de pagamento não encontrado"), error.getMessages());
        assertEquals("/v1/payment-link/inexistente", error.getPath());
    }

    @Test
    @DisplayName("U16 número do cartão, CVV e clientSecret não aparecem no erro da cobrança")
    void cardDataNeverInError() {
        api.withLogin().on("POST /v1/payment/credit-card/pay", fixture(400, "error-400"));
        CreditCardChargeRequest request = TestSupport.cardRequest();

        BadRequestException error = assertThrows(BadRequestException.class,
                () -> TestSupport.client(api).charges().payWithCreditCard(request));

        // O cartão foi mesmo enviado à API; só não pode voltar no erro.
        assertTrue(api.requests("POST /v1/payment/credit-card/pay").get(0).body.contains(CARD_NUMBER));
        assertNoSensitiveData(error);
    }

    @Test
    @DisplayName("U16 número de cartão ecoado pela API aparece mascarado no erro")
    void echoedCardNumberIsMasked() {
        api.withLogin().on("POST /v1/payment/credit-card/pay", json(400,
                "{\"message\":[\"Cartão 4111 1111 1111 1111 recusado\",\"Cartão " + CARD_NUMBER + " inválido\"],"
                        + "\"statusCode\":400,\"path\":\"/credit-card/pay\"}"));

        BadRequestException error = assertThrows(BadRequestException.class,
                () -> TestSupport.client(api).charges().payWithCreditCard(TestSupport.cardRequest()));

        assertEquals(List.of("Cartão ****1111 recusado", "Cartão ****1111 inválido"), error.getMessages());
        assertEquals("ParceleCart respondeu 400: Cartão ****1111 recusado; Cartão ****1111 inválido", error.getMessage());
        assertFalse(error.getBody().contains("4111 1111 1111 1111"));
        assertNoSensitiveData(error);
    }

    @Test
    @DisplayName("U16 falha de rede e tempo esgotado na cobrança não expõem o cartão")
    void connectionErrorsHideCard() {
        api.withLogin().on("POST /v1/payment/credit-card/pay",
                FakeApi.delayed(Duration.ofSeconds(3), json(201, "{}")));
        ParceleCart parcelecart = TestSupport.builder(api, new ArrayList<>()).timeout(Duration.ofMillis(200)).build();

        ConnectionException error = assertThrows(ConnectionException.class,
                () -> parcelecart.charges().payWithCreditCard(TestSupport.cardRequest()));

        assertNoSensitiveData(error);
        assertEquals(1, api.count("POST /v1/payment/credit-card/pay"));
    }

    @Test
    @DisplayName("U16 clientSecret não aparece no erro de login recusado")
    void secretNeverInLoginError() {
        api.on(LOGIN, fixture(401, "error-401"));

        ParceleCartException error = assertThrows(ParceleCartException.class,
                () -> TestSupport.client(api).sales().get("venda-1"));

        assertNoSensitiveData(error);
    }

    @Test
    @DisplayName("U16 segredo, token e cartão não aparecem no toString do cliente e dos modelos")
    void toStringHidesSecrets() {
        api.withLogin().on("POST /v1/payment-link/cancel/a", fixture(200, "payment-link-cancel"));
        ParceleCart parcelecart = TestSupport.client(api);
        parcelecart.paymentLinks().cancel("a");

        String client = parcelecart.toString();
        assertFalse(client.contains(SECRET));
        assertFalse(client.contains(TOKEN));

        String card = TestSupport.cardRequest().toString();
        assertFalse(card.contains(CARD_NUMBER));
        assertFalse(card.contains(CVV));
        assertTrue(card.contains("number=***"));
        assertFalse(new AuthLoginRequest().clientId("a").clientSecret(SECRET).toString().contains(SECRET));
        assertFalse(new AuthLoginResponse().token(TOKEN).toString().contains(TOKEN));
    }

    private static void assertNoSensitiveData(ParceleCartException error) {
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));
        List<String> dumps = List.of(String.valueOf(error.getMessage()), error.toString(),
                String.valueOf(error.getMessages()), String.valueOf(error.getBody()), trace.toString());
        for (String dump : dumps) {
            assertFalse(dump.contains(CARD_NUMBER), "número do cartão vazou: " + dump);
            assertFalse(dump.contains(SECRET), "clientSecret vazou: " + dump);
            assertFalse(dump.contains(TOKEN), "token vazou: " + dump);
        }
        // CVV: fora do stack trace, onde números de linha poderiam coincidir.
        for (String dump : dumps.subList(0, 4)) {
            assertFalse(dump.contains(CVV), "CVV vazou: " + dump);
        }
    }
}

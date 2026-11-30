package br.com.parcelecart.sdk;

import static br.com.parcelecart.sdk.FakeApi.fixture;
import static br.com.parcelecart.sdk.FakeApi.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.parcelecart.sdk.exception.ConnectionException;
import br.com.parcelecart.sdk.exception.ParceleCartException;
import br.com.parcelecart.sdk.model.PixQrCodeRequest;
import br.com.parcelecart.sdk.model.PixQrCodeRequestPaymentLink;
import br.com.parcelecart.sdk.model.ReceivableMonthlyItem;
import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Retentativas e falhas de rede")
class RetryTest {

    private static final String MONTHLY = "GET /v1/receivable/2026/12";

    private final FakeApi api = new FakeApi();
    private final List<Duration> sleeps = new CopyOnWriteArrayList<>();

    @AfterEach
    void stop() {
        api.close();
    }

    @Test
    @DisplayName("U10 repete GET em 503 e espera cerca de 0,5 s e depois 1 s")
    void retriesGetOn503() {
        api.withLogin().on(MONTHLY, json(503, "{\"message\":\"indisponível\"}"), json(503, "{}"),
                fixture(200, "receivable-monthly"));

        List<ReceivableMonthlyItem> days = TestSupport.builder(api, sleeps).build().receivables().getMonthly(2026, 12);

        assertEquals(2, days.size());
        assertEquals("2026-12-01", days.get(0).getDay());
        assertEquals("R$ 1.250,00", days.get(0).getValue());
        assertEquals(3, api.count(MONTHLY));
        assertEquals(2, sleeps.size());
        assertBetween(sleeps.get(0), 400, 600);
        assertBetween(sleeps.get(1), 800, 1200);
    }

    @ParameterizedTest(name = "U10 repete GET em {0}")
    @ValueSource(ints = {429, 502, 503, 504})
    void retriesGetOnTransientStatus(int status) {
        api.withLogin().on(MONTHLY, json(status, "{}"), fixture(200, "receivable-monthly"));

        TestSupport.builder(api, sleeps).build().receivables().getMonthly(2026, 12);

        assertEquals(2, api.count(MONTHLY));
    }

    @Test
    @DisplayName("U10 desiste depois de maxRetries e lança o erro da última resposta")
    void givesUpAfterMaxRetries() {
        api.withLogin().on(MONTHLY, json(503, "{\"message\":[\"indisponível\"]}"));

        ParceleCartException error = assertThrows(ParceleCartException.class,
                () -> TestSupport.builder(api, sleeps).build().receivables().getMonthly(2026, 12));

        assertEquals(503, error.getStatus());
        assertEquals("ParceleCart respondeu 503: indisponível", error.getMessage());
        assertEquals(3, api.count(MONTHLY));
    }

    @Test
    @DisplayName("U10 maxRetries(0) não repete e 500 nunca é repetido")
    void noRetryWhenDisabledOrNotTransient() {
        api.withLogin().on(MONTHLY, json(503, "{}"))
                .on("GET /v1/receivable/2026/11", json(500, "{}"));

        ParceleCart noRetries = TestSupport.builder(api, sleeps).maxRetries(0).build();
        assertThrows(ParceleCartException.class, () -> noRetries.receivables().getMonthly(2026, 12));
        ParceleCart defaults = TestSupport.builder(api, sleeps).build();
        assertThrows(ParceleCartException.class, () -> defaults.receivables().getMonthly(2026, 11));

        assertEquals(1, api.count(MONTHLY));
        assertEquals(1, api.count("GET /v1/receivable/2026/11"));
        assertTrue(sleeps.isEmpty());
    }

    @Test
    @DisplayName("U11 não repete POST em 503")
    void doesNotRetryPost() {
        api.withLogin().on("POST /v1/payment/pix-qrcode/generate", json(503, "{}"))
                .on("POST /v1/payment/credit-card/pay", json(503, "{}"));
        ParceleCart parcelecart = TestSupport.builder(api, sleeps).build();
        PixQrCodeRequest pix = new PixQrCodeRequest().paymentLink(
                new PixQrCodeRequestPaymentLink().expirationDate("2026-12-31").valueLiquid(100));

        ParceleCartException pixError = assertThrows(ParceleCartException.class,
                () -> parcelecart.charges().generatePixQrCode(pix));
        ParceleCartException cardError = assertThrows(ParceleCartException.class,
                () -> parcelecart.charges().payWithCreditCard(TestSupport.cardRequest()));

        assertEquals(503, pixError.getStatus());
        assertEquals(503, cardError.getStatus());
        assertEquals(1, api.count("POST /v1/payment/pix-qrcode/generate"));
        assertEquals(1, api.count("POST /v1/payment/credit-card/pay"));
        assertTrue(sleeps.isEmpty());
    }

    @Test
    @DisplayName("U12 repete GET em falha de rede e desiste depois de maxRetries")
    void retriesGetOnNetworkFailure() {
        api.withLogin().on("GET /v1/sale/venda-1", FakeApi.drop());

        ConnectionException error = assertThrows(ConnectionException.class,
                () -> TestSupport.builder(api, sleeps).build().sales().get("venda-1"));

        assertEquals(0, error.getStatus());
        assertTrue(error.getMessage().startsWith("Não foi possível conectar à ParceleCart: "), error.getMessage());
        assertTrue(error.getMessages().isEmpty());
        assertNull(error.getPath());
        assertNull(error.getBody());
        assertInstanceOf(IOException.class, error.getCause());
        // O SDK tentou 3 vezes (2 esperas). O HttpClient do JDK ainda refaz na hora, uma vez, um GET
        // cuja conexão caiu sem resposta; por isso o servidor pode contar mais de 3. POST nunca.
        assertEquals(2, sleeps.size());
        assertTrue(api.count("GET /v1/sale/venda-1") >= 3);
    }

    @Test
    @DisplayName("U12 não repete POST em falha de rede")
    void doesNotRetryPostOnNetworkFailure() {
        api.withLogin().on("POST /v1/order", FakeApi.drop());

        ConnectionException error = assertThrows(ConnectionException.class,
                () -> TestSupport.builder(api, sleeps).build().orders().upsert(
                        new br.com.parcelecart.sdk.model.OrderUpsertRequest().idTypeAllocated("link-1")
                                .typeAllocated(br.com.parcelecart.sdk.model.TypeAllocated.PAYMENTS)));

        assertEquals(0, error.getStatus());
        assertTrue(sleeps.isEmpty());
        assertEquals(1, api.count("POST /v1/order"));
    }

    @Test
    @DisplayName("U12 tempo esgotado vira ConnectionException com status 0")
    void timeoutBecomesConnectionException() {
        api.withLogin().on("GET /v1/sale/venda-1",
                FakeApi.delayed(Duration.ofSeconds(3), json(200, "{\"id\":\"venda-1\"}")));

        ConnectionException error = assertThrows(ConnectionException.class,
                () -> TestSupport.builder(api, sleeps).timeout(Duration.ofMillis(200)).maxRetries(0).build()
                        .sales().get("venda-1"));

        assertEquals(0, error.getStatus());
        assertEquals("Sem resposta da ParceleCart em 0.2 s", error.getMessage());
        assertInstanceOf(HttpTimeoutException.class, error.getCause());
    }

    @Test
    @DisplayName("U12 corpo que trava no meio respeita o timeout (login sem retentativa)")
    void stalledBodyRespectsTimeoutOnLogin() {
        api.on(FakeApi.LOGIN, FakeApi.stallMidBody(200, "{\"tok", Duration.ofSeconds(20)));
        ParceleCart parcelecart = TestSupport.builder(api, sleeps).timeout(Duration.ofMillis(500)).maxRetries(0).build();

        ConnectionException error = assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> assertThrows(ConnectionException.class, () -> parcelecart.auth().login()));

        assertEquals(0, error.getStatus());
        assertEquals("Sem resposta da ParceleCart em 0.5 s", error.getMessage());
        assertInstanceOf(HttpTimeoutException.class, error.getCause());
        assertEquals(1, api.count(FakeApi.LOGIN));
    }

    @Test
    @DisplayName("U12 GET com corpo travado é repetido e cada tentativa respeita o timeout")
    void stalledBodyIsRetriedOnGet() {
        api.withLogin().on("GET /v1/sale/venda-1", FakeApi.stallMidBody(200, "{\"id\":", Duration.ofSeconds(20)));
        ParceleCart parcelecart = TestSupport.builder(api, sleeps).timeout(Duration.ofMillis(400)).build();

        ConnectionException error = assertTimeoutPreemptively(Duration.ofSeconds(8),
                () -> assertThrows(ConnectionException.class, () -> parcelecart.sales().get("venda-1")));

        assertEquals("Sem resposta da ParceleCart em 0.4 s", error.getMessage());
        assertEquals(2, sleeps.size());
        assertEquals(3, api.count("GET /v1/sale/venda-1"));
    }

    private static void assertBetween(Duration actual, long minMillis, long maxMillis) {
        long millis = actual.toMillis();
        assertTrue(millis >= minMillis && millis <= maxMillis,
                "espera de " + millis + " ms fora de [" + minMillis + ", " + maxMillis + "]");
    }
}

package br.com.parcelecart.sdk;

import static br.com.parcelecart.sdk.FakeApi.LOGIN;
import static br.com.parcelecart.sdk.FakeApi.fixture;
import static br.com.parcelecart.sdk.FakeApi.json;
import static br.com.parcelecart.sdk.TestSupport.CLIENT_ID;
import static br.com.parcelecart.sdk.TestSupport.RENEWED_TOKEN;
import static br.com.parcelecart.sdk.TestSupport.SECRET;
import static br.com.parcelecart.sdk.TestSupport.TOKEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.parcelecart.sdk.exception.AuthenticationException;
import br.com.parcelecart.sdk.exception.ConnectionException;
import br.com.parcelecart.sdk.model.AuthLoginRequest;
import br.com.parcelecart.sdk.model.AuthLoginResponse;
import br.com.parcelecart.sdk.model.PaymentLink;
import br.com.parcelecart.sdk.model.PaymentLinkStatus;
import br.com.parcelecart.sdk.model.RefreshTokenRequest;
import br.com.parcelecart.sdk.model.RefreshTokenResponse;
import br.com.parcelecart.sdk.model.SaleDetail;
import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Autenticação")
class AuthenticationTest {

    private final FakeApi api = new FakeApi();

    @AfterEach
    void stop() {
        api.close();
    }

    @Test
    @DisplayName("U01 faz login na primeira chamada e manda o Bearer no recurso")
    void logsInOnFirstCall() {
        api.withLogin().on("POST /v1/payment-link", fixture(200, "payment-link-create"));

        PaymentLink link = TestSupport.client(api).paymentLinks().create(TestSupport.paymentLinkRequest());

        List<FakeApi.Recorded> calls = api.requests();
        assertEquals(2, calls.size());
        FakeApi.Recorded login = calls.get(0);
        assertEquals(LOGIN, login.route());
        assertNull(login.header("Authorization"));
        JsonNode credentials = TestSupport.json(login.body);
        assertEquals(CLIENT_ID, credentials.get("clientId").asText());
        assertEquals(SECRET, credentials.get("clientSecret").asText());

        FakeApi.Recorded create = calls.get(1);
        assertEquals("POST /v1/payment-link", create.route());
        assertEquals("Bearer " + TOKEN, create.header("Authorization"));
        assertEquals("application/json", create.header("Accept"));
        assertEquals("application/json", create.header("Content-Type"));
        assertEquals("parcelecart-sdk-java/" + ParceleCart.VERSION, create.header("User-Agent"));

        assertEquals("8f1c2a4e-0000-4000-8000-000000000001", link.getId());
        assertEquals(new BigDecimal("150.75"), link.getValueLiquid());
        assertEquals(PaymentLinkStatus.PENDENTE, link.getStatus());
        assertNull(link.getUrlRedirect());
        assertEquals("https://checkout-sandbox.parcelecart.com.br/link/8f1c2a4e", link.getQrCode().getPaymentUrl());
    }

    @Test
    @DisplayName("U01 auth.login e auth.refreshToken não levam Authorization")
    void authRoutesHaveNoBearer() {
        api.withLogin().on("POST /v1/auth/refresh-token",
                json(200, "{\"newToken\":\"" + RENEWED_TOKEN + "\",\"message\":\"ok\",\"isValidRequest\":true}"));
        ParceleCart parcelecart = TestSupport.client(api);

        AuthLoginResponse login = parcelecart.auth().login(new AuthLoginRequest().clientId("x").clientSecret("y"));
        RefreshTokenResponse refreshed = parcelecart.auth().refreshToken(new RefreshTokenRequest().token(TOKEN));

        assertEquals(TOKEN, login.getToken());
        assertEquals(RENEWED_TOKEN, refreshed.getNewToken());
        assertEquals(Boolean.TRUE, refreshed.getIsValidRequest());
        assertTrue(api.requests().stream().allMatch(r -> r.header("Authorization") == null));
        assertEquals("x", TestSupport.json(api.requests(LOGIN).get(0).body).get("clientId").asText());
        // login(request) não troca o token guardado pelo cliente.
        assertNull(parcelecart.api().tokens().currentExpiration());
    }

    @Test
    @DisplayName("U01 auth.login() sem argumentos faz login novo e passa a usar o token")
    void forcedLoginIsUsed() {
        api.on(LOGIN, fixture(200, "auth-login"), fixture(200, "auth-login-renewed"))
                .on("GET /v1/sale/venda-1", json(200, "{\"id\":\"venda-1\"}"));
        ParceleCart parcelecart = TestSupport.client(api);

        parcelecart.sales().get("venda-1");
        AuthLoginResponse renewed = parcelecart.auth().login();
        parcelecart.sales().get("venda-1");

        assertEquals(RENEWED_TOKEN, renewed.getToken());
        List<FakeApi.Recorded> sales = api.requests("GET /v1/sale/venda-1");
        assertEquals("Bearer " + TOKEN, sales.get(0).header("Authorization"));
        assertEquals("Bearer " + RENEWED_TOKEN, sales.get(1).header("Authorization"));
    }

    @Test
    @DisplayName("U02 reaproveita o token na segunda chamada")
    void reusesToken() {
        api.withLogin().on("POST /v1/payment-link/cancel/a", fixture(200, "payment-link-cancel"))
                .on("POST /v1/payment-link/cancel/b", fixture(200, "payment-link-cancel"));
        ParceleCart parcelecart = TestSupport.client(api);

        parcelecart.paymentLinks().cancel("a");
        parcelecart.paymentLinks().cancel("b");

        assertEquals(1, api.count(LOGIN));
        assertEquals("Bearer " + TOKEN, api.requests("POST /v1/payment-link/cancel/a").get(0).header("Authorization"));
        assertEquals("Bearer " + TOKEN, api.requests("POST /v1/payment-link/cancel/b").get(0).header("Authorization"));
    }

    @Test
    @DisplayName("U03 chamadas simultâneas compartilham um único login")
    void concurrentCallsShareOneLogin() throws Exception {
        api.on(LOGIN, FakeApi.delayed(Duration.ofMillis(300), fixture(200, "auth-login")))
                .on("GET /v1/sale/venda-1", json(200, "{\"id\":\"venda-1\"}"));
        ParceleCart parcelecart = TestSupport.client(api);

        int threads = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<SaleDetail>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                Callable<SaleDetail> call = () -> {
                    start.await();
                    return parcelecart.sales().get("venda-1");
                };
                results.add(pool.submit(call));
            }
            start.countDown();
            for (Future<SaleDetail> result : results) {
                assertEquals("venda-1", result.get(10, TimeUnit.SECONDS).getId());
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(1, api.count(LOGIN));
        assertEquals(threads, api.count("GET /v1/sale/venda-1"));
        assertTrue(api.requests("GET /v1/sale/venda-1").stream()
                .allMatch(r -> ("Bearer " + TOKEN).equals(r.header("Authorization"))));
    }

    @Test
    @DisplayName("U03 login que falha é compartilhado: um login só e o mesmo erro para todos")
    void failedLoginIsShared() throws Exception {
        api.on(LOGIN, FakeApi.delayed(Duration.ofMillis(800), fixture(401, "error-401")))
                .on("GET /v1/sale/venda-1", json(200, "{\"id\":\"venda-1\"}"));
        ParceleCart parcelecart = TestSupport.client(api);

        long start = System.nanoTime();
        List<Throwable> errors = callConcurrently(5, () -> parcelecart.sales().get("venda-1"));
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

        assertEquals(1, api.count(LOGIN));
        assertEquals(0, api.count("GET /v1/sale/venda-1"));
        assertEquals(5, errors.size());
        for (Throwable error : errors) {
            assertTrue(error instanceof AuthenticationException, String.valueOf(error));
            assertSame(errors.get(0), error);
        }
        assertTrue(elapsed.compareTo(Duration.ofMillis(2500)) < 0, "demorou " + elapsed.toMillis() + " ms");
    }

    @Test
    @DisplayName("U03 login travado é compartilhado: todos desistem em um timeout, não em N")
    void hangingLoginIsShared() throws Exception {
        api.on(LOGIN, FakeApi.stallMidBody(200, "{\"tok", Duration.ofSeconds(20)));
        ParceleCart parcelecart = TestSupport.builder(api, new ArrayList<>()).timeout(Duration.ofMillis(500)).build();

        long start = System.nanoTime();
        List<Throwable> errors = callConcurrently(5, () -> parcelecart.sales().get("venda-1"));
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

        assertEquals(1, api.count(LOGIN));
        assertEquals(5, errors.size());
        assertTrue(errors.stream().allMatch(e -> e instanceof ConnectionException), String.valueOf(errors));
        assertTrue(elapsed.compareTo(Duration.ofMillis(2000)) < 0, "demorou " + elapsed.toMillis() + " ms");
    }

    @Test
    @DisplayName("U03 depois de um login que falhou, a próxima chamada tenta de novo")
    void loginIsRetriedOnNextCallAfterFailure() {
        api.on(LOGIN, fixture(401, "error-401"), fixture(200, "auth-login"))
                .on("GET /v1/sale/venda-1", json(200, "{\"id\":\"venda-1\"}"));
        ParceleCart parcelecart = TestSupport.client(api);

        assertThrows(AuthenticationException.class, () -> parcelecart.sales().get("venda-1"));
        assertEquals("venda-1", parcelecart.sales().get("venda-1").getId());
        assertEquals(2, api.count(LOGIN));
    }

    /** Dispara {@code threads} chamadas juntas e devolve o erro de cada uma (todas devem falhar). */
    private static List<Throwable> callConcurrently(int threads, Runnable call) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Throwable>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        call.run();
                        return null;
                    } catch (RuntimeException e) {
                        return e;
                    }
                }));
            }
            start.countDown();
            List<Throwable> errors = new ArrayList<>();
            for (Future<Throwable> result : results) {
                Throwable error = result.get(15, TimeUnit.SECONDS);
                if (error != null) {
                    errors.add(error);
                }
            }
            return errors;
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("U04 com 401 no recurso, faz login de novo e repete uma única vez")
    void reloginOnceOn401() {
        api.on(LOGIN, fixture(200, "auth-login"), fixture(200, "auth-login-renewed"))
                .on("POST /v1/payment-link", fixture(401, "error-401"), fixture(200, "payment-link-create"));

        PaymentLink link = TestSupport.client(api).paymentLinks().create(TestSupport.paymentLinkRequest());

        assertEquals("8f1c2a4e-0000-4000-8000-000000000001", link.getId());
        assertEquals(2, api.count(LOGIN));
        List<FakeApi.Recorded> creates = api.requests("POST /v1/payment-link");
        assertEquals(2, creates.size());
        assertEquals("Bearer " + TOKEN, creates.get(0).header("Authorization"));
        assertEquals("Bearer " + RENEWED_TOKEN, creates.get(1).header("Authorization"));
        assertEquals(creates.get(0).body, creates.get(1).body);
    }

    @Test
    @DisplayName("U05 com 401 de novo depois do novo login, lança AuthenticationException sem laço")
    void secondUnauthorizedStops() {
        api.on(LOGIN, fixture(200, "auth-login"), fixture(200, "auth-login-renewed"))
                .on("GET /v1/sale/venda-1", fixture(401, "error-401"));

        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> TestSupport.client(api).sales().get("venda-1"));

        assertEquals(401, error.getStatus());
        assertEquals(2, api.count(LOGIN));
        assertEquals(2, api.count("GET /v1/sale/venda-1"));
    }

    @Test
    @DisplayName("U06 com 401 no próprio login, lança AuthenticationException sem laço")
    void loginUnauthorizedStops() {
        api.on(LOGIN, fixture(401, "error-401")).on("GET /v1/sale/venda-1", json(200, "{}"));

        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> TestSupport.client(api).sales().get("venda-1"));

        assertEquals(401, error.getStatus());
        assertEquals(List.of("Credenciais inválidas"), error.getMessages());
        assertEquals("/v1/auth/login", error.getPath());
        assertEquals("ParceleCart respondeu 401: Credenciais inválidas", error.getMessage());
        assertEquals(1, api.requests().size());
    }

    @Test
    @DisplayName("U06 login respondido sem token vira AuthenticationException")
    void loginWithoutToken() {
        api.on(LOGIN, json(200, "{}"));

        AuthenticationException error = assertThrows(AuthenticationException.class,
                () -> TestSupport.client(api).sales().get("venda-1"));

        assertEquals("ParceleCart não devolveu o token no login", error.getMessage());
        assertEquals(1, api.requests().size());
    }

    @Test
    @DisplayName("U07 renova antes de vencer quando faltam menos de 60 s")
    void renewsTokenCloseToExpiry() {
        String nearExpiry = FakeApi.jwt("quase-vencendo", Instant.now().getEpochSecond() + 30);
        api.on(LOGIN, json(200, "{\"token\":\"" + nearExpiry + "\"}"), fixture(200, "auth-login"))
                .on("POST /v1/payment-link/cancel/a", fixture(200, "payment-link-cancel"))
                .on("POST /v1/payment-link/cancel/b", fixture(200, "payment-link-cancel"));
        ParceleCart parcelecart = TestSupport.client(api);

        parcelecart.paymentLinks().cancel("a");
        parcelecart.paymentLinks().cancel("b");

        assertEquals(2, api.count(LOGIN));
        assertEquals("Bearer " + nearExpiry, api.requests("POST /v1/payment-link/cancel/a").get(0).header("Authorization"));
        assertEquals("Bearer " + TOKEN, api.requests("POST /v1/payment-link/cancel/b").get(0).header("Authorization"));
    }

    @Test
    @DisplayName("U07 usa o exp do JWT e renova só quando faltam menos de 60 s")
    void usesJwtExpiration() {
        MutableClock clock = new MutableClock(Instant.parse("2026-11-29T12:00:00Z"));
        String token = FakeApi.jwt("dois-minutos", clock.instant().getEpochSecond() + 120);
        api.on(LOGIN, json(200, "{\"token\":\"" + token + "\"}"))
                .on("GET /v1/sale/venda-1", json(200, "{\"id\":\"venda-1\"}"));
        ParceleCart parcelecart = TestSupport.builder(api, new ArrayList<>()).clock(clock).build();

        parcelecart.sales().get("venda-1");
        assertEquals(clock.instant().plusSeconds(120), parcelecart.api().tokens().currentExpiration());
        clock.advance(Duration.ofSeconds(59));
        parcelecart.sales().get("venda-1");
        assertEquals(1, api.count(LOGIN));
        clock.advance(Duration.ofSeconds(2));
        parcelecart.sales().get("venda-1");
        assertEquals(2, api.count(LOGIN));
    }

    @Test
    @DisplayName("U07 token sem exp legível vale 240 minutos")
    void tokenWithoutExpLastsFourHours() {
        MutableClock clock = new MutableClock(Instant.parse("2026-11-29T12:00:00Z"));
        api.on(LOGIN, json(200, "{\"token\":\"token-opaco\"}"))
                .on("GET /v1/sale/venda-1", json(200, "{\"id\":\"venda-1\"}"));
        ParceleCart parcelecart = TestSupport.builder(api, new ArrayList<>()).clock(clock).build();

        parcelecart.sales().get("venda-1");

        assertEquals(clock.instant().plus(Duration.ofMinutes(240)), parcelecart.api().tokens().currentExpiration());
        assertEquals("Bearer token-opaco", api.requests("GET /v1/sale/venda-1").get(0).header("Authorization"));
    }

    /** Relógio que os testes podem avançar. */
    static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}

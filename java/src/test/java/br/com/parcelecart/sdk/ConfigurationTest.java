package br.com.parcelecart.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Configuração")
class ConfigurationTest {

    private final FakeApi api = new FakeApi();

    @AfterEach
    void stop() {
        api.close();
    }

    private static ParceleCart.Builder valid() {
        return ParceleCart.builder().clientId("a").clientSecret("b").environment(Environment.SANDBOX);
    }

    @Test
    @DisplayName("U17 usa a URL do ambiente e o baseUrl substitui o ambiente")
    void environmentUrls() {
        assertEquals("https://api-sandbox.parcelecart.com.br", valid().build().getBaseUrl());
        assertEquals("https://api.parcelecart.com.br",
                valid().environment(Environment.PRODUCTION).build().getBaseUrl());
        assertEquals("http://localhost:8080/api",
                valid().baseUrl("http://localhost:8080/api/").build().getBaseUrl());
        assertEquals("http://localhost:8080",
                ParceleCart.builder().clientId("a").clientSecret("b").baseUrl("http://localhost:8080").build().getBaseUrl());
    }

    @Test
    @DisplayName("U17 recusa opções faltando ou inválidas")
    void rejectsInvalidOptions() {
        assertEquals("Informe o clientId.", assertThrows(IllegalStateException.class,
                () -> ParceleCart.builder().clientSecret("b").environment(Environment.SANDBOX).build()).getMessage());
        assertEquals("Informe o clientId.", assertThrows(IllegalStateException.class,
                () -> valid().clientId(" ").build()).getMessage());
        assertEquals("Informe o clientSecret.", assertThrows(IllegalStateException.class,
                () -> valid().clientSecret(" ").build()).getMessage());
        assertEquals("Informe o environment: Environment.SANDBOX ou Environment.PRODUCTION.",
                assertThrows(IllegalStateException.class,
                        () -> ParceleCart.builder().clientId("a").clientSecret("b").build()).getMessage());
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> valid().baseUrl("api.teste").build()).getMessage().contains("baseUrl"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> valid().baseUrl("ftp://api.teste").build()).getMessage().contains("baseUrl"));
        IllegalArgumentException withPassword = assertThrows(IllegalArgumentException.class,
                () -> valid().baseUrl("https://usuario:senha-secreta@api.teste").build());
        assertFalse(withPassword.getMessage().contains("senha-secreta"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> valid().timeout(Duration.ZERO)).getMessage().contains("timeout"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> valid().timeout(Duration.ofSeconds(-1))).getMessage().contains("timeout"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> valid().timeout(null)).getMessage().contains("timeout"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> valid().maxRetries(-1)).getMessage().contains("maxRetries"));
    }

    @Test
    @DisplayName("U17 id vazio e data fora da faixa são recusados antes de chamar a API")
    void rejectsBadArgumentsWithoutCallingApi() {
        ParceleCart parcelecart = TestSupport.client(api);

        assertEquals("Informe o id da venda.",
                assertThrows(IllegalArgumentException.class, () -> parcelecart.sales().get("  ")).getMessage());
        assertEquals("Informe o id do link de pagamento.",
                assertThrows(IllegalArgumentException.class, () -> parcelecart.paymentLinks().get(null)).getMessage());
        assertThrows(IllegalArgumentException.class, () -> parcelecart.paymentLinks().cancel(".."));
        assertThrows(IllegalArgumentException.class, () -> parcelecart.receivables().getDaily(2026, 13, 1));
        assertThrows(IllegalArgumentException.class, () -> parcelecart.receivables().getMonthly(2026, 0));
        assertThrows(NullPointerException.class, () -> parcelecart.paymentLinks().create(null));
        assertThrows(NullPointerException.class, () -> parcelecart.sales().list(null));

        assertTrue(api.requests().isEmpty());
    }

    @Test
    @DisplayName("U17 build não chama a API e os padrões são 30 s e 2 retentativas")
    void defaults() {
        TestSupport.client(api);

        assertTrue(api.requests().isEmpty());
        assertEquals(Duration.ofSeconds(30), ParceleCart.DEFAULT_TIMEOUT);
        assertEquals(2, ParceleCart.DEFAULT_MAX_RETRIES);
    }

    @Test
    @DisplayName("U17 VERSION é a mesma do pom.xml")
    void versionMatchesPom() {
        assertEquals(System.getProperty("parcelecart.expected.version"), ParceleCart.VERSION);
        assertEquals("parcelecart-sdk-java/" + ParceleCart.VERSION, SdkVersion.USER_AGENT);
    }
}

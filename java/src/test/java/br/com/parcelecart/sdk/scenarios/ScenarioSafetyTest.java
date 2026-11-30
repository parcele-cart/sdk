package br.com.parcelecart.sdk.scenarios;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Segurança dos cenários E")
class ScenarioSafetyTest {

    @ParameterizedTest(name = "Cenários: {0} é produção")
    @ValueSource(strings = {
        "https://api.parcelecart.com.br",
        "https://API.parcelecart.com.br",
        "https://api.parcelecart.com.br:443",
        "https://api.parcelecart.com.br./",
        "https://api.parcelecart.com.br/v1",
        "http://api.parcelecart.com.br",
        "https://usuario@api.parcelecart.com.br",
        "  https://Api.ParceleCart.com.br/  ",
    })
    void productionUrls(String baseUrl) {
        assertTrue(ScenarioSafety.isProduction("", baseUrl));
    }

    @ParameterizedTest(name = "Cenários: {0} não é produção")
    @ValueSource(strings = {
        "https://api.parcelecart.com.br.evil.test",
        "https://api-sandbox.parcelecart.com.br",
        "https://evil.test/api.parcelecart.com.br",
        "https://release-v2.parcelecart.com.br",
        "http://localhost:3000",
    })
    void nonProductionUrls(String baseUrl) {
        assertFalse(ScenarioSafety.isProduction("", baseUrl));
    }

    @Test
    @DisplayName("Cenários: PARCELECART_ENVIRONMENT=production é produção; URL ilegível conta como produção")
    void environmentAndUnreadableUrls() {
        assertTrue(ScenarioSafety.isProduction("production", ""));
        assertTrue(ScenarioSafety.isProduction("PRODUCTION", "https://api-sandbox.parcelecart.com.br"));
        assertFalse(ScenarioSafety.isProduction("sandbox", ""));
        assertFalse(ScenarioSafety.isProduction(null, null));
        assertTrue(ScenarioSafety.isProduction("", "https://api parcelecart"));
        assertTrue(ScenarioSafety.isProduction("", "api.parcelecart.com.br"));
    }
}

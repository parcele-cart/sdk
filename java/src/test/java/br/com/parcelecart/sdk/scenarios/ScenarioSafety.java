package br.com.parcelecart.sdk.scenarios;

import java.net.URI;
import java.util.Locale;

/** Regras de segurança dos cenários contra a API (scenarios/README.md). */
final class ScenarioSafety {

    static final String PRODUCTION_HOST = "api.parcelecart.com.br";

    private ScenarioSafety() {
    }

    /**
     * Diz se os cenários apontam para produção: {@code PARCELECART_ENVIRONMENT=production} ou um
     * {@code PARCELECART_BASE_URL} cujo host é {@code api.parcelecart.com.br} (sem diferenciar
     * maiúsculas, com ou sem porta e com ou sem o ponto final do DNS). URL que não dá para ler
     * conta como produção: na dúvida, recusa.
     */
    static boolean isProduction(String environment, String baseUrl) {
        if (environment != null && "production".equalsIgnoreCase(environment.trim())) {
            return true;
        }
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return false;
        }
        String host;
        try {
            host = URI.create(baseUrl.trim()).getHost();
        } catch (IllegalArgumentException e) {
            return true;
        }
        if (host == null) {
            return true;
        }
        host = host.toLowerCase(Locale.ROOT);
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        return PRODUCTION_HOST.equals(host);
    }
}

package br.com.parcelecart.sdk;

/**
 * Ambiente da API ParceleCart. Define a URL base usada pelo cliente, a não ser que
 * {@link ParceleCart.Builder#baseUrl(String)} seja informado.
 */
public enum Environment {

    /** Homologação: {@code https://api-sandbox.parcelecart.com.br}. */
    SANDBOX("https://api-sandbox.parcelecart.com.br"),

    /** Produção: {@code https://api.parcelecart.com.br}. */
    PRODUCTION("https://api.parcelecart.com.br");

    private final String baseUrl;

    Environment(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * URL base do ambiente, sem barra no final.
     *
     * @return a URL base
     */
    public String getBaseUrl() {
        return baseUrl;
    }
}

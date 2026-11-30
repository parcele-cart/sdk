// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code AuthLoginRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code AuthLoginRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class AuthLoginRequest {

    @JsonProperty("clientId")
    private String clientId;

    @JsonProperty("clientSecret")
    private String clientSecret;

    /**
     * Cria um {@code AuthLoginRequest} vazio; preencha com os setters.
     */
    public AuthLoginRequest() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code clientId}: ID de identificação do estabelecimento, gerado no Portal de Vendas.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code clientId}, ou {@code null} se ausente
     */
    public String getClientId() {
        return clientId;
    }

    /**
     * Define o campo {@code clientId}: ID de identificação do estabelecimento, gerado no Portal de Vendas.
     *
     * <p>Obrigatório na requisição.
     *
     * @param clientId o novo valor de {@code clientId}
     */
    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    /**
     * Define o campo {@code clientId} e devolve este objeto, para encadear chamadas.
     *
     * @param clientId o novo valor de {@code clientId}
     * @return este objeto
     */
    public AuthLoginRequest clientId(String clientId) {
        this.clientId = clientId;
        return this;
    }

    /**
     * Devolve o campo {@code clientSecret}: chave secreta de identificação do estabelecimento, gerada no Portal de Vendas.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code clientSecret}, ou {@code null} se ausente
     */
    public String getClientSecret() {
        return clientSecret;
    }

    /**
     * Define o campo {@code clientSecret}: chave secreta de identificação do estabelecimento, gerada no Portal de Vendas.
     *
     * <p>Obrigatório na requisição.
     *
     * @param clientSecret o novo valor de {@code clientSecret}
     */
    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    /**
     * Define o campo {@code clientSecret} e devolve este objeto, para encadear chamadas.
     *
     * @param clientSecret o novo valor de {@code clientSecret}
     * @return este objeto
     */
    public AuthLoginRequest clientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
        return this;
    }

    /**
     * Compara campo a campo com outro objeto da mesma classe.
     *
     * @param o o outro objeto
     * @return {@code true} se todos os campos forem iguais
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        AuthLoginRequest other = (AuthLoginRequest) o;
        return Objects.equals(clientId, other.clientId)
                && Objects.equals(clientSecret, other.clientSecret);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(clientId, clientSecret);
    }

    /**
     * Representação em texto para depuração. Dados sensíveis aparecem como {@code ***}.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "AuthLoginRequest{"
                + "clientId=" + clientId
                + ", clientSecret=" + (clientSecret == null ? "null" : "***")
                + "}";
    }
}

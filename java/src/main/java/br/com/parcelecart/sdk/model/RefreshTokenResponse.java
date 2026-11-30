// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code RefreshTokenResponse} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code RefreshTokenResponse} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class RefreshTokenResponse {

    @JsonProperty("newToken")
    private String newToken;

    @JsonProperty("message")
    private String message;

    @JsonProperty("isValidRequest")
    private Boolean isValidRequest;

    /**
     * Cria um {@code RefreshTokenResponse} vazio; preencha com os setters.
     */
    public RefreshTokenResponse() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code newToken}: token de acesso (novo, ou o mesmo se ainda estiver válido).
     *
     * @return o valor de {@code newToken}, ou {@code null} se ausente
     */
    public String getNewToken() {
        return newToken;
    }

    /**
     * Define o campo {@code newToken}: token de acesso (novo, ou o mesmo se ainda estiver válido).
     *
     * @param newToken o novo valor de {@code newToken}
     */
    public void setNewToken(String newToken) {
        this.newToken = newToken;
    }

    /**
     * Define o campo {@code newToken} e devolve este objeto, para encadear chamadas.
     *
     * @param newToken o novo valor de {@code newToken}
     * @return este objeto
     */
    public RefreshTokenResponse newToken(String newToken) {
        this.newToken = newToken;
        return this;
    }

    /**
     * Devolve o campo {@code message}: mensagem amigável de retorno.
     *
     * @return o valor de {@code message}, ou {@code null} se ausente
     */
    public String getMessage() {
        return message;
    }

    /**
     * Define o campo {@code message}: mensagem amigável de retorno.
     *
     * @param message o novo valor de {@code message}
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Define o campo {@code message} e devolve este objeto, para encadear chamadas.
     *
     * @param message o novo valor de {@code message}
     * @return este objeto
     */
    public RefreshTokenResponse message(String message) {
        this.message = message;
        return this;
    }

    /**
     * Devolve o campo {@code isValidRequest}: indica se a requisição foi válida.
     *
     * @return o valor de {@code isValidRequest}, ou {@code null} se ausente
     */
    public Boolean getIsValidRequest() {
        return isValidRequest;
    }

    /**
     * Define o campo {@code isValidRequest}: indica se a requisição foi válida.
     *
     * @param isValidRequest o novo valor de {@code isValidRequest}
     */
    public void setIsValidRequest(Boolean isValidRequest) {
        this.isValidRequest = isValidRequest;
    }

    /**
     * Define o campo {@code isValidRequest} e devolve este objeto, para encadear chamadas.
     *
     * @param isValidRequest o novo valor de {@code isValidRequest}
     * @return este objeto
     */
    public RefreshTokenResponse isValidRequest(Boolean isValidRequest) {
        this.isValidRequest = isValidRequest;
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
        RefreshTokenResponse other = (RefreshTokenResponse) o;
        return Objects.equals(newToken, other.newToken)
                && Objects.equals(message, other.message)
                && Objects.equals(isValidRequest, other.isValidRequest);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(newToken, message, isValidRequest);
    }

    /**
     * Representação em texto para depuração. Dados sensíveis aparecem como {@code ***}.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "RefreshTokenResponse{"
                + "newToken=" + (newToken == null ? "null" : "***")
                + ", message=" + message
                + ", isValidRequest=" + isValidRequest
                + "}";
    }
}

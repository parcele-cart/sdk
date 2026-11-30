// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Envelope de erro padrão da API ParceleCart.
 *
 * <p>Gerado a partir de {@code ApiError} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ApiError {

    @JsonProperty("message")
    private List<String> message;

    @JsonProperty("statusCode")
    private Integer statusCode;

    @JsonProperty("path")
    private String path;

    /**
     * Cria um {@code ApiError} vazio; preencha com os setters.
     */
    public ApiError() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code message}: lista de mensagens que descrevem o erro.
     *
     * @return o valor de {@code message}, ou {@code null} se ausente
     */
    public List<String> getMessage() {
        return message;
    }

    /**
     * Define o campo {@code message}: lista de mensagens que descrevem o erro.
     *
     * @param message o novo valor de {@code message}
     */
    public void setMessage(List<String> message) {
        this.message = message;
    }

    /**
     * Define o campo {@code message} e devolve este objeto, para encadear chamadas.
     *
     * @param message o novo valor de {@code message}
     * @return este objeto
     */
    public ApiError message(List<String> message) {
        this.message = message;
        return this;
    }

    /**
     * Devolve o campo {@code statusCode}: código HTTP do erro.
     *
     * @return o valor de {@code statusCode}, ou {@code null} se ausente
     */
    public Integer getStatusCode() {
        return statusCode;
    }

    /**
     * Define o campo {@code statusCode}: código HTTP do erro.
     *
     * @param statusCode o novo valor de {@code statusCode}
     */
    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * Define o campo {@code statusCode} e devolve este objeto, para encadear chamadas.
     *
     * @param statusCode o novo valor de {@code statusCode}
     * @return este objeto
     */
    public ApiError statusCode(Integer statusCode) {
        this.statusCode = statusCode;
        return this;
    }

    /**
     * Devolve o campo {@code path}: rota interna que gerou o erro.
     *
     * @return o valor de {@code path}, ou {@code null} se ausente
     */
    public String getPath() {
        return path;
    }

    /**
     * Define o campo {@code path}: rota interna que gerou o erro.
     *
     * @param path o novo valor de {@code path}
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Define o campo {@code path} e devolve este objeto, para encadear chamadas.
     *
     * @param path o novo valor de {@code path}
     * @return este objeto
     */
    public ApiError path(String path) {
        this.path = path;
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
        ApiError other = (ApiError) o;
        return Objects.equals(message, other.message)
                && Objects.equals(statusCode, other.statusCode)
                && Objects.equals(path, other.path);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(message, statusCode, path);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ApiError{"
                + "message=" + message
                + ", statusCode=" + statusCode
                + ", path=" + path
                + "}";
    }
}

// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code MessageResponse} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code MessageResponse} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class MessageResponse {

    @JsonProperty("message")
    private String message;

    /**
     * Cria um {@code MessageResponse} vazio; preencha com os setters.
     */
    public MessageResponse() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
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
    public MessageResponse message(String message) {
        this.message = message;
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
        MessageResponse other = (MessageResponse) o;
        return Objects.equals(message, other.message);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(message);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "MessageResponse{"
                + "message=" + message
                + "}";
    }
}

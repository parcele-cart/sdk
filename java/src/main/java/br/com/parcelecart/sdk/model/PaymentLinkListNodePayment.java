// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Item da lista {@code payments} de {@link PaymentLinkListNode}.
 *
 * <p>Gerado a partir de {@code PaymentLinkListNode.payments[]} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkListNodePayment {

    @JsonProperty("type")
    private String type;

    @JsonProperty("status")
    private String status;

    @JsonProperty("createdAt")
    private String createdAt;

    /**
     * Cria um {@code PaymentLinkListNodePayment} vazio; preencha com os setters.
     */
    public PaymentLinkListNodePayment() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code type}: {@code CARD} ou {@code PIX}.
     *
     * @return o valor de {@code type}, ou {@code null} se ausente
     */
    public String getType() {
        return type;
    }

    /**
     * Define o campo {@code type}: {@code CARD} ou {@code PIX}.
     *
     * @param type o novo valor de {@code type}
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Define o campo {@code type} e devolve este objeto, para encadear chamadas.
     *
     * @param type o novo valor de {@code type}
     * @return este objeto
     */
    public PaymentLinkListNodePayment type(String type) {
        this.type = type;
        return this;
    }

    /**
     * Devolve o campo {@code status}.
     *
     * @return o valor de {@code status}, ou {@code null} se ausente
     */
    public String getStatus() {
        return status;
    }

    /**
     * Define o campo {@code status}.
     *
     * @param status o novo valor de {@code status}
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Define o campo {@code status} e devolve este objeto, para encadear chamadas.
     *
     * @param status o novo valor de {@code status}
     * @return este objeto
     */
    public PaymentLinkListNodePayment status(String status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code createdAt}.
     *
     * @return o valor de {@code createdAt}, ou {@code null} se ausente
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Define o campo {@code createdAt}.
     *
     * @param createdAt o novo valor de {@code createdAt}
     */
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Define o campo {@code createdAt} e devolve este objeto, para encadear chamadas.
     *
     * @param createdAt o novo valor de {@code createdAt}
     * @return este objeto
     */
    public PaymentLinkListNodePayment createdAt(String createdAt) {
        this.createdAt = createdAt;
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
        PaymentLinkListNodePayment other = (PaymentLinkListNodePayment) o;
        return Objects.equals(type, other.type)
                && Objects.equals(status, other.status)
                && Objects.equals(createdAt, other.createdAt);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(type, status, createdAt);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkListNodePayment{"
                + "type=" + type
                + ", status=" + status
                + ", createdAt=" + createdAt
                + "}";
    }
}

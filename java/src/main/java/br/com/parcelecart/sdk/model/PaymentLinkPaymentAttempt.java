// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code PaymentLinkPaymentAttempt} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code PaymentLinkPaymentAttempt} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkPaymentAttempt {

    @JsonProperty("id_sale")
    private String id_sale;

    @JsonProperty("type")
    private PaymentInstrument type;

    @JsonProperty("status")
    private String status;

    @JsonProperty("createdAt")
    private String createdAt;

    /**
     * Cria um {@code PaymentLinkPaymentAttempt} vazio; preencha com os setters.
     */
    public PaymentLinkPaymentAttempt() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code id_sale}: identificador da venda gerada, quando o status é {@code PAGO}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code id_sale}, ou {@code null} se ausente
     */
    public String getId_sale() {
        return id_sale;
    }

    /**
     * Define o campo {@code id_sale}: identificador da venda gerada, quando o status é {@code PAGO}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param id_sale o novo valor de {@code id_sale}
     */
    public void setId_sale(String id_sale) {
        this.id_sale = id_sale;
    }

    /**
     * Define o campo {@code id_sale} e devolve este objeto, para encadear chamadas.
     *
     * @param id_sale o novo valor de {@code id_sale}
     * @return este objeto
     */
    public PaymentLinkPaymentAttempt id_sale(String id_sale) {
        this.id_sale = id_sale;
        return this;
    }

    /**
     * Devolve o campo {@code type}.
     *
     * @return o valor de {@code type}, ou {@code null} se ausente
     */
    public PaymentInstrument getType() {
        return type;
    }

    /**
     * Define o campo {@code type}.
     *
     * @param type o novo valor de {@code type}
     */
    public void setType(PaymentInstrument type) {
        this.type = type;
    }

    /**
     * Define o campo {@code type} e devolve este objeto, para encadear chamadas.
     *
     * @param type o novo valor de {@code type}
     * @return este objeto
     */
    public PaymentLinkPaymentAttempt type(PaymentInstrument type) {
        this.type = type;
        return this;
    }

    /**
     * Devolve o campo {@code status}: status da tentativa de pagamento.
     *
     * @return o valor de {@code status}, ou {@code null} se ausente
     */
    public String getStatus() {
        return status;
    }

    /**
     * Define o campo {@code status}: status da tentativa de pagamento.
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
    public PaymentLinkPaymentAttempt status(String status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code createdAt}: data e hora da tentativa.
     *
     * @return o valor de {@code createdAt}, ou {@code null} se ausente
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Define o campo {@code createdAt}: data e hora da tentativa.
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
    public PaymentLinkPaymentAttempt createdAt(String createdAt) {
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
        PaymentLinkPaymentAttempt other = (PaymentLinkPaymentAttempt) o;
        return Objects.equals(id_sale, other.id_sale)
                && Objects.equals(type, other.type)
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
        return Objects.hash(id_sale, type, status, createdAt);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkPaymentAttempt{"
                + "id_sale=" + id_sale
                + ", type=" + type
                + ", status=" + status
                + ", createdAt=" + createdAt
                + "}";
    }
}

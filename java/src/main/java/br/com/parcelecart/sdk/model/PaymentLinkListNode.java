// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code PaymentLinkListNode} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code PaymentLinkListNode} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkListNode {

    @JsonProperty("id")
    private String id;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    @JsonProperty("valueLiquid")
    private BigDecimal valueLiquid;

    @JsonProperty("expirationDate")
    private String expirationDate;

    @JsonProperty("paymentDate")
    private String paymentDate;

    @JsonProperty("paymentUrl")
    private String paymentUrl;

    @JsonProperty("availableLinkMethods")
    private String availableLinkMethods;

    @JsonProperty("status")
    private PaymentLinkStatus status;

    @JsonProperty("pixRedirectUrl")
    private String pixRedirectUrl;

    @JsonProperty("payments")
    private List<PaymentLinkListNodePayment> payments;

    @JsonProperty("dateTimePtBr")
    private String dateTimePtBr;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    /**
     * Cria um {@code PaymentLinkListNode} vazio; preencha com os setters.
     */
    public PaymentLinkListNode() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code id}.
     *
     * @return o valor de {@code id}, ou {@code null} se ausente
     */
    public String getId() {
        return id;
    }

    /**
     * Define o campo {@code id}.
     *
     * @param id o novo valor de {@code id}
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Define o campo {@code id} e devolve este objeto, para encadear chamadas.
     *
     * @param id o novo valor de {@code id}
     * @return este objeto
     */
    public PaymentLinkListNode id(String id) {
        this.id = id;
        return this;
    }

    /**
     * Devolve o campo {@code orders}.
     *
     * @return o valor de {@code orders}, ou {@code null} se ausente
     */
    public List<OrderInput> getOrders() {
        return orders;
    }

    /**
     * Define o campo {@code orders}.
     *
     * @param orders o novo valor de {@code orders}
     */
    public void setOrders(List<OrderInput> orders) {
        this.orders = orders;
    }

    /**
     * Define o campo {@code orders} e devolve este objeto, para encadear chamadas.
     *
     * @param orders o novo valor de {@code orders}
     * @return este objeto
     */
    public PaymentLinkListNode orders(List<OrderInput> orders) {
        this.orders = orders;
        return this;
    }

    /**
     * Devolve o campo {@code valueLiquid}: valor líquido, em reais.
     *
     * @return o valor de {@code valueLiquid}, ou {@code null} se ausente
     */
    public BigDecimal getValueLiquid() {
        return valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid}: valor líquido, em reais.
     *
     * @param valueLiquid o novo valor de {@code valueLiquid}
     */
    public void setValueLiquid(BigDecimal valueLiquid) {
        this.valueLiquid = valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid} e devolve este objeto, para encadear chamadas.
     *
     * @param valueLiquid o novo valor de {@code valueLiquid}
     * @return este objeto
     */
    public PaymentLinkListNode valueLiquid(BigDecimal valueLiquid) {
        this.valueLiquid = valueLiquid;
        return this;
    }

    /**
     * Devolve o campo {@code expirationDate}.
     *
     * @return o valor de {@code expirationDate}, ou {@code null} se ausente
     */
    public String getExpirationDate() {
        return expirationDate;
    }

    /**
     * Define o campo {@code expirationDate}.
     *
     * @param expirationDate o novo valor de {@code expirationDate}
     */
    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    /**
     * Define o campo {@code expirationDate} e devolve este objeto, para encadear chamadas.
     *
     * @param expirationDate o novo valor de {@code expirationDate}
     * @return este objeto
     */
    public PaymentLinkListNode expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Devolve o campo {@code paymentDate}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code paymentDate}, ou {@code null} se ausente
     */
    public String getPaymentDate() {
        return paymentDate;
    }

    /**
     * Define o campo {@code paymentDate}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param paymentDate o novo valor de {@code paymentDate}
     */
    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    /**
     * Define o campo {@code paymentDate} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentDate o novo valor de {@code paymentDate}
     * @return este objeto
     */
    public PaymentLinkListNode paymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
        return this;
    }

    /**
     * Devolve o campo {@code paymentUrl}.
     *
     * @return o valor de {@code paymentUrl}, ou {@code null} se ausente
     */
    public String getPaymentUrl() {
        return paymentUrl;
    }

    /**
     * Define o campo {@code paymentUrl}.
     *
     * @param paymentUrl o novo valor de {@code paymentUrl}
     */
    public void setPaymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
    }

    /**
     * Define o campo {@code paymentUrl} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentUrl o novo valor de {@code paymentUrl}
     * @return este objeto
     */
    public PaymentLinkListNode paymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
        return this;
    }

    /**
     * Devolve o campo {@code availableLinkMethods}.
     *
     * @return o valor de {@code availableLinkMethods}, ou {@code null} se ausente
     */
    public String getAvailableLinkMethods() {
        return availableLinkMethods;
    }

    /**
     * Define o campo {@code availableLinkMethods}.
     *
     * @param availableLinkMethods o novo valor de {@code availableLinkMethods}
     */
    public void setAvailableLinkMethods(String availableLinkMethods) {
        this.availableLinkMethods = availableLinkMethods;
    }

    /**
     * Define o campo {@code availableLinkMethods} e devolve este objeto, para encadear chamadas.
     *
     * @param availableLinkMethods o novo valor de {@code availableLinkMethods}
     * @return este objeto
     */
    public PaymentLinkListNode availableLinkMethods(String availableLinkMethods) {
        this.availableLinkMethods = availableLinkMethods;
        return this;
    }

    /**
     * Devolve o campo {@code status}.
     *
     * @return o valor de {@code status}, ou {@code null} se ausente
     */
    public PaymentLinkStatus getStatus() {
        return status;
    }

    /**
     * Define o campo {@code status}.
     *
     * @param status o novo valor de {@code status}
     */
    public void setStatus(PaymentLinkStatus status) {
        this.status = status;
    }

    /**
     * Define o campo {@code status} e devolve este objeto, para encadear chamadas.
     *
     * @param status o novo valor de {@code status}
     * @return este objeto
     */
    public PaymentLinkListNode status(PaymentLinkStatus status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code pixRedirectUrl}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code pixRedirectUrl}, ou {@code null} se ausente
     */
    public String getPixRedirectUrl() {
        return pixRedirectUrl;
    }

    /**
     * Define o campo {@code pixRedirectUrl}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param pixRedirectUrl o novo valor de {@code pixRedirectUrl}
     */
    public void setPixRedirectUrl(String pixRedirectUrl) {
        this.pixRedirectUrl = pixRedirectUrl;
    }

    /**
     * Define o campo {@code pixRedirectUrl} e devolve este objeto, para encadear chamadas.
     *
     * @param pixRedirectUrl o novo valor de {@code pixRedirectUrl}
     * @return este objeto
     */
    public PaymentLinkListNode pixRedirectUrl(String pixRedirectUrl) {
        this.pixRedirectUrl = pixRedirectUrl;
        return this;
    }

    /**
     * Devolve o campo {@code payments}.
     *
     * @return o valor de {@code payments}, ou {@code null} se ausente
     */
    public List<PaymentLinkListNodePayment> getPayments() {
        return payments;
    }

    /**
     * Define o campo {@code payments}.
     *
     * @param payments o novo valor de {@code payments}
     */
    public void setPayments(List<PaymentLinkListNodePayment> payments) {
        this.payments = payments;
    }

    /**
     * Define o campo {@code payments} e devolve este objeto, para encadear chamadas.
     *
     * @param payments o novo valor de {@code payments}
     * @return este objeto
     */
    public PaymentLinkListNode payments(List<PaymentLinkListNodePayment> payments) {
        this.payments = payments;
        return this;
    }

    /**
     * Devolve o campo {@code dateTimePtBr}: data e hora no fuso de São Paulo ({@code AAAA-MM-DD HH:mm:ss}).
     *
     * @return o valor de {@code dateTimePtBr}, ou {@code null} se ausente
     */
    public String getDateTimePtBr() {
        return dateTimePtBr;
    }

    /**
     * Define o campo {@code dateTimePtBr}: data e hora no fuso de São Paulo ({@code AAAA-MM-DD HH:mm:ss}).
     *
     * @param dateTimePtBr o novo valor de {@code dateTimePtBr}
     */
    public void setDateTimePtBr(String dateTimePtBr) {
        this.dateTimePtBr = dateTimePtBr;
    }

    /**
     * Define o campo {@code dateTimePtBr} e devolve este objeto, para encadear chamadas.
     *
     * @param dateTimePtBr o novo valor de {@code dateTimePtBr}
     * @return este objeto
     */
    public PaymentLinkListNode dateTimePtBr(String dateTimePtBr) {
        this.dateTimePtBr = dateTimePtBr;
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
    public PaymentLinkListNode createdAt(String createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    /**
     * Devolve o campo {@code updatedAt}.
     *
     * @return o valor de {@code updatedAt}, ou {@code null} se ausente
     */
    public String getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Define o campo {@code updatedAt}.
     *
     * @param updatedAt o novo valor de {@code updatedAt}
     */
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Define o campo {@code updatedAt} e devolve este objeto, para encadear chamadas.
     *
     * @param updatedAt o novo valor de {@code updatedAt}
     * @return este objeto
     */
    public PaymentLinkListNode updatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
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
        PaymentLinkListNode other = (PaymentLinkListNode) o;
        return Objects.equals(id, other.id)
                && Objects.equals(orders, other.orders)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(expirationDate, other.expirationDate)
                && Objects.equals(paymentDate, other.paymentDate)
                && Objects.equals(paymentUrl, other.paymentUrl)
                && Objects.equals(availableLinkMethods, other.availableLinkMethods)
                && Objects.equals(status, other.status)
                && Objects.equals(pixRedirectUrl, other.pixRedirectUrl)
                && Objects.equals(payments, other.payments)
                && Objects.equals(dateTimePtBr, other.dateTimePtBr)
                && Objects.equals(createdAt, other.createdAt)
                && Objects.equals(updatedAt, other.updatedAt);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, orders, valueLiquid, expirationDate, paymentDate, paymentUrl, availableLinkMethods, status, pixRedirectUrl, payments, dateTimePtBr, createdAt, updatedAt);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkListNode{"
                + "id=" + id
                + ", orders=" + orders
                + ", valueLiquid=" + valueLiquid
                + ", expirationDate=" + expirationDate
                + ", paymentDate=" + paymentDate
                + ", paymentUrl=" + paymentUrl
                + ", availableLinkMethods=" + availableLinkMethods
                + ", status=" + status
                + ", pixRedirectUrl=" + pixRedirectUrl
                + ", payments=" + payments
                + ", dateTimePtBr=" + dateTimePtBr
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt
                + "}";
    }
}

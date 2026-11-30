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
 * Detalhes de um link de pagamento.
 *
 * <p>Gerado a partir de {@code PaymentLinkDetail} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkDetail {

    @JsonProperty("id")
    private String id;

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

    @JsonProperty("orders")
    private List<OrderInput> orders;

    @JsonProperty("payments")
    private List<PaymentLinkPaymentAttempt> payments;

    /**
     * Cria um {@code PaymentLinkDetail} vazio; preencha com os setters.
     */
    public PaymentLinkDetail() {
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
    public PaymentLinkDetail id(String id) {
        this.id = id;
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
    public PaymentLinkDetail valueLiquid(BigDecimal valueLiquid) {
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
    public PaymentLinkDetail expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Devolve o campo {@code paymentDate}: data do pagamento, quando pago.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code paymentDate}, ou {@code null} se ausente
     */
    public String getPaymentDate() {
        return paymentDate;
    }

    /**
     * Define o campo {@code paymentDate}: data do pagamento, quando pago.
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
    public PaymentLinkDetail paymentDate(String paymentDate) {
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
    public PaymentLinkDetail paymentUrl(String paymentUrl) {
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
    public PaymentLinkDetail availableLinkMethods(String availableLinkMethods) {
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
    public PaymentLinkDetail status(PaymentLinkStatus status) {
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
    public PaymentLinkDetail pixRedirectUrl(String pixRedirectUrl) {
        this.pixRedirectUrl = pixRedirectUrl;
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
    public PaymentLinkDetail orders(List<OrderInput> orders) {
        this.orders = orders;
        return this;
    }

    /**
     * Devolve o campo {@code payments}.
     *
     * @return o valor de {@code payments}, ou {@code null} se ausente
     */
    public List<PaymentLinkPaymentAttempt> getPayments() {
        return payments;
    }

    /**
     * Define o campo {@code payments}.
     *
     * @param payments o novo valor de {@code payments}
     */
    public void setPayments(List<PaymentLinkPaymentAttempt> payments) {
        this.payments = payments;
    }

    /**
     * Define o campo {@code payments} e devolve este objeto, para encadear chamadas.
     *
     * @param payments o novo valor de {@code payments}
     * @return este objeto
     */
    public PaymentLinkDetail payments(List<PaymentLinkPaymentAttempt> payments) {
        this.payments = payments;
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
        PaymentLinkDetail other = (PaymentLinkDetail) o;
        return Objects.equals(id, other.id)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(expirationDate, other.expirationDate)
                && Objects.equals(paymentDate, other.paymentDate)
                && Objects.equals(paymentUrl, other.paymentUrl)
                && Objects.equals(availableLinkMethods, other.availableLinkMethods)
                && Objects.equals(status, other.status)
                && Objects.equals(pixRedirectUrl, other.pixRedirectUrl)
                && Objects.equals(orders, other.orders)
                && Objects.equals(payments, other.payments);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, valueLiquid, expirationDate, paymentDate, paymentUrl, availableLinkMethods, status, pixRedirectUrl, orders, payments);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkDetail{"
                + "id=" + id
                + ", valueLiquid=" + valueLiquid
                + ", expirationDate=" + expirationDate
                + ", paymentDate=" + paymentDate
                + ", paymentUrl=" + paymentUrl
                + ", availableLinkMethods=" + availableLinkMethods
                + ", status=" + status
                + ", pixRedirectUrl=" + pixRedirectUrl
                + ", orders=" + orders
                + ", payments=" + payments
                + "}";
    }
}

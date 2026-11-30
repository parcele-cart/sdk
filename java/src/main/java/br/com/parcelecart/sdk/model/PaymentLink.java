// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Link de pagamento criado.
 *
 * <p>Gerado a partir de {@code PaymentLink} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLink {

    @JsonProperty("id")
    private String id;

    @JsonProperty("valueLiquid")
    private BigDecimal valueLiquid;

    @JsonProperty("expirationDate")
    private String expirationDate;

    @JsonProperty("paymentUrl")
    private String paymentUrl;

    @JsonProperty("availableLinkMethods")
    private String availableLinkMethods;

    @JsonProperty("status")
    private PaymentLinkStatus status;

    @JsonProperty("urlRedirect")
    private String urlRedirect;

    @JsonProperty("qrCode")
    private QrCode qrCode;

    /**
     * Cria um {@code PaymentLink} vazio; preencha com os setters.
     */
    public PaymentLink() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code id}: identificador do link de pagamento.
     *
     * @return o valor de {@code id}, ou {@code null} se ausente
     */
    public String getId() {
        return id;
    }

    /**
     * Define o campo {@code id}: identificador do link de pagamento.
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
    public PaymentLink id(String id) {
        this.id = id;
        return this;
    }

    /**
     * Devolve o campo {@code valueLiquid}: valor líquido da cobrança, em reais.
     *
     * @return o valor de {@code valueLiquid}, ou {@code null} se ausente
     */
    public BigDecimal getValueLiquid() {
        return valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid}: valor líquido da cobrança, em reais.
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
    public PaymentLink valueLiquid(BigDecimal valueLiquid) {
        this.valueLiquid = valueLiquid;
        return this;
    }

    /**
     * Devolve o campo {@code expirationDate}: data de expiração do link ({@code AAAA-MM-DD}).
     *
     * @return o valor de {@code expirationDate}, ou {@code null} se ausente
     */
    public String getExpirationDate() {
        return expirationDate;
    }

    /**
     * Define o campo {@code expirationDate}: data de expiração do link ({@code AAAA-MM-DD}).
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
    public PaymentLink expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Devolve o campo {@code paymentUrl}: URL pública do checkout.
     *
     * @return o valor de {@code paymentUrl}, ou {@code null} se ausente
     */
    public String getPaymentUrl() {
        return paymentUrl;
    }

    /**
     * Define o campo {@code paymentUrl}: URL pública do checkout.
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
    public PaymentLink paymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
        return this;
    }

    /**
     * Devolve o campo {@code availableLinkMethods}: métodos liberados, separados por vírgula (ex.: {@code CARD,PIX_QR_CODE,BOLETO}).
     *
     * @return o valor de {@code availableLinkMethods}, ou {@code null} se ausente
     */
    public String getAvailableLinkMethods() {
        return availableLinkMethods;
    }

    /**
     * Define o campo {@code availableLinkMethods}: métodos liberados, separados por vírgula (ex.: {@code CARD,PIX_QR_CODE,BOLETO}).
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
    public PaymentLink availableLinkMethods(String availableLinkMethods) {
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
    public PaymentLink status(PaymentLinkStatus status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code urlRedirect}: URL de redirecionamento pós-pagamento.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code urlRedirect}, ou {@code null} se ausente
     */
    public String getUrlRedirect() {
        return urlRedirect;
    }

    /**
     * Define o campo {@code urlRedirect}: URL de redirecionamento pós-pagamento.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param urlRedirect o novo valor de {@code urlRedirect}
     */
    public void setUrlRedirect(String urlRedirect) {
        this.urlRedirect = urlRedirect;
    }

    /**
     * Define o campo {@code urlRedirect} e devolve este objeto, para encadear chamadas.
     *
     * @param urlRedirect o novo valor de {@code urlRedirect}
     * @return este objeto
     */
    public PaymentLink urlRedirect(String urlRedirect) {
        this.urlRedirect = urlRedirect;
        return this;
    }

    /**
     * Devolve o campo {@code qrCode}.
     *
     * @return o valor de {@code qrCode}, ou {@code null} se ausente
     */
    public QrCode getQrCode() {
        return qrCode;
    }

    /**
     * Define o campo {@code qrCode}.
     *
     * @param qrCode o novo valor de {@code qrCode}
     */
    public void setQrCode(QrCode qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * Define o campo {@code qrCode} e devolve este objeto, para encadear chamadas.
     *
     * @param qrCode o novo valor de {@code qrCode}
     * @return este objeto
     */
    public PaymentLink qrCode(QrCode qrCode) {
        this.qrCode = qrCode;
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
        PaymentLink other = (PaymentLink) o;
        return Objects.equals(id, other.id)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(expirationDate, other.expirationDate)
                && Objects.equals(paymentUrl, other.paymentUrl)
                && Objects.equals(availableLinkMethods, other.availableLinkMethods)
                && Objects.equals(status, other.status)
                && Objects.equals(urlRedirect, other.urlRedirect)
                && Objects.equals(qrCode, other.qrCode);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, valueLiquid, expirationDate, paymentUrl, availableLinkMethods, status, urlRedirect, qrCode);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLink{"
                + "id=" + id
                + ", valueLiquid=" + valueLiquid
                + ", expirationDate=" + expirationDate
                + ", paymentUrl=" + paymentUrl
                + ", availableLinkMethods=" + availableLinkMethods
                + ", status=" + status
                + ", urlRedirect=" + urlRedirect
                + ", qrCode=" + qrCode
                + "}";
    }
}

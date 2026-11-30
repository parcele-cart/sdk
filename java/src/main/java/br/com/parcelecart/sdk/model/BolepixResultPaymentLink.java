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
 * Objeto {@code paymentLink} de {@link BolepixResult}.
 *
 * <p>Gerado a partir de {@code BolepixResult.paymentLink} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentLink {

    @JsonProperty("idPayment")
    private String idPayment;

    @JsonProperty("paymentLinkId")
    private String paymentLinkId;

    @JsonProperty("valueLiquid")
    private BigDecimal valueLiquid;

    @JsonProperty("expirationDate")
    private String expirationDate;

    @JsonProperty("paymentDate")
    private String paymentDate;

    @JsonProperty("paymentUrl")
    private String paymentUrl;

    @JsonProperty("chargeDocument")
    private BolepixResultPaymentLinkChargeDocument chargeDocument;

    @JsonProperty("imageBase64")
    private BolepixResultPaymentLinkImageBase64 imageBase64;

    @JsonProperty("orders")
    private List<Order> orders;

    @JsonProperty("dateTimePtBr")
    private String dateTimePtBr;

    @JsonProperty("status")
    private String status;

    /**
     * Cria um {@code BolepixResultPaymentLink} vazio; preencha com os setters.
     */
    public BolepixResultPaymentLink() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code idPayment}.
     *
     * @return o valor de {@code idPayment}, ou {@code null} se ausente
     */
    public String getIdPayment() {
        return idPayment;
    }

    /**
     * Define o campo {@code idPayment}.
     *
     * @param idPayment o novo valor de {@code idPayment}
     */
    public void setIdPayment(String idPayment) {
        this.idPayment = idPayment;
    }

    /**
     * Define o campo {@code idPayment} e devolve este objeto, para encadear chamadas.
     *
     * @param idPayment o novo valor de {@code idPayment}
     * @return este objeto
     */
    public BolepixResultPaymentLink idPayment(String idPayment) {
        this.idPayment = idPayment;
        return this;
    }

    /**
     * Devolve o campo {@code paymentLinkId}.
     *
     * @return o valor de {@code paymentLinkId}, ou {@code null} se ausente
     */
    public String getPaymentLinkId() {
        return paymentLinkId;
    }

    /**
     * Define o campo {@code paymentLinkId}.
     *
     * @param paymentLinkId o novo valor de {@code paymentLinkId}
     */
    public void setPaymentLinkId(String paymentLinkId) {
        this.paymentLinkId = paymentLinkId;
    }

    /**
     * Define o campo {@code paymentLinkId} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentLinkId o novo valor de {@code paymentLinkId}
     * @return este objeto
     */
    public BolepixResultPaymentLink paymentLinkId(String paymentLinkId) {
        this.paymentLinkId = paymentLinkId;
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
    public BolepixResultPaymentLink valueLiquid(BigDecimal valueLiquid) {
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
    public BolepixResultPaymentLink expirationDate(String expirationDate) {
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
    public BolepixResultPaymentLink paymentDate(String paymentDate) {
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
    public BolepixResultPaymentLink paymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
        return this;
    }

    /**
     * Devolve o campo {@code chargeDocument}.
     *
     * @return o valor de {@code chargeDocument}, ou {@code null} se ausente
     */
    public BolepixResultPaymentLinkChargeDocument getChargeDocument() {
        return chargeDocument;
    }

    /**
     * Define o campo {@code chargeDocument}.
     *
     * @param chargeDocument o novo valor de {@code chargeDocument}
     */
    public void setChargeDocument(BolepixResultPaymentLinkChargeDocument chargeDocument) {
        this.chargeDocument = chargeDocument;
    }

    /**
     * Define o campo {@code chargeDocument} e devolve este objeto, para encadear chamadas.
     *
     * @param chargeDocument o novo valor de {@code chargeDocument}
     * @return este objeto
     */
    public BolepixResultPaymentLink chargeDocument(BolepixResultPaymentLinkChargeDocument chargeDocument) {
        this.chargeDocument = chargeDocument;
        return this;
    }

    /**
     * Devolve o campo {@code imageBase64}.
     *
     * @return o valor de {@code imageBase64}, ou {@code null} se ausente
     */
    public BolepixResultPaymentLinkImageBase64 getImageBase64() {
        return imageBase64;
    }

    /**
     * Define o campo {@code imageBase64}.
     *
     * @param imageBase64 o novo valor de {@code imageBase64}
     */
    public void setImageBase64(BolepixResultPaymentLinkImageBase64 imageBase64) {
        this.imageBase64 = imageBase64;
    }

    /**
     * Define o campo {@code imageBase64} e devolve este objeto, para encadear chamadas.
     *
     * @param imageBase64 o novo valor de {@code imageBase64}
     * @return este objeto
     */
    public BolepixResultPaymentLink imageBase64(BolepixResultPaymentLinkImageBase64 imageBase64) {
        this.imageBase64 = imageBase64;
        return this;
    }

    /**
     * Devolve o campo {@code orders}.
     *
     * @return o valor de {@code orders}, ou {@code null} se ausente
     */
    public List<Order> getOrders() {
        return orders;
    }

    /**
     * Define o campo {@code orders}.
     *
     * @param orders o novo valor de {@code orders}
     */
    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    /**
     * Define o campo {@code orders} e devolve este objeto, para encadear chamadas.
     *
     * @param orders o novo valor de {@code orders}
     * @return este objeto
     */
    public BolepixResultPaymentLink orders(List<Order> orders) {
        this.orders = orders;
        return this;
    }

    /**
     * Devolve o campo {@code dateTimePtBr}.
     *
     * @return o valor de {@code dateTimePtBr}, ou {@code null} se ausente
     */
    public String getDateTimePtBr() {
        return dateTimePtBr;
    }

    /**
     * Define o campo {@code dateTimePtBr}.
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
    public BolepixResultPaymentLink dateTimePtBr(String dateTimePtBr) {
        this.dateTimePtBr = dateTimePtBr;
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
    public BolepixResultPaymentLink status(String status) {
        this.status = status;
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
        BolepixResultPaymentLink other = (BolepixResultPaymentLink) o;
        return Objects.equals(idPayment, other.idPayment)
                && Objects.equals(paymentLinkId, other.paymentLinkId)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(expirationDate, other.expirationDate)
                && Objects.equals(paymentDate, other.paymentDate)
                && Objects.equals(paymentUrl, other.paymentUrl)
                && Objects.equals(chargeDocument, other.chargeDocument)
                && Objects.equals(imageBase64, other.imageBase64)
                && Objects.equals(orders, other.orders)
                && Objects.equals(dateTimePtBr, other.dateTimePtBr)
                && Objects.equals(status, other.status);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(idPayment, paymentLinkId, valueLiquid, expirationDate, paymentDate, paymentUrl, chargeDocument, imageBase64, orders, dateTimePtBr, status);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentLink{"
                + "idPayment=" + idPayment
                + ", paymentLinkId=" + paymentLinkId
                + ", valueLiquid=" + valueLiquid
                + ", expirationDate=" + expirationDate
                + ", paymentDate=" + paymentDate
                + ", paymentUrl=" + paymentUrl
                + ", chargeDocument=" + chargeDocument
                + ", imageBase64=" + imageBase64
                + ", orders=" + orders
                + ", dateTimePtBr=" + dateTimePtBr
                + ", status=" + status
                + "}";
    }
}

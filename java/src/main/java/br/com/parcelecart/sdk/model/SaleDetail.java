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
 * Modelo {@code SaleDetail} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code SaleDetail} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class SaleDetail {

    @JsonProperty("id")
    private String id;

    @JsonProperty("dateOfSale")
    private String dateOfSale;

    @JsonProperty("valueLiquid")
    private BigDecimal valueLiquid;

    @JsonProperty("valueBrute")
    private BigDecimal valueBrute;

    @JsonProperty("status")
    private SaleStatus status;

    @JsonProperty("typeOfPayment")
    private String typeOfPayment;

    @JsonProperty("installment")
    private Integer installment;

    @JsonProperty("typeOfSale")
    private TypeOfSale typeOfSale;

    @JsonProperty("fee_tr")
    private String fee_tr;

    @JsonProperty("cardNumber")
    private String cardNumber;

    @JsonProperty("cardHolder")
    private String cardHolder;

    @JsonProperty("brand")
    private String brand;

    @JsonProperty("establishmentName")
    private String establishmentName;

    @JsonProperty("clientReceipt")
    private String clientReceipt;

    @JsonProperty("merchantReceipt")
    private String merchantReceipt;

    @JsonProperty("debtorName")
    private String debtorName;

    @JsonProperty("debtorTaxId")
    private String debtorTaxId;

    @JsonProperty("debtorBankName")
    private String debtorBankName;

    @JsonProperty("endToEnd")
    private String endToEnd;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    /**
     * Cria um {@code SaleDetail} vazio; preencha com os setters.
     */
    public SaleDetail() {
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
    public SaleDetail id(String id) {
        this.id = id;
        return this;
    }

    /**
     * Devolve o campo {@code dateOfSale}: data da venda. Pode vir {@code null} em vendas antigas sem data registrada.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code dateOfSale}, ou {@code null} se ausente
     */
    public String getDateOfSale() {
        return dateOfSale;
    }

    /**
     * Define o campo {@code dateOfSale}: data da venda. Pode vir {@code null} em vendas antigas sem data registrada.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param dateOfSale o novo valor de {@code dateOfSale}
     */
    public void setDateOfSale(String dateOfSale) {
        this.dateOfSale = dateOfSale;
    }

    /**
     * Define o campo {@code dateOfSale} e devolve este objeto, para encadear chamadas.
     *
     * @param dateOfSale o novo valor de {@code dateOfSale}
     * @return este objeto
     */
    public SaleDetail dateOfSale(String dateOfSale) {
        this.dateOfSale = dateOfSale;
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
    public SaleDetail valueLiquid(BigDecimal valueLiquid) {
        this.valueLiquid = valueLiquid;
        return this;
    }

    /**
     * Devolve o campo {@code valueBrute}: valor bruto, em reais.
     *
     * @return o valor de {@code valueBrute}, ou {@code null} se ausente
     */
    public BigDecimal getValueBrute() {
        return valueBrute;
    }

    /**
     * Define o campo {@code valueBrute}: valor bruto, em reais.
     *
     * @param valueBrute o novo valor de {@code valueBrute}
     */
    public void setValueBrute(BigDecimal valueBrute) {
        this.valueBrute = valueBrute;
    }

    /**
     * Define o campo {@code valueBrute} e devolve este objeto, para encadear chamadas.
     *
     * @param valueBrute o novo valor de {@code valueBrute}
     * @return este objeto
     */
    public SaleDetail valueBrute(BigDecimal valueBrute) {
        this.valueBrute = valueBrute;
        return this;
    }

    /**
     * Devolve o campo {@code status}.
     *
     * @return o valor de {@code status}, ou {@code null} se ausente
     */
    public SaleStatus getStatus() {
        return status;
    }

    /**
     * Define o campo {@code status}.
     *
     * @param status o novo valor de {@code status}
     */
    public void setStatus(SaleStatus status) {
        this.status = status;
    }

    /**
     * Define o campo {@code status} e devolve este objeto, para encadear chamadas.
     *
     * @param status o novo valor de {@code status}
     * @return este objeto
     */
    public SaleDetail status(SaleStatus status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code typeOfPayment}.
     *
     * @return o valor de {@code typeOfPayment}, ou {@code null} se ausente
     */
    public String getTypeOfPayment() {
        return typeOfPayment;
    }

    /**
     * Define o campo {@code typeOfPayment}.
     *
     * @param typeOfPayment o novo valor de {@code typeOfPayment}
     */
    public void setTypeOfPayment(String typeOfPayment) {
        this.typeOfPayment = typeOfPayment;
    }

    /**
     * Define o campo {@code typeOfPayment} e devolve este objeto, para encadear chamadas.
     *
     * @param typeOfPayment o novo valor de {@code typeOfPayment}
     * @return este objeto
     */
    public SaleDetail typeOfPayment(String typeOfPayment) {
        this.typeOfPayment = typeOfPayment;
        return this;
    }

    /**
     * Devolve o campo {@code installment}.
     *
     * @return o valor de {@code installment}, ou {@code null} se ausente
     */
    public Integer getInstallment() {
        return installment;
    }

    /**
     * Define o campo {@code installment}.
     *
     * @param installment o novo valor de {@code installment}
     */
    public void setInstallment(Integer installment) {
        this.installment = installment;
    }

    /**
     * Define o campo {@code installment} e devolve este objeto, para encadear chamadas.
     *
     * @param installment o novo valor de {@code installment}
     * @return este objeto
     */
    public SaleDetail installment(Integer installment) {
        this.installment = installment;
        return this;
    }

    /**
     * Devolve o campo {@code typeOfSale}.
     *
     * @return o valor de {@code typeOfSale}, ou {@code null} se ausente
     */
    public TypeOfSale getTypeOfSale() {
        return typeOfSale;
    }

    /**
     * Define o campo {@code typeOfSale}.
     *
     * @param typeOfSale o novo valor de {@code typeOfSale}
     */
    public void setTypeOfSale(TypeOfSale typeOfSale) {
        this.typeOfSale = typeOfSale;
    }

    /**
     * Define o campo {@code typeOfSale} e devolve este objeto, para encadear chamadas.
     *
     * @param typeOfSale o novo valor de {@code typeOfSale}
     * @return este objeto
     */
    public SaleDetail typeOfSale(TypeOfSale typeOfSale) {
        this.typeOfSale = typeOfSale;
        return this;
    }

    /**
     * Devolve o campo {@code fee_tr}: taxa da transação.
     *
     * @return o valor de {@code fee_tr}, ou {@code null} se ausente
     */
    public String getFee_tr() {
        return fee_tr;
    }

    /**
     * Define o campo {@code fee_tr}: taxa da transação.
     *
     * @param fee_tr o novo valor de {@code fee_tr}
     */
    public void setFee_tr(String fee_tr) {
        this.fee_tr = fee_tr;
    }

    /**
     * Define o campo {@code fee_tr} e devolve este objeto, para encadear chamadas.
     *
     * @param fee_tr o novo valor de {@code fee_tr}
     * @return este objeto
     */
    public SaleDetail fee_tr(String fee_tr) {
        this.fee_tr = fee_tr;
        return this;
    }

    /**
     * Devolve o campo {@code cardNumber}: número do cartão mascarado.
     *
     * @return o valor de {@code cardNumber}, ou {@code null} se ausente
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * Define o campo {@code cardNumber}: número do cartão mascarado.
     *
     * @param cardNumber o novo valor de {@code cardNumber}
     */
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    /**
     * Define o campo {@code cardNumber} e devolve este objeto, para encadear chamadas.
     *
     * @param cardNumber o novo valor de {@code cardNumber}
     * @return este objeto
     */
    public SaleDetail cardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
        return this;
    }

    /**
     * Devolve o campo {@code cardHolder}.
     *
     * @return o valor de {@code cardHolder}, ou {@code null} se ausente
     */
    public String getCardHolder() {
        return cardHolder;
    }

    /**
     * Define o campo {@code cardHolder}.
     *
     * @param cardHolder o novo valor de {@code cardHolder}
     */
    public void setCardHolder(String cardHolder) {
        this.cardHolder = cardHolder;
    }

    /**
     * Define o campo {@code cardHolder} e devolve este objeto, para encadear chamadas.
     *
     * @param cardHolder o novo valor de {@code cardHolder}
     * @return este objeto
     */
    public SaleDetail cardHolder(String cardHolder) {
        this.cardHolder = cardHolder;
        return this;
    }

    /**
     * Devolve o campo {@code brand}.
     *
     * @return o valor de {@code brand}, ou {@code null} se ausente
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Define o campo {@code brand}.
     *
     * @param brand o novo valor de {@code brand}
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Define o campo {@code brand} e devolve este objeto, para encadear chamadas.
     *
     * @param brand o novo valor de {@code brand}
     * @return este objeto
     */
    public SaleDetail brand(String brand) {
        this.brand = brand;
        return this;
    }

    /**
     * Devolve o campo {@code establishmentName}.
     *
     * @return o valor de {@code establishmentName}, ou {@code null} se ausente
     */
    public String getEstablishmentName() {
        return establishmentName;
    }

    /**
     * Define o campo {@code establishmentName}.
     *
     * @param establishmentName o novo valor de {@code establishmentName}
     */
    public void setEstablishmentName(String establishmentName) {
        this.establishmentName = establishmentName;
    }

    /**
     * Define o campo {@code establishmentName} e devolve este objeto, para encadear chamadas.
     *
     * @param establishmentName o novo valor de {@code establishmentName}
     * @return este objeto
     */
    public SaleDetail establishmentName(String establishmentName) {
        this.establishmentName = establishmentName;
        return this;
    }

    /**
     * Devolve o campo {@code clientReceipt}: comprovante da via do cliente.
     *
     * @return o valor de {@code clientReceipt}, ou {@code null} se ausente
     */
    public String getClientReceipt() {
        return clientReceipt;
    }

    /**
     * Define o campo {@code clientReceipt}: comprovante da via do cliente.
     *
     * @param clientReceipt o novo valor de {@code clientReceipt}
     */
    public void setClientReceipt(String clientReceipt) {
        this.clientReceipt = clientReceipt;
    }

    /**
     * Define o campo {@code clientReceipt} e devolve este objeto, para encadear chamadas.
     *
     * @param clientReceipt o novo valor de {@code clientReceipt}
     * @return este objeto
     */
    public SaleDetail clientReceipt(String clientReceipt) {
        this.clientReceipt = clientReceipt;
        return this;
    }

    /**
     * Devolve o campo {@code merchantReceipt}: comprovante da via do estabelecimento.
     *
     * @return o valor de {@code merchantReceipt}, ou {@code null} se ausente
     */
    public String getMerchantReceipt() {
        return merchantReceipt;
    }

    /**
     * Define o campo {@code merchantReceipt}: comprovante da via do estabelecimento.
     *
     * @param merchantReceipt o novo valor de {@code merchantReceipt}
     */
    public void setMerchantReceipt(String merchantReceipt) {
        this.merchantReceipt = merchantReceipt;
    }

    /**
     * Define o campo {@code merchantReceipt} e devolve este objeto, para encadear chamadas.
     *
     * @param merchantReceipt o novo valor de {@code merchantReceipt}
     * @return este objeto
     */
    public SaleDetail merchantReceipt(String merchantReceipt) {
        this.merchantReceipt = merchantReceipt;
        return this;
    }

    /**
     * Devolve o campo {@code debtorName}.
     *
     * @return o valor de {@code debtorName}, ou {@code null} se ausente
     */
    public String getDebtorName() {
        return debtorName;
    }

    /**
     * Define o campo {@code debtorName}.
     *
     * @param debtorName o novo valor de {@code debtorName}
     */
    public void setDebtorName(String debtorName) {
        this.debtorName = debtorName;
    }

    /**
     * Define o campo {@code debtorName} e devolve este objeto, para encadear chamadas.
     *
     * @param debtorName o novo valor de {@code debtorName}
     * @return este objeto
     */
    public SaleDetail debtorName(String debtorName) {
        this.debtorName = debtorName;
        return this;
    }

    /**
     * Devolve o campo {@code debtorTaxId}.
     *
     * @return o valor de {@code debtorTaxId}, ou {@code null} se ausente
     */
    public String getDebtorTaxId() {
        return debtorTaxId;
    }

    /**
     * Define o campo {@code debtorTaxId}.
     *
     * @param debtorTaxId o novo valor de {@code debtorTaxId}
     */
    public void setDebtorTaxId(String debtorTaxId) {
        this.debtorTaxId = debtorTaxId;
    }

    /**
     * Define o campo {@code debtorTaxId} e devolve este objeto, para encadear chamadas.
     *
     * @param debtorTaxId o novo valor de {@code debtorTaxId}
     * @return este objeto
     */
    public SaleDetail debtorTaxId(String debtorTaxId) {
        this.debtorTaxId = debtorTaxId;
        return this;
    }

    /**
     * Devolve o campo {@code debtorBankName}.
     *
     * @return o valor de {@code debtorBankName}, ou {@code null} se ausente
     */
    public String getDebtorBankName() {
        return debtorBankName;
    }

    /**
     * Define o campo {@code debtorBankName}.
     *
     * @param debtorBankName o novo valor de {@code debtorBankName}
     */
    public void setDebtorBankName(String debtorBankName) {
        this.debtorBankName = debtorBankName;
    }

    /**
     * Define o campo {@code debtorBankName} e devolve este objeto, para encadear chamadas.
     *
     * @param debtorBankName o novo valor de {@code debtorBankName}
     * @return este objeto
     */
    public SaleDetail debtorBankName(String debtorBankName) {
        this.debtorBankName = debtorBankName;
        return this;
    }

    /**
     * Devolve o campo {@code endToEnd}: identificador end-to-end da transação Pix.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code endToEnd}, ou {@code null} se ausente
     */
    public String getEndToEnd() {
        return endToEnd;
    }

    /**
     * Define o campo {@code endToEnd}: identificador end-to-end da transação Pix.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param endToEnd o novo valor de {@code endToEnd}
     */
    public void setEndToEnd(String endToEnd) {
        this.endToEnd = endToEnd;
    }

    /**
     * Define o campo {@code endToEnd} e devolve este objeto, para encadear chamadas.
     *
     * @param endToEnd o novo valor de {@code endToEnd}
     * @return este objeto
     */
    public SaleDetail endToEnd(String endToEnd) {
        this.endToEnd = endToEnd;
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
    public SaleDetail orders(List<OrderInput> orders) {
        this.orders = orders;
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
        SaleDetail other = (SaleDetail) o;
        return Objects.equals(id, other.id)
                && Objects.equals(dateOfSale, other.dateOfSale)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(valueBrute, other.valueBrute)
                && Objects.equals(status, other.status)
                && Objects.equals(typeOfPayment, other.typeOfPayment)
                && Objects.equals(installment, other.installment)
                && Objects.equals(typeOfSale, other.typeOfSale)
                && Objects.equals(fee_tr, other.fee_tr)
                && Objects.equals(cardNumber, other.cardNumber)
                && Objects.equals(cardHolder, other.cardHolder)
                && Objects.equals(brand, other.brand)
                && Objects.equals(establishmentName, other.establishmentName)
                && Objects.equals(clientReceipt, other.clientReceipt)
                && Objects.equals(merchantReceipt, other.merchantReceipt)
                && Objects.equals(debtorName, other.debtorName)
                && Objects.equals(debtorTaxId, other.debtorTaxId)
                && Objects.equals(debtorBankName, other.debtorBankName)
                && Objects.equals(endToEnd, other.endToEnd)
                && Objects.equals(orders, other.orders);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, dateOfSale, valueLiquid, valueBrute, status, typeOfPayment, installment, typeOfSale, fee_tr, cardNumber, cardHolder, brand, establishmentName, clientReceipt, merchantReceipt, debtorName, debtorTaxId, debtorBankName, endToEnd, orders);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "SaleDetail{"
                + "id=" + id
                + ", dateOfSale=" + dateOfSale
                + ", valueLiquid=" + valueLiquid
                + ", valueBrute=" + valueBrute
                + ", status=" + status
                + ", typeOfPayment=" + typeOfPayment
                + ", installment=" + installment
                + ", typeOfSale=" + typeOfSale
                + ", fee_tr=" + fee_tr
                + ", cardNumber=" + cardNumber
                + ", cardHolder=" + cardHolder
                + ", brand=" + brand
                + ", establishmentName=" + establishmentName
                + ", clientReceipt=" + clientReceipt
                + ", merchantReceipt=" + merchantReceipt
                + ", debtorName=" + debtorName
                + ", debtorTaxId=" + debtorTaxId
                + ", debtorBankName=" + debtorBankName
                + ", endToEnd=" + endToEnd
                + ", orders=" + orders
                + "}";
    }
}

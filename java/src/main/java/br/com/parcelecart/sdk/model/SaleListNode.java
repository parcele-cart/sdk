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
 * Modelo {@code SaleListNode} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code SaleListNode} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class SaleListNode {

    @JsonProperty("id")
    private String id;

    @JsonProperty("dateOfSale")
    private String dateOfSale;

    @JsonProperty("dateOfReceivables")
    private String dateOfReceivables;

    @JsonProperty("valueLiquid")
    private BigDecimal valueLiquid;

    @JsonProperty("valueBrute")
    private BigDecimal valueBrute;

    @JsonProperty("brand")
    private String brand;

    @JsonProperty("installment")
    private Integer installment;

    @JsonProperty("typeOfPayment")
    private String typeOfPayment;

    @JsonProperty("typeOfSale")
    private TypeOfSale typeOfSale;

    @JsonProperty("cardNumber")
    private String cardNumber;

    @JsonProperty("cardHolder")
    private String cardHolder;

    @JsonProperty("status")
    private SaleStatus status;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    @JsonProperty("createdAt")
    private String createdAt;

    /**
     * Cria um {@code SaleListNode} vazio; preencha com os setters.
     */
    public SaleListNode() {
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
    public SaleListNode id(String id) {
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
    public SaleListNode dateOfSale(String dateOfSale) {
        this.dateOfSale = dateOfSale;
        return this;
    }

    /**
     * Devolve o campo {@code dateOfReceivables}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code dateOfReceivables}, ou {@code null} se ausente
     */
    public String getDateOfReceivables() {
        return dateOfReceivables;
    }

    /**
     * Define o campo {@code dateOfReceivables}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param dateOfReceivables o novo valor de {@code dateOfReceivables}
     */
    public void setDateOfReceivables(String dateOfReceivables) {
        this.dateOfReceivables = dateOfReceivables;
    }

    /**
     * Define o campo {@code dateOfReceivables} e devolve este objeto, para encadear chamadas.
     *
     * @param dateOfReceivables o novo valor de {@code dateOfReceivables}
     * @return este objeto
     */
    public SaleListNode dateOfReceivables(String dateOfReceivables) {
        this.dateOfReceivables = dateOfReceivables;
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
    public SaleListNode valueLiquid(BigDecimal valueLiquid) {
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
    public SaleListNode valueBrute(BigDecimal valueBrute) {
        this.valueBrute = valueBrute;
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
    public SaleListNode brand(String brand) {
        this.brand = brand;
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
    public SaleListNode installment(Integer installment) {
        this.installment = installment;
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
    public SaleListNode typeOfPayment(String typeOfPayment) {
        this.typeOfPayment = typeOfPayment;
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
    public SaleListNode typeOfSale(TypeOfSale typeOfSale) {
        this.typeOfSale = typeOfSale;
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
    public SaleListNode cardNumber(String cardNumber) {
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
    public SaleListNode cardHolder(String cardHolder) {
        this.cardHolder = cardHolder;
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
    public SaleListNode status(SaleStatus status) {
        this.status = status;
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
    public SaleListNode orders(List<OrderInput> orders) {
        this.orders = orders;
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
    public SaleListNode createdAt(String createdAt) {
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
        SaleListNode other = (SaleListNode) o;
        return Objects.equals(id, other.id)
                && Objects.equals(dateOfSale, other.dateOfSale)
                && Objects.equals(dateOfReceivables, other.dateOfReceivables)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(valueBrute, other.valueBrute)
                && Objects.equals(brand, other.brand)
                && Objects.equals(installment, other.installment)
                && Objects.equals(typeOfPayment, other.typeOfPayment)
                && Objects.equals(typeOfSale, other.typeOfSale)
                && Objects.equals(cardNumber, other.cardNumber)
                && Objects.equals(cardHolder, other.cardHolder)
                && Objects.equals(status, other.status)
                && Objects.equals(orders, other.orders)
                && Objects.equals(createdAt, other.createdAt);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, dateOfSale, dateOfReceivables, valueLiquid, valueBrute, brand, installment, typeOfPayment, typeOfSale, cardNumber, cardHolder, status, orders, createdAt);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "SaleListNode{"
                + "id=" + id
                + ", dateOfSale=" + dateOfSale
                + ", dateOfReceivables=" + dateOfReceivables
                + ", valueLiquid=" + valueLiquid
                + ", valueBrute=" + valueBrute
                + ", brand=" + brand
                + ", installment=" + installment
                + ", typeOfPayment=" + typeOfPayment
                + ", typeOfSale=" + typeOfSale
                + ", cardNumber=" + cardNumber
                + ", cardHolder=" + cardHolder
                + ", status=" + status
                + ", orders=" + orders
                + ", createdAt=" + createdAt
                + "}";
    }
}

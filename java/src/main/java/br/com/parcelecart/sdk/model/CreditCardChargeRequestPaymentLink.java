// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Objeto {@code paymentLink} de {@link CreditCardChargeRequest}.
 *
 * <p>Gerado a partir de {@code CreditCardChargeRequest.paymentLink} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class CreditCardChargeRequestPaymentLink {

    @JsonProperty("valueBrute")
    private Integer valueBrute;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    @JsonProperty("expirationDate")
    private String expirationDate;

    /**
     * Cria um {@code CreditCardChargeRequestPaymentLink} vazio; preencha com os setters.
     */
    public CreditCardChargeRequestPaymentLink() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code valueBrute}: valor bruto da cobrança, em centavos.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code valueBrute}, ou {@code null} se ausente
     */
    public Integer getValueBrute() {
        return valueBrute;
    }

    /**
     * Define o campo {@code valueBrute}: valor bruto da cobrança, em centavos.
     *
     * <p>Obrigatório na requisição.
     *
     * @param valueBrute o novo valor de {@code valueBrute}
     */
    public void setValueBrute(Integer valueBrute) {
        this.valueBrute = valueBrute;
    }

    /**
     * Define o campo {@code valueBrute} e devolve este objeto, para encadear chamadas.
     *
     * @param valueBrute o novo valor de {@code valueBrute}
     * @return este objeto
     */
    public CreditCardChargeRequestPaymentLink valueBrute(Integer valueBrute) {
        this.valueBrute = valueBrute;
        return this;
    }

    /**
     * Devolve o campo {@code orders}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code orders}, ou {@code null} se ausente
     */
    public List<OrderInput> getOrders() {
        return orders;
    }

    /**
     * Define o campo {@code orders}.
     *
     * <p>Obrigatório na requisição.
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
    public CreditCardChargeRequestPaymentLink orders(List<OrderInput> orders) {
        this.orders = orders;
        return this;
    }

    /**
     * Devolve o campo {@code expirationDate}: data de expiração ({@code AAAA-MM-DD}).
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code expirationDate}, ou {@code null} se ausente
     */
    public String getExpirationDate() {
        return expirationDate;
    }

    /**
     * Define o campo {@code expirationDate}: data de expiração ({@code AAAA-MM-DD}).
     *
     * <p>Obrigatório na requisição.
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
    public CreditCardChargeRequestPaymentLink expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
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
        CreditCardChargeRequestPaymentLink other = (CreditCardChargeRequestPaymentLink) o;
        return Objects.equals(valueBrute, other.valueBrute)
                && Objects.equals(orders, other.orders)
                && Objects.equals(expirationDate, other.expirationDate);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(valueBrute, orders, expirationDate);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "CreditCardChargeRequestPaymentLink{"
                + "valueBrute=" + valueBrute
                + ", orders=" + orders
                + ", expirationDate=" + expirationDate
                + "}";
    }
}

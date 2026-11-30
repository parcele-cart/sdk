// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code CreditCardChargeRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code CreditCardChargeRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class CreditCardChargeRequest {

    @JsonProperty("customer")
    private Customer customer;

    @JsonProperty("payment")
    private CreditCardChargeRequestPayment payment;

    @JsonProperty("cardInfo")
    private CardInfo cardInfo;

    @JsonProperty("paymentLink")
    private CreditCardChargeRequestPaymentLink paymentLink;

    /**
     * Cria um {@code CreditCardChargeRequest} vazio; preencha com os setters.
     */
    public CreditCardChargeRequest() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code customer}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code customer}, ou {@code null} se ausente
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Define o campo {@code customer}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param customer o novo valor de {@code customer}
     */
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    /**
     * Define o campo {@code customer} e devolve este objeto, para encadear chamadas.
     *
     * @param customer o novo valor de {@code customer}
     * @return este objeto
     */
    public CreditCardChargeRequest customer(Customer customer) {
        this.customer = customer;
        return this;
    }

    /**
     * Devolve o campo {@code payment}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code payment}, ou {@code null} se ausente
     */
    public CreditCardChargeRequestPayment getPayment() {
        return payment;
    }

    /**
     * Define o campo {@code payment}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param payment o novo valor de {@code payment}
     */
    public void setPayment(CreditCardChargeRequestPayment payment) {
        this.payment = payment;
    }

    /**
     * Define o campo {@code payment} e devolve este objeto, para encadear chamadas.
     *
     * @param payment o novo valor de {@code payment}
     * @return este objeto
     */
    public CreditCardChargeRequest payment(CreditCardChargeRequestPayment payment) {
        this.payment = payment;
        return this;
    }

    /**
     * Devolve o campo {@code cardInfo}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code cardInfo}, ou {@code null} se ausente
     */
    public CardInfo getCardInfo() {
        return cardInfo;
    }

    /**
     * Define o campo {@code cardInfo}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param cardInfo o novo valor de {@code cardInfo}
     */
    public void setCardInfo(CardInfo cardInfo) {
        this.cardInfo = cardInfo;
    }

    /**
     * Define o campo {@code cardInfo} e devolve este objeto, para encadear chamadas.
     *
     * @param cardInfo o novo valor de {@code cardInfo}
     * @return este objeto
     */
    public CreditCardChargeRequest cardInfo(CardInfo cardInfo) {
        this.cardInfo = cardInfo;
        return this;
    }

    /**
     * Devolve o campo {@code paymentLink}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code paymentLink}, ou {@code null} se ausente
     */
    public CreditCardChargeRequestPaymentLink getPaymentLink() {
        return paymentLink;
    }

    /**
     * Define o campo {@code paymentLink}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param paymentLink o novo valor de {@code paymentLink}
     */
    public void setPaymentLink(CreditCardChargeRequestPaymentLink paymentLink) {
        this.paymentLink = paymentLink;
    }

    /**
     * Define o campo {@code paymentLink} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentLink o novo valor de {@code paymentLink}
     * @return este objeto
     */
    public CreditCardChargeRequest paymentLink(CreditCardChargeRequestPaymentLink paymentLink) {
        this.paymentLink = paymentLink;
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
        CreditCardChargeRequest other = (CreditCardChargeRequest) o;
        return Objects.equals(customer, other.customer)
                && Objects.equals(payment, other.payment)
                && Objects.equals(cardInfo, other.cardInfo)
                && Objects.equals(paymentLink, other.paymentLink);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(customer, payment, cardInfo, paymentLink);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "CreditCardChargeRequest{"
                + "customer=" + customer
                + ", payment=" + payment
                + ", cardInfo=" + cardInfo
                + ", paymentLink=" + paymentLink
                + "}";
    }
}

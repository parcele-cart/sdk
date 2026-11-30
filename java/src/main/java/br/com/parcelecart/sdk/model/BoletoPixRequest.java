// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code BoletoPixRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code BoletoPixRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BoletoPixRequest {

    @JsonProperty("customer")
    private Customer customer;

    @JsonProperty("payment")
    private BoletoPixRequestPayment payment;

    /**
     * Cria um {@code BoletoPixRequest} vazio; preencha com os setters.
     */
    public BoletoPixRequest() {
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
    public BoletoPixRequest customer(Customer customer) {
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
    public BoletoPixRequestPayment getPayment() {
        return payment;
    }

    /**
     * Define o campo {@code payment}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param payment o novo valor de {@code payment}
     */
    public void setPayment(BoletoPixRequestPayment payment) {
        this.payment = payment;
    }

    /**
     * Define o campo {@code payment} e devolve este objeto, para encadear chamadas.
     *
     * @param payment o novo valor de {@code payment}
     * @return este objeto
     */
    public BoletoPixRequest payment(BoletoPixRequestPayment payment) {
        this.payment = payment;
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
        BoletoPixRequest other = (BoletoPixRequest) o;
        return Objects.equals(customer, other.customer)
                && Objects.equals(payment, other.payment);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(customer, payment);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BoletoPixRequest{"
                + "customer=" + customer
                + ", payment=" + payment
                + "}";
    }
}

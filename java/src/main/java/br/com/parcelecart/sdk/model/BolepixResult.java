// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code BolepixResult} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code BolepixResult} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResult {

    @JsonProperty("paymentLink")
    private BolepixResultPaymentLink paymentLink;

    @JsonProperty("payment")
    private BolepixResultPayment payment;

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("errors")
    private List<String> errors;

    /**
     * Cria um {@code BolepixResult} vazio; preencha com os setters.
     */
    public BolepixResult() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code paymentLink}.
     *
     * @return o valor de {@code paymentLink}, ou {@code null} se ausente
     */
    public BolepixResultPaymentLink getPaymentLink() {
        return paymentLink;
    }

    /**
     * Define o campo {@code paymentLink}.
     *
     * @param paymentLink o novo valor de {@code paymentLink}
     */
    public void setPaymentLink(BolepixResultPaymentLink paymentLink) {
        this.paymentLink = paymentLink;
    }

    /**
     * Define o campo {@code paymentLink} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentLink o novo valor de {@code paymentLink}
     * @return este objeto
     */
    public BolepixResult paymentLink(BolepixResultPaymentLink paymentLink) {
        this.paymentLink = paymentLink;
        return this;
    }

    /**
     * Devolve o campo {@code payment}.
     *
     * @return o valor de {@code payment}, ou {@code null} se ausente
     */
    public BolepixResultPayment getPayment() {
        return payment;
    }

    /**
     * Define o campo {@code payment}.
     *
     * @param payment o novo valor de {@code payment}
     */
    public void setPayment(BolepixResultPayment payment) {
        this.payment = payment;
    }

    /**
     * Define o campo {@code payment} e devolve este objeto, para encadear chamadas.
     *
     * @param payment o novo valor de {@code payment}
     * @return este objeto
     */
    public BolepixResult payment(BolepixResultPayment payment) {
        this.payment = payment;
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
    public BolepixResult status(String status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code message}.
     *
     * @return o valor de {@code message}, ou {@code null} se ausente
     */
    public String getMessage() {
        return message;
    }

    /**
     * Define o campo {@code message}.
     *
     * @param message o novo valor de {@code message}
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Define o campo {@code message} e devolve este objeto, para encadear chamadas.
     *
     * @param message o novo valor de {@code message}
     * @return este objeto
     */
    public BolepixResult message(String message) {
        this.message = message;
        return this;
    }

    /**
     * Devolve o campo {@code errors}.
     *
     * @return o valor de {@code errors}, ou {@code null} se ausente
     */
    public List<String> getErrors() {
        return errors;
    }

    /**
     * Define o campo {@code errors}.
     *
     * @param errors o novo valor de {@code errors}
     */
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    /**
     * Define o campo {@code errors} e devolve este objeto, para encadear chamadas.
     *
     * @param errors o novo valor de {@code errors}
     * @return este objeto
     */
    public BolepixResult errors(List<String> errors) {
        this.errors = errors;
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
        BolepixResult other = (BolepixResult) o;
        return Objects.equals(paymentLink, other.paymentLink)
                && Objects.equals(payment, other.payment)
                && Objects.equals(status, other.status)
                && Objects.equals(message, other.message)
                && Objects.equals(errors, other.errors);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(paymentLink, payment, status, message, errors);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResult{"
                + "paymentLink=" + paymentLink
                + ", payment=" + payment
                + ", status=" + status
                + ", message=" + message
                + ", errors=" + errors
                + "}";
    }
}

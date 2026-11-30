// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code payment} de {@link BolepixResult}.
 *
 * <p>Gerado a partir de {@code BolepixResult.payment} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPayment {

    @JsonProperty("debtor")
    private BolepixResultPaymentDebtor debtor;

    @JsonProperty("receiver")
    private BolepixResultPaymentReceiver receiver;

    @JsonProperty("pix")
    private BolepixResultPaymentPix pix;

    @JsonProperty("boleto")
    private BolepixResultPaymentBoleto boleto;

    /**
     * Cria um {@code BolepixResultPayment} vazio; preencha com os setters.
     */
    public BolepixResultPayment() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code debtor}.
     *
     * @return o valor de {@code debtor}, ou {@code null} se ausente
     */
    public BolepixResultPaymentDebtor getDebtor() {
        return debtor;
    }

    /**
     * Define o campo {@code debtor}.
     *
     * @param debtor o novo valor de {@code debtor}
     */
    public void setDebtor(BolepixResultPaymentDebtor debtor) {
        this.debtor = debtor;
    }

    /**
     * Define o campo {@code debtor} e devolve este objeto, para encadear chamadas.
     *
     * @param debtor o novo valor de {@code debtor}
     * @return este objeto
     */
    public BolepixResultPayment debtor(BolepixResultPaymentDebtor debtor) {
        this.debtor = debtor;
        return this;
    }

    /**
     * Devolve o campo {@code receiver}.
     *
     * @return o valor de {@code receiver}, ou {@code null} se ausente
     */
    public BolepixResultPaymentReceiver getReceiver() {
        return receiver;
    }

    /**
     * Define o campo {@code receiver}.
     *
     * @param receiver o novo valor de {@code receiver}
     */
    public void setReceiver(BolepixResultPaymentReceiver receiver) {
        this.receiver = receiver;
    }

    /**
     * Define o campo {@code receiver} e devolve este objeto, para encadear chamadas.
     *
     * @param receiver o novo valor de {@code receiver}
     * @return este objeto
     */
    public BolepixResultPayment receiver(BolepixResultPaymentReceiver receiver) {
        this.receiver = receiver;
        return this;
    }

    /**
     * Devolve o campo {@code pix}.
     *
     * @return o valor de {@code pix}, ou {@code null} se ausente
     */
    public BolepixResultPaymentPix getPix() {
        return pix;
    }

    /**
     * Define o campo {@code pix}.
     *
     * @param pix o novo valor de {@code pix}
     */
    public void setPix(BolepixResultPaymentPix pix) {
        this.pix = pix;
    }

    /**
     * Define o campo {@code pix} e devolve este objeto, para encadear chamadas.
     *
     * @param pix o novo valor de {@code pix}
     * @return este objeto
     */
    public BolepixResultPayment pix(BolepixResultPaymentPix pix) {
        this.pix = pix;
        return this;
    }

    /**
     * Devolve o campo {@code boleto}.
     *
     * @return o valor de {@code boleto}, ou {@code null} se ausente
     */
    public BolepixResultPaymentBoleto getBoleto() {
        return boleto;
    }

    /**
     * Define o campo {@code boleto}.
     *
     * @param boleto o novo valor de {@code boleto}
     */
    public void setBoleto(BolepixResultPaymentBoleto boleto) {
        this.boleto = boleto;
    }

    /**
     * Define o campo {@code boleto} e devolve este objeto, para encadear chamadas.
     *
     * @param boleto o novo valor de {@code boleto}
     * @return este objeto
     */
    public BolepixResultPayment boleto(BolepixResultPaymentBoleto boleto) {
        this.boleto = boleto;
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
        BolepixResultPayment other = (BolepixResultPayment) o;
        return Objects.equals(debtor, other.debtor)
                && Objects.equals(receiver, other.receiver)
                && Objects.equals(pix, other.pix)
                && Objects.equals(boleto, other.boleto);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(debtor, receiver, pix, boleto);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPayment{"
                + "debtor=" + debtor
                + ", receiver=" + receiver
                + ", pix=" + pix
                + ", boleto=" + boleto
                + "}";
    }
}

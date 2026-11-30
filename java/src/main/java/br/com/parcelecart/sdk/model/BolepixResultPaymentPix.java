// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Objeto {@code pix} de {@link BolepixResultPayment}.
 *
 * <p>Gerado a partir de {@code BolepixResult.payment.pix} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentPix {

    @JsonProperty("transactionId")
    private String transactionId;

    @JsonProperty("transactionIdentification")
    private String transactionIdentification;

    @JsonProperty("status")
    private String status;

    @JsonProperty("key")
    private String key;

    @JsonProperty("emv")
    private String emv;

    @JsonProperty("amount")
    private BigDecimal amount;

    /**
     * Cria um {@code BolepixResultPaymentPix} vazio; preencha com os setters.
     */
    public BolepixResultPaymentPix() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code transactionId}.
     *
     * @return o valor de {@code transactionId}, ou {@code null} se ausente
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Define o campo {@code transactionId}.
     *
     * @param transactionId o novo valor de {@code transactionId}
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * Define o campo {@code transactionId} e devolve este objeto, para encadear chamadas.
     *
     * @param transactionId o novo valor de {@code transactionId}
     * @return este objeto
     */
    public BolepixResultPaymentPix transactionId(String transactionId) {
        this.transactionId = transactionId;
        return this;
    }

    /**
     * Devolve o campo {@code transactionIdentification}.
     *
     * @return o valor de {@code transactionIdentification}, ou {@code null} se ausente
     */
    public String getTransactionIdentification() {
        return transactionIdentification;
    }

    /**
     * Define o campo {@code transactionIdentification}.
     *
     * @param transactionIdentification o novo valor de {@code transactionIdentification}
     */
    public void setTransactionIdentification(String transactionIdentification) {
        this.transactionIdentification = transactionIdentification;
    }

    /**
     * Define o campo {@code transactionIdentification} e devolve este objeto, para encadear chamadas.
     *
     * @param transactionIdentification o novo valor de {@code transactionIdentification}
     * @return este objeto
     */
    public BolepixResultPaymentPix transactionIdentification(String transactionIdentification) {
        this.transactionIdentification = transactionIdentification;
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
    public BolepixResultPaymentPix status(String status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code key}.
     *
     * @return o valor de {@code key}, ou {@code null} se ausente
     */
    public String getKey() {
        return key;
    }

    /**
     * Define o campo {@code key}.
     *
     * @param key o novo valor de {@code key}
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * Define o campo {@code key} e devolve este objeto, para encadear chamadas.
     *
     * @param key o novo valor de {@code key}
     * @return este objeto
     */
    public BolepixResultPaymentPix key(String key) {
        this.key = key;
        return this;
    }

    /**
     * Devolve o campo {@code emv}: código Pix copia e cola.
     *
     * @return o valor de {@code emv}, ou {@code null} se ausente
     */
    public String getEmv() {
        return emv;
    }

    /**
     * Define o campo {@code emv}: código Pix copia e cola.
     *
     * @param emv o novo valor de {@code emv}
     */
    public void setEmv(String emv) {
        this.emv = emv;
    }

    /**
     * Define o campo {@code emv} e devolve este objeto, para encadear chamadas.
     *
     * @param emv o novo valor de {@code emv}
     * @return este objeto
     */
    public BolepixResultPaymentPix emv(String emv) {
        this.emv = emv;
        return this;
    }

    /**
     * Devolve o campo {@code amount}.
     *
     * @return o valor de {@code amount}, ou {@code null} se ausente
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Define o campo {@code amount}.
     *
     * @param amount o novo valor de {@code amount}
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Define o campo {@code amount} e devolve este objeto, para encadear chamadas.
     *
     * @param amount o novo valor de {@code amount}
     * @return este objeto
     */
    public BolepixResultPaymentPix amount(BigDecimal amount) {
        this.amount = amount;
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
        BolepixResultPaymentPix other = (BolepixResultPaymentPix) o;
        return Objects.equals(transactionId, other.transactionId)
                && Objects.equals(transactionIdentification, other.transactionIdentification)
                && Objects.equals(status, other.status)
                && Objects.equals(key, other.key)
                && Objects.equals(emv, other.emv)
                && Objects.equals(amount, other.amount);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(transactionId, transactionIdentification, status, key, emv, amount);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentPix{"
                + "transactionId=" + transactionId
                + ", transactionIdentification=" + transactionIdentification
                + ", status=" + status
                + ", key=" + key
                + ", emv=" + emv
                + ", amount=" + amount
                + "}";
    }
}

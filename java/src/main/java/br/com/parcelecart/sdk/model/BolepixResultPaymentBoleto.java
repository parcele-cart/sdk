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
 * Objeto {@code boleto} de {@link BolepixResultPayment}.
 *
 * <p>Gerado a partir de {@code BolepixResult.payment.boleto} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentBoleto {

    @JsonProperty("transactionId")
    private String transactionId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("bankEmissor")
    private String bankEmissor;

    @JsonProperty("bankLine")
    private String bankLine;

    @JsonProperty("bankNumber")
    private String bankNumber;

    @JsonProperty("bankAgency")
    private String bankAgency;

    @JsonProperty("bankAccount")
    private String bankAccount;

    @JsonProperty("barCode")
    private String barCode;

    @JsonProperty("bankAssignor")
    private String bankAssignor;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("boletoInstructions")
    private List<String> boletoInstructions;

    /**
     * Cria um {@code BolepixResultPaymentBoleto} vazio; preencha com os setters.
     */
    public BolepixResultPaymentBoleto() {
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
    public BolepixResultPaymentBoleto transactionId(String transactionId) {
        this.transactionId = transactionId;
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
    public BolepixResultPaymentBoleto status(String status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code bankEmissor}.
     *
     * @return o valor de {@code bankEmissor}, ou {@code null} se ausente
     */
    public String getBankEmissor() {
        return bankEmissor;
    }

    /**
     * Define o campo {@code bankEmissor}.
     *
     * @param bankEmissor o novo valor de {@code bankEmissor}
     */
    public void setBankEmissor(String bankEmissor) {
        this.bankEmissor = bankEmissor;
    }

    /**
     * Define o campo {@code bankEmissor} e devolve este objeto, para encadear chamadas.
     *
     * @param bankEmissor o novo valor de {@code bankEmissor}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto bankEmissor(String bankEmissor) {
        this.bankEmissor = bankEmissor;
        return this;
    }

    /**
     * Devolve o campo {@code bankLine}: linha digitável.
     *
     * @return o valor de {@code bankLine}, ou {@code null} se ausente
     */
    public String getBankLine() {
        return bankLine;
    }

    /**
     * Define o campo {@code bankLine}: linha digitável.
     *
     * @param bankLine o novo valor de {@code bankLine}
     */
    public void setBankLine(String bankLine) {
        this.bankLine = bankLine;
    }

    /**
     * Define o campo {@code bankLine} e devolve este objeto, para encadear chamadas.
     *
     * @param bankLine o novo valor de {@code bankLine}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto bankLine(String bankLine) {
        this.bankLine = bankLine;
        return this;
    }

    /**
     * Devolve o campo {@code bankNumber}.
     *
     * @return o valor de {@code bankNumber}, ou {@code null} se ausente
     */
    public String getBankNumber() {
        return bankNumber;
    }

    /**
     * Define o campo {@code bankNumber}.
     *
     * @param bankNumber o novo valor de {@code bankNumber}
     */
    public void setBankNumber(String bankNumber) {
        this.bankNumber = bankNumber;
    }

    /**
     * Define o campo {@code bankNumber} e devolve este objeto, para encadear chamadas.
     *
     * @param bankNumber o novo valor de {@code bankNumber}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto bankNumber(String bankNumber) {
        this.bankNumber = bankNumber;
        return this;
    }

    /**
     * Devolve o campo {@code bankAgency}.
     *
     * @return o valor de {@code bankAgency}, ou {@code null} se ausente
     */
    public String getBankAgency() {
        return bankAgency;
    }

    /**
     * Define o campo {@code bankAgency}.
     *
     * @param bankAgency o novo valor de {@code bankAgency}
     */
    public void setBankAgency(String bankAgency) {
        this.bankAgency = bankAgency;
    }

    /**
     * Define o campo {@code bankAgency} e devolve este objeto, para encadear chamadas.
     *
     * @param bankAgency o novo valor de {@code bankAgency}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto bankAgency(String bankAgency) {
        this.bankAgency = bankAgency;
        return this;
    }

    /**
     * Devolve o campo {@code bankAccount}.
     *
     * @return o valor de {@code bankAccount}, ou {@code null} se ausente
     */
    public String getBankAccount() {
        return bankAccount;
    }

    /**
     * Define o campo {@code bankAccount}.
     *
     * @param bankAccount o novo valor de {@code bankAccount}
     */
    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    /**
     * Define o campo {@code bankAccount} e devolve este objeto, para encadear chamadas.
     *
     * @param bankAccount o novo valor de {@code bankAccount}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto bankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
        return this;
    }

    /**
     * Devolve o campo {@code barCode}: código de barras.
     *
     * @return o valor de {@code barCode}, ou {@code null} se ausente
     */
    public String getBarCode() {
        return barCode;
    }

    /**
     * Define o campo {@code barCode}: código de barras.
     *
     * @param barCode o novo valor de {@code barCode}
     */
    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    /**
     * Define o campo {@code barCode} e devolve este objeto, para encadear chamadas.
     *
     * @param barCode o novo valor de {@code barCode}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto barCode(String barCode) {
        this.barCode = barCode;
        return this;
    }

    /**
     * Devolve o campo {@code bankAssignor}.
     *
     * @return o valor de {@code bankAssignor}, ou {@code null} se ausente
     */
    public String getBankAssignor() {
        return bankAssignor;
    }

    /**
     * Define o campo {@code bankAssignor}.
     *
     * @param bankAssignor o novo valor de {@code bankAssignor}
     */
    public void setBankAssignor(String bankAssignor) {
        this.bankAssignor = bankAssignor;
    }

    /**
     * Define o campo {@code bankAssignor} e devolve este objeto, para encadear chamadas.
     *
     * @param bankAssignor o novo valor de {@code bankAssignor}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto bankAssignor(String bankAssignor) {
        this.bankAssignor = bankAssignor;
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
    public BolepixResultPaymentBoleto amount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    /**
     * Devolve o campo {@code boletoInstructions}.
     *
     * @return o valor de {@code boletoInstructions}, ou {@code null} se ausente
     */
    public List<String> getBoletoInstructions() {
        return boletoInstructions;
    }

    /**
     * Define o campo {@code boletoInstructions}.
     *
     * @param boletoInstructions o novo valor de {@code boletoInstructions}
     */
    public void setBoletoInstructions(List<String> boletoInstructions) {
        this.boletoInstructions = boletoInstructions;
    }

    /**
     * Define o campo {@code boletoInstructions} e devolve este objeto, para encadear chamadas.
     *
     * @param boletoInstructions o novo valor de {@code boletoInstructions}
     * @return este objeto
     */
    public BolepixResultPaymentBoleto boletoInstructions(List<String> boletoInstructions) {
        this.boletoInstructions = boletoInstructions;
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
        BolepixResultPaymentBoleto other = (BolepixResultPaymentBoleto) o;
        return Objects.equals(transactionId, other.transactionId)
                && Objects.equals(status, other.status)
                && Objects.equals(bankEmissor, other.bankEmissor)
                && Objects.equals(bankLine, other.bankLine)
                && Objects.equals(bankNumber, other.bankNumber)
                && Objects.equals(bankAgency, other.bankAgency)
                && Objects.equals(bankAccount, other.bankAccount)
                && Objects.equals(barCode, other.barCode)
                && Objects.equals(bankAssignor, other.bankAssignor)
                && Objects.equals(amount, other.amount)
                && Objects.equals(boletoInstructions, other.boletoInstructions);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(transactionId, status, bankEmissor, bankLine, bankNumber, bankAgency, bankAccount, barCode, bankAssignor, amount, boletoInstructions);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentBoleto{"
                + "transactionId=" + transactionId
                + ", status=" + status
                + ", bankEmissor=" + bankEmissor
                + ", bankLine=" + bankLine
                + ", bankNumber=" + bankNumber
                + ", bankAgency=" + bankAgency
                + ", bankAccount=" + bankAccount
                + ", barCode=" + barCode
                + ", bankAssignor=" + bankAssignor
                + ", amount=" + amount
                + ", boletoInstructions=" + boletoInstructions
                + "}";
    }
}

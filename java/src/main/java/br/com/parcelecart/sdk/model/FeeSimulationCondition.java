// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Modelo {@code FeeSimulationCondition} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code FeeSimulationCondition} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FeeSimulationCondition {

    @JsonProperty("installment_amount")
    private BigDecimal installment_amount;

    @JsonProperty("original_amount")
    private BigDecimal original_amount;

    @JsonProperty("installment")
    private Integer installment;

    @JsonProperty("total_amount")
    private BigDecimal total_amount;

    @JsonProperty("total_effective_cost")
    private BigDecimal total_effective_cost;

    /**
     * Cria um {@code FeeSimulationCondition} vazio; preencha com os setters.
     */
    public FeeSimulationCondition() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code installment_amount}: valor de cada parcela.
     *
     * @return o valor de {@code installment_amount}, ou {@code null} se ausente
     */
    public BigDecimal getInstallment_amount() {
        return installment_amount;
    }

    /**
     * Define o campo {@code installment_amount}: valor de cada parcela.
     *
     * @param installment_amount o novo valor de {@code installment_amount}
     */
    public void setInstallment_amount(BigDecimal installment_amount) {
        this.installment_amount = installment_amount;
    }

    /**
     * Define o campo {@code installment_amount} e devolve este objeto, para encadear chamadas.
     *
     * @param installment_amount o novo valor de {@code installment_amount}
     * @return este objeto
     */
    public FeeSimulationCondition installment_amount(BigDecimal installment_amount) {
        this.installment_amount = installment_amount;
        return this;
    }

    /**
     * Devolve o campo {@code original_amount}: valor original informado.
     *
     * @return o valor de {@code original_amount}, ou {@code null} se ausente
     */
    public BigDecimal getOriginal_amount() {
        return original_amount;
    }

    /**
     * Define o campo {@code original_amount}: valor original informado.
     *
     * @param original_amount o novo valor de {@code original_amount}
     */
    public void setOriginal_amount(BigDecimal original_amount) {
        this.original_amount = original_amount;
    }

    /**
     * Define o campo {@code original_amount} e devolve este objeto, para encadear chamadas.
     *
     * @param original_amount o novo valor de {@code original_amount}
     * @return este objeto
     */
    public FeeSimulationCondition original_amount(BigDecimal original_amount) {
        this.original_amount = original_amount;
        return this;
    }

    /**
     * Devolve o campo {@code installment}: número de parcelas da condição.
     *
     * @return o valor de {@code installment}, ou {@code null} se ausente
     */
    public Integer getInstallment() {
        return installment;
    }

    /**
     * Define o campo {@code installment}: número de parcelas da condição.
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
    public FeeSimulationCondition installment(Integer installment) {
        this.installment = installment;
        return this;
    }

    /**
     * Devolve o campo {@code total_amount}: valor total da transação com taxas.
     *
     * @return o valor de {@code total_amount}, ou {@code null} se ausente
     */
    public BigDecimal getTotal_amount() {
        return total_amount;
    }

    /**
     * Define o campo {@code total_amount}: valor total da transação com taxas.
     *
     * @param total_amount o novo valor de {@code total_amount}
     */
    public void setTotal_amount(BigDecimal total_amount) {
        this.total_amount = total_amount;
    }

    /**
     * Define o campo {@code total_amount} e devolve este objeto, para encadear chamadas.
     *
     * @param total_amount o novo valor de {@code total_amount}
     * @return este objeto
     */
    public FeeSimulationCondition total_amount(BigDecimal total_amount) {
        this.total_amount = total_amount;
        return this;
    }

    /**
     * Devolve o campo {@code total_effective_cost}: custo Efetivo Total (CET) da condição.
     *
     * @return o valor de {@code total_effective_cost}, ou {@code null} se ausente
     */
    public BigDecimal getTotal_effective_cost() {
        return total_effective_cost;
    }

    /**
     * Define o campo {@code total_effective_cost}: custo Efetivo Total (CET) da condição.
     *
     * @param total_effective_cost o novo valor de {@code total_effective_cost}
     */
    public void setTotal_effective_cost(BigDecimal total_effective_cost) {
        this.total_effective_cost = total_effective_cost;
    }

    /**
     * Define o campo {@code total_effective_cost} e devolve este objeto, para encadear chamadas.
     *
     * @param total_effective_cost o novo valor de {@code total_effective_cost}
     * @return este objeto
     */
    public FeeSimulationCondition total_effective_cost(BigDecimal total_effective_cost) {
        this.total_effective_cost = total_effective_cost;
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
        FeeSimulationCondition other = (FeeSimulationCondition) o;
        return Objects.equals(installment_amount, other.installment_amount)
                && Objects.equals(original_amount, other.original_amount)
                && Objects.equals(installment, other.installment)
                && Objects.equals(total_amount, other.total_amount)
                && Objects.equals(total_effective_cost, other.total_effective_cost);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(installment_amount, original_amount, installment, total_amount, total_effective_cost);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "FeeSimulationCondition{"
                + "installment_amount=" + installment_amount
                + ", original_amount=" + original_amount
                + ", installment=" + installment
                + ", total_amount=" + total_amount
                + ", total_effective_cost=" + total_effective_cost
                + "}";
    }
}

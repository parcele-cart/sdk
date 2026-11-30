// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code FeeSimulationResult} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code FeeSimulationResult} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FeeSimulationResult {

    @JsonProperty("CREDIT_CARD")
    private List<FeeSimulationCondition> CREDIT_CARD;

    @JsonProperty("DEBIT")
    private FeeSimulationCondition DEBIT;

    @JsonProperty("PIX")
    private FeeSimulationCondition PIX;

    /**
     * Cria um {@code FeeSimulationResult} vazio; preencha com os setters.
     */
    public FeeSimulationResult() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code CREDIT_CARD}: condições de crédito, de 1 até o máximo de parcelas permitido.
     *
     * @return o valor de {@code CREDIT_CARD}, ou {@code null} se ausente
     */
    public List<FeeSimulationCondition> getCREDIT_CARD() {
        return CREDIT_CARD;
    }

    /**
     * Define o campo {@code CREDIT_CARD}: condições de crédito, de 1 até o máximo de parcelas permitido.
     *
     * @param CREDIT_CARD o novo valor de {@code CREDIT_CARD}
     */
    public void setCREDIT_CARD(List<FeeSimulationCondition> CREDIT_CARD) {
        this.CREDIT_CARD = CREDIT_CARD;
    }

    /**
     * Define o campo {@code CREDIT_CARD} e devolve este objeto, para encadear chamadas.
     *
     * @param CREDIT_CARD o novo valor de {@code CREDIT_CARD}
     * @return este objeto
     */
    public FeeSimulationResult CREDIT_CARD(List<FeeSimulationCondition> CREDIT_CARD) {
        this.CREDIT_CARD = CREDIT_CARD;
        return this;
    }

    /**
     * Devolve o campo {@code DEBIT}.
     *
     * @return o valor de {@code DEBIT}, ou {@code null} se ausente
     */
    public FeeSimulationCondition getDEBIT() {
        return DEBIT;
    }

    /**
     * Define o campo {@code DEBIT}.
     *
     * @param DEBIT o novo valor de {@code DEBIT}
     */
    public void setDEBIT(FeeSimulationCondition DEBIT) {
        this.DEBIT = DEBIT;
    }

    /**
     * Define o campo {@code DEBIT} e devolve este objeto, para encadear chamadas.
     *
     * @param DEBIT o novo valor de {@code DEBIT}
     * @return este objeto
     */
    public FeeSimulationResult DEBIT(FeeSimulationCondition DEBIT) {
        this.DEBIT = DEBIT;
        return this;
    }

    /**
     * Devolve o campo {@code PIX}.
     *
     * @return o valor de {@code PIX}, ou {@code null} se ausente
     */
    public FeeSimulationCondition getPIX() {
        return PIX;
    }

    /**
     * Define o campo {@code PIX}.
     *
     * @param PIX o novo valor de {@code PIX}
     */
    public void setPIX(FeeSimulationCondition PIX) {
        this.PIX = PIX;
    }

    /**
     * Define o campo {@code PIX} e devolve este objeto, para encadear chamadas.
     *
     * @param PIX o novo valor de {@code PIX}
     * @return este objeto
     */
    public FeeSimulationResult PIX(FeeSimulationCondition PIX) {
        this.PIX = PIX;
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
        FeeSimulationResult other = (FeeSimulationResult) o;
        return Objects.equals(CREDIT_CARD, other.CREDIT_CARD)
                && Objects.equals(DEBIT, other.DEBIT)
                && Objects.equals(PIX, other.PIX);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(CREDIT_CARD, DEBIT, PIX);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "FeeSimulationResult{"
                + "CREDIT_CARD=" + CREDIT_CARD
                + ", DEBIT=" + DEBIT
                + ", PIX=" + PIX
                + "}";
    }
}

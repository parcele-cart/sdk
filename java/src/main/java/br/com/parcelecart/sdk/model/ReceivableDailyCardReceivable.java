// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Item da lista {@code cardReceivables} de {@link ReceivableDaily}.
 *
 * <p>Gerado a partir de {@code ReceivableDaily.cardReceivables[]} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceivableDailyCardReceivable {

    @JsonProperty("creditValue")
    private String creditValue;

    @JsonProperty("debitValue")
    private String debitValue;

    @JsonProperty("brand")
    private String brand;

    /**
     * Cria um {@code ReceivableDailyCardReceivable} vazio; preencha com os setters.
     */
    public ReceivableDailyCardReceivable() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code creditValue}: valor de crédito a receber, formatado em reais.
     *
     * @return o valor de {@code creditValue}, ou {@code null} se ausente
     */
    public String getCreditValue() {
        return creditValue;
    }

    /**
     * Define o campo {@code creditValue}: valor de crédito a receber, formatado em reais.
     *
     * @param creditValue o novo valor de {@code creditValue}
     */
    public void setCreditValue(String creditValue) {
        this.creditValue = creditValue;
    }

    /**
     * Define o campo {@code creditValue} e devolve este objeto, para encadear chamadas.
     *
     * @param creditValue o novo valor de {@code creditValue}
     * @return este objeto
     */
    public ReceivableDailyCardReceivable creditValue(String creditValue) {
        this.creditValue = creditValue;
        return this;
    }

    /**
     * Devolve o campo {@code debitValue}: valor de débito a receber, formatado em reais.
     *
     * @return o valor de {@code debitValue}, ou {@code null} se ausente
     */
    public String getDebitValue() {
        return debitValue;
    }

    /**
     * Define o campo {@code debitValue}: valor de débito a receber, formatado em reais.
     *
     * @param debitValue o novo valor de {@code debitValue}
     */
    public void setDebitValue(String debitValue) {
        this.debitValue = debitValue;
    }

    /**
     * Define o campo {@code debitValue} e devolve este objeto, para encadear chamadas.
     *
     * @param debitValue o novo valor de {@code debitValue}
     * @return este objeto
     */
    public ReceivableDailyCardReceivable debitValue(String debitValue) {
        this.debitValue = debitValue;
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
    public ReceivableDailyCardReceivable brand(String brand) {
        this.brand = brand;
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
        ReceivableDailyCardReceivable other = (ReceivableDailyCardReceivable) o;
        return Objects.equals(creditValue, other.creditValue)
                && Objects.equals(debitValue, other.debitValue)
                && Objects.equals(brand, other.brand);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(creditValue, debitValue, brand);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceivableDailyCardReceivable{"
                + "creditValue=" + creditValue
                + ", debitValue=" + debitValue
                + ", brand=" + brand
                + "}";
    }
}

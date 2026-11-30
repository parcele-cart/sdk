// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Item da lista {@code ReceivableMonthly}, que a API devolve como array no topo. Um item por dia do mês.
 *
 * <p>Gerado a partir de {@code ReceivableMonthly[]} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceivableMonthlyItem {

    @JsonProperty("day")
    private String day;

    @JsonProperty("value")
    private String value;

    /**
     * Cria um {@code ReceivableMonthlyItem} vazio; preencha com os setters.
     */
    public ReceivableMonthlyItem() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code day}: data do dia.
     *
     * @return o valor de {@code day}, ou {@code null} se ausente
     */
    public String getDay() {
        return day;
    }

    /**
     * Define o campo {@code day}: data do dia.
     *
     * @param day o novo valor de {@code day}
     */
    public void setDay(String day) {
        this.day = day;
    }

    /**
     * Define o campo {@code day} e devolve este objeto, para encadear chamadas.
     *
     * @param day o novo valor de {@code day}
     * @return este objeto
     */
    public ReceivableMonthlyItem day(String day) {
        this.day = day;
        return this;
    }

    /**
     * Devolve o campo {@code value}: valor a receber no dia, formatado em reais.
     *
     * @return o valor de {@code value}, ou {@code null} se ausente
     */
    public String getValue() {
        return value;
    }

    /**
     * Define o campo {@code value}: valor a receber no dia, formatado em reais.
     *
     * @param value o novo valor de {@code value}
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Define o campo {@code value} e devolve este objeto, para encadear chamadas.
     *
     * @param value o novo valor de {@code value}
     * @return este objeto
     */
    public ReceivableMonthlyItem value(String value) {
        this.value = value;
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
        ReceivableMonthlyItem other = (ReceivableMonthlyItem) o;
        return Objects.equals(day, other.day)
                && Objects.equals(value, other.value);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(day, value);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceivableMonthlyItem{"
                + "day=" + day
                + ", value=" + value
                + "}";
    }
}

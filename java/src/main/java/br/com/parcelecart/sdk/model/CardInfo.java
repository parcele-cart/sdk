// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Dados do cartão de crédito.
 *
 * <p>Gerado a partir de {@code CardInfo} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class CardInfo {

    @JsonProperty("number")
    private String number;

    @JsonProperty("holderName")
    private String holderName;

    @JsonProperty("month")
    private Integer month;

    @JsonProperty("year")
    private Integer year;

    @JsonProperty("cvv")
    private String cvv;

    /**
     * Cria um {@code CardInfo} vazio; preencha com os setters.
     */
    public CardInfo() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code number}: número do cartão (apenas números).
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code number}, ou {@code null} se ausente
     */
    public String getNumber() {
        return number;
    }

    /**
     * Define o campo {@code number}: número do cartão (apenas números).
     *
     * <p>Obrigatório na requisição.
     *
     * @param number o novo valor de {@code number}
     */
    public void setNumber(String number) {
        this.number = number;
    }

    /**
     * Define o campo {@code number} e devolve este objeto, para encadear chamadas.
     *
     * @param number o novo valor de {@code number}
     * @return este objeto
     */
    public CardInfo number(String number) {
        this.number = number;
        return this;
    }

    /**
     * Devolve o campo {@code holderName}: nome impresso no cartão.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code holderName}, ou {@code null} se ausente
     */
    public String getHolderName() {
        return holderName;
    }

    /**
     * Define o campo {@code holderName}: nome impresso no cartão.
     *
     * <p>Obrigatório na requisição.
     *
     * @param holderName o novo valor de {@code holderName}
     */
    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    /**
     * Define o campo {@code holderName} e devolve este objeto, para encadear chamadas.
     *
     * @param holderName o novo valor de {@code holderName}
     * @return este objeto
     */
    public CardInfo holderName(String holderName) {
        this.holderName = holderName;
        return this;
    }

    /**
     * Devolve o campo {@code month}: mês de validade (MM).
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code month}, ou {@code null} se ausente
     */
    public Integer getMonth() {
        return month;
    }

    /**
     * Define o campo {@code month}: mês de validade (MM).
     *
     * <p>Obrigatório na requisição.
     *
     * @param month o novo valor de {@code month}
     */
    public void setMonth(Integer month) {
        this.month = month;
    }

    /**
     * Define o campo {@code month} e devolve este objeto, para encadear chamadas.
     *
     * @param month o novo valor de {@code month}
     * @return este objeto
     */
    public CardInfo month(Integer month) {
        this.month = month;
        return this;
    }

    /**
     * Devolve o campo {@code year}: ano de validade (AAAA).
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code year}, ou {@code null} se ausente
     */
    public Integer getYear() {
        return year;
    }

    /**
     * Define o campo {@code year}: ano de validade (AAAA).
     *
     * <p>Obrigatório na requisição.
     *
     * @param year o novo valor de {@code year}
     */
    public void setYear(Integer year) {
        this.year = year;
    }

    /**
     * Define o campo {@code year} e devolve este objeto, para encadear chamadas.
     *
     * @param year o novo valor de {@code year}
     * @return este objeto
     */
    public CardInfo year(Integer year) {
        this.year = year;
        return this;
    }

    /**
     * Devolve o campo {@code cvv}: código de segurança.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code cvv}, ou {@code null} se ausente
     */
    public String getCvv() {
        return cvv;
    }

    /**
     * Define o campo {@code cvv}: código de segurança.
     *
     * <p>Obrigatório na requisição.
     *
     * @param cvv o novo valor de {@code cvv}
     */
    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    /**
     * Define o campo {@code cvv} e devolve este objeto, para encadear chamadas.
     *
     * @param cvv o novo valor de {@code cvv}
     * @return este objeto
     */
    public CardInfo cvv(String cvv) {
        this.cvv = cvv;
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
        CardInfo other = (CardInfo) o;
        return Objects.equals(number, other.number)
                && Objects.equals(holderName, other.holderName)
                && Objects.equals(month, other.month)
                && Objects.equals(year, other.year)
                && Objects.equals(cvv, other.cvv);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(number, holderName, month, year, cvv);
    }

    /**
     * Representação em texto para depuração. Dados sensíveis aparecem como {@code ***}.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "CardInfo{"
                + "number=" + (number == null ? "null" : "***")
                + ", holderName=" + (holderName == null ? "null" : "***")
                + ", month=" + (month == null ? "null" : "***")
                + ", year=" + (year == null ? "null" : "***")
                + ", cvv=" + (cvv == null ? "null" : "***")
                + "}";
    }
}

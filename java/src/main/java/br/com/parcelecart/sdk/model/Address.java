// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Endereço do pagador. Se enviado, todos os campos são obrigatórios.
 *
 * <p>Gerado a partir de {@code Address} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class Address {

    @JsonProperty("postalCode")
    private String postalCode;

    @JsonProperty("street")
    private String street;

    @JsonProperty("number")
    private String number;

    @JsonProperty("complement")
    private String complement;

    @JsonProperty("neighborhood")
    private String neighborhood;

    @JsonProperty("city")
    private String city;

    @JsonProperty("state")
    private String state;

    /**
     * Cria um {@code Address} vazio; preencha com os setters.
     */
    public Address() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code postalCode}: CEP (apenas números).
     *
     * @return o valor de {@code postalCode}, ou {@code null} se ausente
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Define o campo {@code postalCode}: CEP (apenas números).
     *
     * @param postalCode o novo valor de {@code postalCode}
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    /**
     * Define o campo {@code postalCode} e devolve este objeto, para encadear chamadas.
     *
     * @param postalCode o novo valor de {@code postalCode}
     * @return este objeto
     */
    public Address postalCode(String postalCode) {
        this.postalCode = postalCode;
        return this;
    }

    /**
     * Devolve o campo {@code street}: logradouro.
     *
     * @return o valor de {@code street}, ou {@code null} se ausente
     */
    public String getStreet() {
        return street;
    }

    /**
     * Define o campo {@code street}: logradouro.
     *
     * @param street o novo valor de {@code street}
     */
    public void setStreet(String street) {
        this.street = street;
    }

    /**
     * Define o campo {@code street} e devolve este objeto, para encadear chamadas.
     *
     * @param street o novo valor de {@code street}
     * @return este objeto
     */
    public Address street(String street) {
        this.street = street;
        return this;
    }

    /**
     * Devolve o campo {@code number}: número.
     *
     * @return o valor de {@code number}, ou {@code null} se ausente
     */
    public String getNumber() {
        return number;
    }

    /**
     * Define o campo {@code number}: número.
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
    public Address number(String number) {
        this.number = number;
        return this;
    }

    /**
     * Devolve o campo {@code complement}: complemento.
     *
     * @return o valor de {@code complement}, ou {@code null} se ausente
     */
    public String getComplement() {
        return complement;
    }

    /**
     * Define o campo {@code complement}: complemento.
     *
     * @param complement o novo valor de {@code complement}
     */
    public void setComplement(String complement) {
        this.complement = complement;
    }

    /**
     * Define o campo {@code complement} e devolve este objeto, para encadear chamadas.
     *
     * @param complement o novo valor de {@code complement}
     * @return este objeto
     */
    public Address complement(String complement) {
        this.complement = complement;
        return this;
    }

    /**
     * Devolve o campo {@code neighborhood}: bairro.
     *
     * @return o valor de {@code neighborhood}, ou {@code null} se ausente
     */
    public String getNeighborhood() {
        return neighborhood;
    }

    /**
     * Define o campo {@code neighborhood}: bairro.
     *
     * @param neighborhood o novo valor de {@code neighborhood}
     */
    public void setNeighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
    }

    /**
     * Define o campo {@code neighborhood} e devolve este objeto, para encadear chamadas.
     *
     * @param neighborhood o novo valor de {@code neighborhood}
     * @return este objeto
     */
    public Address neighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
        return this;
    }

    /**
     * Devolve o campo {@code city}: cidade.
     *
     * @return o valor de {@code city}, ou {@code null} se ausente
     */
    public String getCity() {
        return city;
    }

    /**
     * Define o campo {@code city}: cidade.
     *
     * @param city o novo valor de {@code city}
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Define o campo {@code city} e devolve este objeto, para encadear chamadas.
     *
     * @param city o novo valor de {@code city}
     * @return este objeto
     */
    public Address city(String city) {
        this.city = city;
        return this;
    }

    /**
     * Devolve o campo {@code state}: UF.
     *
     * @return o valor de {@code state}, ou {@code null} se ausente
     */
    public String getState() {
        return state;
    }

    /**
     * Define o campo {@code state}: UF.
     *
     * @param state o novo valor de {@code state}
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Define o campo {@code state} e devolve este objeto, para encadear chamadas.
     *
     * @param state o novo valor de {@code state}
     * @return este objeto
     */
    public Address state(String state) {
        this.state = state;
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
        Address other = (Address) o;
        return Objects.equals(postalCode, other.postalCode)
                && Objects.equals(street, other.street)
                && Objects.equals(number, other.number)
                && Objects.equals(complement, other.complement)
                && Objects.equals(neighborhood, other.neighborhood)
                && Objects.equals(city, other.city)
                && Objects.equals(state, other.state);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(postalCode, street, number, complement, neighborhood, city, state);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "Address{"
                + "postalCode=" + postalCode
                + ", street=" + street
                + ", number=" + number
                + ", complement=" + complement
                + ", neighborhood=" + neighborhood
                + ", city=" + city
                + ", state=" + state
                + "}";
    }
}

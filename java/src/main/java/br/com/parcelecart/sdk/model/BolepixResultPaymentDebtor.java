// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code debtor} de {@link BolepixResultPayment}.
 *
 * <p>Gerado a partir de {@code BolepixResult.payment.debtor} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentDebtor {

    @JsonProperty("postalCode")
    private String postalCode;

    @JsonProperty("name")
    private String name;

    @JsonProperty("document")
    private String document;

    @JsonProperty("publicArea")
    private String publicArea;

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
     * Cria um {@code BolepixResultPaymentDebtor} vazio; preencha com os setters.
     */
    public BolepixResultPaymentDebtor() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code postalCode}.
     *
     * @return o valor de {@code postalCode}, ou {@code null} se ausente
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Define o campo {@code postalCode}.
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
    public BolepixResultPaymentDebtor postalCode(String postalCode) {
        this.postalCode = postalCode;
        return this;
    }

    /**
     * Devolve o campo {@code name}.
     *
     * @return o valor de {@code name}, ou {@code null} se ausente
     */
    public String getName() {
        return name;
    }

    /**
     * Define o campo {@code name}.
     *
     * @param name o novo valor de {@code name}
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Define o campo {@code name} e devolve este objeto, para encadear chamadas.
     *
     * @param name o novo valor de {@code name}
     * @return este objeto
     */
    public BolepixResultPaymentDebtor name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Devolve o campo {@code document}.
     *
     * @return o valor de {@code document}, ou {@code null} se ausente
     */
    public String getDocument() {
        return document;
    }

    /**
     * Define o campo {@code document}.
     *
     * @param document o novo valor de {@code document}
     */
    public void setDocument(String document) {
        this.document = document;
    }

    /**
     * Define o campo {@code document} e devolve este objeto, para encadear chamadas.
     *
     * @param document o novo valor de {@code document}
     * @return este objeto
     */
    public BolepixResultPaymentDebtor document(String document) {
        this.document = document;
        return this;
    }

    /**
     * Devolve o campo {@code publicArea}.
     *
     * @return o valor de {@code publicArea}, ou {@code null} se ausente
     */
    public String getPublicArea() {
        return publicArea;
    }

    /**
     * Define o campo {@code publicArea}.
     *
     * @param publicArea o novo valor de {@code publicArea}
     */
    public void setPublicArea(String publicArea) {
        this.publicArea = publicArea;
    }

    /**
     * Define o campo {@code publicArea} e devolve este objeto, para encadear chamadas.
     *
     * @param publicArea o novo valor de {@code publicArea}
     * @return este objeto
     */
    public BolepixResultPaymentDebtor publicArea(String publicArea) {
        this.publicArea = publicArea;
        return this;
    }

    /**
     * Devolve o campo {@code number}.
     *
     * @return o valor de {@code number}, ou {@code null} se ausente
     */
    public String getNumber() {
        return number;
    }

    /**
     * Define o campo {@code number}.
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
    public BolepixResultPaymentDebtor number(String number) {
        this.number = number;
        return this;
    }

    /**
     * Devolve o campo {@code complement}.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code complement}, ou {@code null} se ausente
     */
    public String getComplement() {
        return complement;
    }

    /**
     * Define o campo {@code complement}.
     *
     * <p>A API pode devolver {@code null} neste campo.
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
    public BolepixResultPaymentDebtor complement(String complement) {
        this.complement = complement;
        return this;
    }

    /**
     * Devolve o campo {@code neighborhood}.
     *
     * @return o valor de {@code neighborhood}, ou {@code null} se ausente
     */
    public String getNeighborhood() {
        return neighborhood;
    }

    /**
     * Define o campo {@code neighborhood}.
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
    public BolepixResultPaymentDebtor neighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
        return this;
    }

    /**
     * Devolve o campo {@code city}.
     *
     * @return o valor de {@code city}, ou {@code null} se ausente
     */
    public String getCity() {
        return city;
    }

    /**
     * Define o campo {@code city}.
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
    public BolepixResultPaymentDebtor city(String city) {
        this.city = city;
        return this;
    }

    /**
     * Devolve o campo {@code state}.
     *
     * @return o valor de {@code state}, ou {@code null} se ausente
     */
    public String getState() {
        return state;
    }

    /**
     * Define o campo {@code state}.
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
    public BolepixResultPaymentDebtor state(String state) {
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
        BolepixResultPaymentDebtor other = (BolepixResultPaymentDebtor) o;
        return Objects.equals(postalCode, other.postalCode)
                && Objects.equals(name, other.name)
                && Objects.equals(document, other.document)
                && Objects.equals(publicArea, other.publicArea)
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
        return Objects.hash(postalCode, name, document, publicArea, number, complement, neighborhood, city, state);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentDebtor{"
                + "postalCode=" + postalCode
                + ", name=" + name
                + ", document=" + document
                + ", publicArea=" + publicArea
                + ", number=" + number
                + ", complement=" + complement
                + ", neighborhood=" + neighborhood
                + ", city=" + city
                + ", state=" + state
                + "}";
    }
}

// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code receiver} de {@link BolepixResultPayment}.
 *
 * <p>Gerado a partir de {@code BolepixResult.payment.receiver} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentReceiver {

    @JsonProperty("account")
    private String account;

    @JsonProperty("document")
    private String document;

    @JsonProperty("name")
    private String name;

    @JsonProperty("postalCode")
    private String postalCode;

    @JsonProperty("publicArea")
    private String publicArea;

    @JsonProperty("city")
    private String city;

    @JsonProperty("state")
    private String state;

    /**
     * Cria um {@code BolepixResultPaymentReceiver} vazio; preencha com os setters.
     */
    public BolepixResultPaymentReceiver() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code account}.
     *
     * @return o valor de {@code account}, ou {@code null} se ausente
     */
    public String getAccount() {
        return account;
    }

    /**
     * Define o campo {@code account}.
     *
     * @param account o novo valor de {@code account}
     */
    public void setAccount(String account) {
        this.account = account;
    }

    /**
     * Define o campo {@code account} e devolve este objeto, para encadear chamadas.
     *
     * @param account o novo valor de {@code account}
     * @return este objeto
     */
    public BolepixResultPaymentReceiver account(String account) {
        this.account = account;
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
    public BolepixResultPaymentReceiver document(String document) {
        this.document = document;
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
    public BolepixResultPaymentReceiver name(String name) {
        this.name = name;
        return this;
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
    public BolepixResultPaymentReceiver postalCode(String postalCode) {
        this.postalCode = postalCode;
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
    public BolepixResultPaymentReceiver publicArea(String publicArea) {
        this.publicArea = publicArea;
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
    public BolepixResultPaymentReceiver city(String city) {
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
    public BolepixResultPaymentReceiver state(String state) {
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
        BolepixResultPaymentReceiver other = (BolepixResultPaymentReceiver) o;
        return Objects.equals(account, other.account)
                && Objects.equals(document, other.document)
                && Objects.equals(name, other.name)
                && Objects.equals(postalCode, other.postalCode)
                && Objects.equals(publicArea, other.publicArea)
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
        return Objects.hash(account, document, name, postalCode, publicArea, city, state);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentReceiver{"
                + "account=" + account
                + ", document=" + document
                + ", name=" + name
                + ", postalCode=" + postalCode
                + ", publicArea=" + publicArea
                + ", city=" + city
                + ", state=" + state
                + "}";
    }
}

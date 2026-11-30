// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Dados do pagador.
 *
 * <p>Gerado a partir de {@code Customer} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class Customer {

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("document")
    private String document;

    @JsonProperty("ip")
    private String ip;

    @JsonProperty("address")
    private Address address;

    /**
     * Cria um {@code Customer} vazio; preencha com os setters.
     */
    public Customer() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code name}: nome completo do pagador.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code name}, ou {@code null} se ausente
     */
    public String getName() {
        return name;
    }

    /**
     * Define o campo {@code name}: nome completo do pagador.
     *
     * <p>Obrigatório na requisição.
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
    public Customer name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Devolve o campo {@code email}: E-mail do pagador.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code email}, ou {@code null} se ausente
     */
    public String getEmail() {
        return email;
    }

    /**
     * Define o campo {@code email}: E-mail do pagador.
     *
     * <p>Obrigatório na requisição.
     *
     * @param email o novo valor de {@code email}
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Define o campo {@code email} e devolve este objeto, para encadear chamadas.
     *
     * @param email o novo valor de {@code email}
     * @return este objeto
     */
    public Customer email(String email) {
        this.email = email;
        return this;
    }

    /**
     * Devolve o campo {@code document}: CPF ou CNPJ do pagador (apenas números).
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code document}, ou {@code null} se ausente
     */
    public String getDocument() {
        return document;
    }

    /**
     * Define o campo {@code document}: CPF ou CNPJ do pagador (apenas números).
     *
     * <p>Obrigatório na requisição.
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
    public Customer document(String document) {
        this.document = document;
        return this;
    }

    /**
     * Devolve o campo {@code ip}: IP de origem da requisição.
     *
     * @return o valor de {@code ip}, ou {@code null} se ausente
     */
    public String getIp() {
        return ip;
    }

    /**
     * Define o campo {@code ip}: IP de origem da requisição.
     *
     * @param ip o novo valor de {@code ip}
     */
    public void setIp(String ip) {
        this.ip = ip;
    }

    /**
     * Define o campo {@code ip} e devolve este objeto, para encadear chamadas.
     *
     * @param ip o novo valor de {@code ip}
     * @return este objeto
     */
    public Customer ip(String ip) {
        this.ip = ip;
        return this;
    }

    /**
     * Devolve o campo {@code address}.
     *
     * @return o valor de {@code address}, ou {@code null} se ausente
     */
    public Address getAddress() {
        return address;
    }

    /**
     * Define o campo {@code address}.
     *
     * @param address o novo valor de {@code address}
     */
    public void setAddress(Address address) {
        this.address = address;
    }

    /**
     * Define o campo {@code address} e devolve este objeto, para encadear chamadas.
     *
     * @param address o novo valor de {@code address}
     * @return este objeto
     */
    public Customer address(Address address) {
        this.address = address;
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
        Customer other = (Customer) o;
        return Objects.equals(name, other.name)
                && Objects.equals(email, other.email)
                && Objects.equals(document, other.document)
                && Objects.equals(ip, other.ip)
                && Objects.equals(address, other.address);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, email, document, ip, address);
    }

    /**
     * Representação em texto para depuração. Dados sensíveis aparecem como {@code ***}.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "Customer{"
                + "name=" + name
                + ", email=" + email
                + ", document=" + (document == null ? "null" : "***")
                + ", ip=" + ip
                + ", address=" + address
                + "}";
    }
}

// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code Order} da API ParceleCart: um {@link OrderInput} com {@code id}.
 *
 * <p>Gerado a partir de {@code Order} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class Order extends OrderInput {

    @JsonProperty("id")
    private String id;

    /**
     * Cria um {@code Order} vazio; preencha com os setters.
     */
    public Order() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code id}: identificador interno do pedido.
     *
     * @return o valor de {@code id}, ou {@code null} se ausente
     */
    public String getId() {
        return id;
    }

    /**
     * Define o campo {@code id}: identificador interno do pedido.
     *
     * @param id o novo valor de {@code id}
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Define o campo {@code id} e devolve este objeto, para encadear chamadas.
     *
     * @param id o novo valor de {@code id}
     * @return este objeto
     */
    public Order id(String id) {
        this.id = id;
        return this;
    }

    /**
     * Define o campo {@code orderIds} (herdado de {@link OrderInput}) e devolve este objeto.
     *
     * @param orderIds o novo valor de {@code orderIds}
     * @return este objeto
     */
    @Override
    public Order orderIds(List<String> orderIds) {
        super.orderIds(orderIds);
        return this;
    }

    /**
     * Define o campo {@code type} (herdado de {@link OrderInput}) e devolve este objeto.
     *
     * @param type o novo valor de {@code type}
     * @return este objeto
     */
    @Override
    public Order type(String type) {
        super.type(type);
        return this;
    }

    /**
     * Define o campo {@code description} (herdado de {@link OrderInput}) e devolve este objeto.
     *
     * @param description o novo valor de {@code description}
     * @return este objeto
     */
    @Override
    public Order description(String description) {
        super.description(description);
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
        if (!super.equals(o)) {
            return false;
        }
        Order other = (Order) o;
        return Objects.equals(id, other.id);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "Order{"
                + "orderIds=" + getOrderIds()
                + ", type=" + getType()
                + ", description=" + getDescription()
                + ", id=" + id
                + "}";
    }
}

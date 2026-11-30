// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Pedido associado a uma cobrança ou venda.
 *
 * <p>Gerado a partir de {@code OrderInput} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class OrderInput {

    @JsonProperty("orderIds")
    private List<String> orderIds;

    @JsonProperty("type")
    private String type;

    @JsonProperty("description")
    private String description;

    /**
     * Cria um {@code OrderInput} vazio; preencha com os setters.
     */
    public OrderInput() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code orderIds}: códigos de identificação do pedido.
     *
     * <p>Obrigatório na requisição. Padrão da API quando omitido: <code>[]</code> (o SDK não preenche este valor).
     *
     * @return o valor de {@code orderIds}, ou {@code null} se ausente
     */
    public List<String> getOrderIds() {
        return orderIds;
    }

    /**
     * Define o campo {@code orderIds}: códigos de identificação do pedido.
     *
     * <p>Obrigatório na requisição. Padrão da API quando omitido: <code>[]</code> (o SDK não preenche este valor).
     *
     * @param orderIds o novo valor de {@code orderIds}
     */
    public void setOrderIds(List<String> orderIds) {
        this.orderIds = orderIds;
    }

    /**
     * Define o campo {@code orderIds} e devolve este objeto, para encadear chamadas.
     *
     * @param orderIds o novo valor de {@code orderIds}
     * @return este objeto
     */
    public OrderInput orderIds(List<String> orderIds) {
        this.orderIds = orderIds;
        return this;
    }

    /**
     * Devolve o campo {@code type}: tipo do pedido (livre).
     *
     * @return o valor de {@code type}, ou {@code null} se ausente
     */
    public String getType() {
        return type;
    }

    /**
     * Define o campo {@code type}: tipo do pedido (livre).
     *
     * @param type o novo valor de {@code type}
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Define o campo {@code type} e devolve este objeto, para encadear chamadas.
     *
     * @param type o novo valor de {@code type}
     * @return este objeto
     */
    public OrderInput type(String type) {
        this.type = type;
        return this;
    }

    /**
     * Devolve o campo {@code description}: descrição do pedido.
     *
     * @return o valor de {@code description}, ou {@code null} se ausente
     */
    public String getDescription() {
        return description;
    }

    /**
     * Define o campo {@code description}: descrição do pedido.
     *
     * @param description o novo valor de {@code description}
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Define o campo {@code description} e devolve este objeto, para encadear chamadas.
     *
     * @param description o novo valor de {@code description}
     * @return este objeto
     */
    public OrderInput description(String description) {
        this.description = description;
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
        OrderInput other = (OrderInput) o;
        return Objects.equals(orderIds, other.orderIds)
                && Objects.equals(type, other.type)
                && Objects.equals(description, other.description);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(orderIds, type, description);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "OrderInput{"
                + "orderIds=" + orderIds
                + ", type=" + type
                + ", description=" + description
                + "}";
    }
}

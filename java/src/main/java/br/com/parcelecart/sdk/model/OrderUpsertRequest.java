// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code OrderUpsertRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code OrderUpsertRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class OrderUpsertRequest {

    @JsonProperty("idTypeAllocated")
    private String idTypeAllocated;

    @JsonProperty("typeAllocated")
    private TypeAllocated typeAllocated;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    /**
     * Cria um {@code OrderUpsertRequest} vazio; preencha com os setters.
     */
    public OrderUpsertRequest() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code idTypeAllocated}: identificador da venda ou do link de pagamento.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code idTypeAllocated}, ou {@code null} se ausente
     */
    public String getIdTypeAllocated() {
        return idTypeAllocated;
    }

    /**
     * Define o campo {@code idTypeAllocated}: identificador da venda ou do link de pagamento.
     *
     * <p>Obrigatório na requisição.
     *
     * @param idTypeAllocated o novo valor de {@code idTypeAllocated}
     */
    public void setIdTypeAllocated(String idTypeAllocated) {
        this.idTypeAllocated = idTypeAllocated;
    }

    /**
     * Define o campo {@code idTypeAllocated} e devolve este objeto, para encadear chamadas.
     *
     * @param idTypeAllocated o novo valor de {@code idTypeAllocated}
     * @return este objeto
     */
    public OrderUpsertRequest idTypeAllocated(String idTypeAllocated) {
        this.idTypeAllocated = idTypeAllocated;
        return this;
    }

    /**
     * Devolve o campo {@code typeAllocated}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code typeAllocated}, ou {@code null} se ausente
     */
    public TypeAllocated getTypeAllocated() {
        return typeAllocated;
    }

    /**
     * Define o campo {@code typeAllocated}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param typeAllocated o novo valor de {@code typeAllocated}
     */
    public void setTypeAllocated(TypeAllocated typeAllocated) {
        this.typeAllocated = typeAllocated;
    }

    /**
     * Define o campo {@code typeAllocated} e devolve este objeto, para encadear chamadas.
     *
     * @param typeAllocated o novo valor de {@code typeAllocated}
     * @return este objeto
     */
    public OrderUpsertRequest typeAllocated(TypeAllocated typeAllocated) {
        this.typeAllocated = typeAllocated;
        return this;
    }

    /**
     * Devolve o campo {@code orders}.
     *
     * @return o valor de {@code orders}, ou {@code null} se ausente
     */
    public List<OrderInput> getOrders() {
        return orders;
    }

    /**
     * Define o campo {@code orders}.
     *
     * @param orders o novo valor de {@code orders}
     */
    public void setOrders(List<OrderInput> orders) {
        this.orders = orders;
    }

    /**
     * Define o campo {@code orders} e devolve este objeto, para encadear chamadas.
     *
     * @param orders o novo valor de {@code orders}
     * @return este objeto
     */
    public OrderUpsertRequest orders(List<OrderInput> orders) {
        this.orders = orders;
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
        OrderUpsertRequest other = (OrderUpsertRequest) o;
        return Objects.equals(idTypeAllocated, other.idTypeAllocated)
                && Objects.equals(typeAllocated, other.typeAllocated)
                && Objects.equals(orders, other.orders);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(idTypeAllocated, typeAllocated, orders);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "OrderUpsertRequest{"
                + "idTypeAllocated=" + idTypeAllocated
                + ", typeAllocated=" + typeAllocated
                + ", orders=" + orders
                + "}";
    }
}

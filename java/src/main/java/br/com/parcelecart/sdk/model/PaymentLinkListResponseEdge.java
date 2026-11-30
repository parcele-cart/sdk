// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Item da lista {@code edges} de {@link PaymentLinkListResponse}.
 *
 * <p>Gerado a partir de {@code PaymentLinkListResponse.edges[]} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkListResponseEdge {

    @JsonProperty("cursor")
    private String cursor;

    @JsonProperty("node")
    private PaymentLinkListNode node;

    /**
     * Cria um {@code PaymentLinkListResponseEdge} vazio; preencha com os setters.
     */
    public PaymentLinkListResponseEdge() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code cursor}.
     *
     * @return o valor de {@code cursor}, ou {@code null} se ausente
     */
    public String getCursor() {
        return cursor;
    }

    /**
     * Define o campo {@code cursor}.
     *
     * @param cursor o novo valor de {@code cursor}
     */
    public void setCursor(String cursor) {
        this.cursor = cursor;
    }

    /**
     * Define o campo {@code cursor} e devolve este objeto, para encadear chamadas.
     *
     * @param cursor o novo valor de {@code cursor}
     * @return este objeto
     */
    public PaymentLinkListResponseEdge cursor(String cursor) {
        this.cursor = cursor;
        return this;
    }

    /**
     * Devolve o campo {@code node}.
     *
     * @return o valor de {@code node}, ou {@code null} se ausente
     */
    public PaymentLinkListNode getNode() {
        return node;
    }

    /**
     * Define o campo {@code node}.
     *
     * @param node o novo valor de {@code node}
     */
    public void setNode(PaymentLinkListNode node) {
        this.node = node;
    }

    /**
     * Define o campo {@code node} e devolve este objeto, para encadear chamadas.
     *
     * @param node o novo valor de {@code node}
     * @return este objeto
     */
    public PaymentLinkListResponseEdge node(PaymentLinkListNode node) {
        this.node = node;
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
        PaymentLinkListResponseEdge other = (PaymentLinkListResponseEdge) o;
        return Objects.equals(cursor, other.cursor)
                && Objects.equals(node, other.node);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(cursor, node);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkListResponseEdge{"
                + "cursor=" + cursor
                + ", node=" + node
                + "}";
    }
}

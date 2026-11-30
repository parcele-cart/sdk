// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code PaymentLinkListResponse} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code PaymentLinkListResponse} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkListResponse {

    @JsonProperty("pageInfo")
    private PageInfo pageInfo;

    @JsonProperty("edges")
    private List<PaymentLinkListResponseEdge> edges;

    /**
     * Cria um {@code PaymentLinkListResponse} vazio; preencha com os setters.
     */
    public PaymentLinkListResponse() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code pageInfo}.
     *
     * @return o valor de {@code pageInfo}, ou {@code null} se ausente
     */
    public PageInfo getPageInfo() {
        return pageInfo;
    }

    /**
     * Define o campo {@code pageInfo}.
     *
     * @param pageInfo o novo valor de {@code pageInfo}
     */
    public void setPageInfo(PageInfo pageInfo) {
        this.pageInfo = pageInfo;
    }

    /**
     * Define o campo {@code pageInfo} e devolve este objeto, para encadear chamadas.
     *
     * @param pageInfo o novo valor de {@code pageInfo}
     * @return este objeto
     */
    public PaymentLinkListResponse pageInfo(PageInfo pageInfo) {
        this.pageInfo = pageInfo;
        return this;
    }

    /**
     * Devolve o campo {@code edges}.
     *
     * @return o valor de {@code edges}, ou {@code null} se ausente
     */
    public List<PaymentLinkListResponseEdge> getEdges() {
        return edges;
    }

    /**
     * Define o campo {@code edges}.
     *
     * @param edges o novo valor de {@code edges}
     */
    public void setEdges(List<PaymentLinkListResponseEdge> edges) {
        this.edges = edges;
    }

    /**
     * Define o campo {@code edges} e devolve este objeto, para encadear chamadas.
     *
     * @param edges o novo valor de {@code edges}
     * @return este objeto
     */
    public PaymentLinkListResponse edges(List<PaymentLinkListResponseEdge> edges) {
        this.edges = edges;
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
        PaymentLinkListResponse other = (PaymentLinkListResponse) o;
        return Objects.equals(pageInfo, other.pageInfo)
                && Objects.equals(edges, other.edges);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(pageInfo, edges);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkListResponse{"
                + "pageInfo=" + pageInfo
                + ", edges=" + edges
                + "}";
    }
}

// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Metadados de paginação (formato relay).
 *
 * <p>Gerado a partir de {@code PageInfo} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PageInfo {

    @JsonProperty("totalPages")
    private Integer totalPages;

    @JsonProperty("totalItems")
    private Integer totalItems;

    @JsonProperty("itemsPerPage")
    private Integer itemsPerPage;

    @JsonProperty("currentPage")
    private Integer currentPage;

    @JsonProperty("hasPreviousPage")
    private Boolean hasPreviousPage;

    @JsonProperty("hasNextPage")
    private Boolean hasNextPage;

    /**
     * Cria um {@code PageInfo} vazio; preencha com os setters.
     */
    public PageInfo() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code totalPages}.
     *
     * @return o valor de {@code totalPages}, ou {@code null} se ausente
     */
    public Integer getTotalPages() {
        return totalPages;
    }

    /**
     * Define o campo {@code totalPages}.
     *
     * @param totalPages o novo valor de {@code totalPages}
     */
    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }

    /**
     * Define o campo {@code totalPages} e devolve este objeto, para encadear chamadas.
     *
     * @param totalPages o novo valor de {@code totalPages}
     * @return este objeto
     */
    public PageInfo totalPages(Integer totalPages) {
        this.totalPages = totalPages;
        return this;
    }

    /**
     * Devolve o campo {@code totalItems}.
     *
     * @return o valor de {@code totalItems}, ou {@code null} se ausente
     */
    public Integer getTotalItems() {
        return totalItems;
    }

    /**
     * Define o campo {@code totalItems}.
     *
     * @param totalItems o novo valor de {@code totalItems}
     */
    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    /**
     * Define o campo {@code totalItems} e devolve este objeto, para encadear chamadas.
     *
     * @param totalItems o novo valor de {@code totalItems}
     * @return este objeto
     */
    public PageInfo totalItems(Integer totalItems) {
        this.totalItems = totalItems;
        return this;
    }

    /**
     * Devolve o campo {@code itemsPerPage}.
     *
     * @return o valor de {@code itemsPerPage}, ou {@code null} se ausente
     */
    public Integer getItemsPerPage() {
        return itemsPerPage;
    }

    /**
     * Define o campo {@code itemsPerPage}.
     *
     * @param itemsPerPage o novo valor de {@code itemsPerPage}
     */
    public void setItemsPerPage(Integer itemsPerPage) {
        this.itemsPerPage = itemsPerPage;
    }

    /**
     * Define o campo {@code itemsPerPage} e devolve este objeto, para encadear chamadas.
     *
     * @param itemsPerPage o novo valor de {@code itemsPerPage}
     * @return este objeto
     */
    public PageInfo itemsPerPage(Integer itemsPerPage) {
        this.itemsPerPage = itemsPerPage;
        return this;
    }

    /**
     * Devolve o campo {@code currentPage}.
     *
     * @return o valor de {@code currentPage}, ou {@code null} se ausente
     */
    public Integer getCurrentPage() {
        return currentPage;
    }

    /**
     * Define o campo {@code currentPage}.
     *
     * @param currentPage o novo valor de {@code currentPage}
     */
    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    /**
     * Define o campo {@code currentPage} e devolve este objeto, para encadear chamadas.
     *
     * @param currentPage o novo valor de {@code currentPage}
     * @return este objeto
     */
    public PageInfo currentPage(Integer currentPage) {
        this.currentPage = currentPage;
        return this;
    }

    /**
     * Devolve o campo {@code hasPreviousPage}.
     *
     * @return o valor de {@code hasPreviousPage}, ou {@code null} se ausente
     */
    public Boolean getHasPreviousPage() {
        return hasPreviousPage;
    }

    /**
     * Define o campo {@code hasPreviousPage}.
     *
     * @param hasPreviousPage o novo valor de {@code hasPreviousPage}
     */
    public void setHasPreviousPage(Boolean hasPreviousPage) {
        this.hasPreviousPage = hasPreviousPage;
    }

    /**
     * Define o campo {@code hasPreviousPage} e devolve este objeto, para encadear chamadas.
     *
     * @param hasPreviousPage o novo valor de {@code hasPreviousPage}
     * @return este objeto
     */
    public PageInfo hasPreviousPage(Boolean hasPreviousPage) {
        this.hasPreviousPage = hasPreviousPage;
        return this;
    }

    /**
     * Devolve o campo {@code hasNextPage}.
     *
     * @return o valor de {@code hasNextPage}, ou {@code null} se ausente
     */
    public Boolean getHasNextPage() {
        return hasNextPage;
    }

    /**
     * Define o campo {@code hasNextPage}.
     *
     * @param hasNextPage o novo valor de {@code hasNextPage}
     */
    public void setHasNextPage(Boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    /**
     * Define o campo {@code hasNextPage} e devolve este objeto, para encadear chamadas.
     *
     * @param hasNextPage o novo valor de {@code hasNextPage}
     * @return este objeto
     */
    public PageInfo hasNextPage(Boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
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
        PageInfo other = (PageInfo) o;
        return Objects.equals(totalPages, other.totalPages)
                && Objects.equals(totalItems, other.totalItems)
                && Objects.equals(itemsPerPage, other.itemsPerPage)
                && Objects.equals(currentPage, other.currentPage)
                && Objects.equals(hasPreviousPage, other.hasPreviousPage)
                && Objects.equals(hasNextPage, other.hasNextPage);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(totalPages, totalItems, itemsPerPage, currentPage, hasPreviousPage, hasNextPage);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PageInfo{"
                + "totalPages=" + totalPages
                + ", totalItems=" + totalItems
                + ", itemsPerPage=" + itemsPerPage
                + ", currentPage=" + currentPage
                + ", hasPreviousPage=" + hasPreviousPage
                + ", hasNextPage=" + hasNextPage
                + "}";
    }
}

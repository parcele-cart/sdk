// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Item da lista {@code body} de {@link ReceiptPdfData}.
 *
 * <p>Gerado a partir de {@code ReceiptPdf.data.body[]} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceiptPdfDataBodyItem {

    @JsonProperty("title")
    private String title;

    @JsonProperty("content")
    private List<ReceiptPdfContentItem> content;

    /**
     * Cria um {@code ReceiptPdfDataBodyItem} vazio; preencha com os setters.
     */
    public ReceiptPdfDataBodyItem() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code title}.
     *
     * @return o valor de {@code title}, ou {@code null} se ausente
     */
    public String getTitle() {
        return title;
    }

    /**
     * Define o campo {@code title}.
     *
     * @param title o novo valor de {@code title}
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Define o campo {@code title} e devolve este objeto, para encadear chamadas.
     *
     * @param title o novo valor de {@code title}
     * @return este objeto
     */
    public ReceiptPdfDataBodyItem title(String title) {
        this.title = title;
        return this;
    }

    /**
     * Devolve o campo {@code content}.
     *
     * @return o valor de {@code content}, ou {@code null} se ausente
     */
    public List<ReceiptPdfContentItem> getContent() {
        return content;
    }

    /**
     * Define o campo {@code content}.
     *
     * @param content o novo valor de {@code content}
     */
    public void setContent(List<ReceiptPdfContentItem> content) {
        this.content = content;
    }

    /**
     * Define o campo {@code content} e devolve este objeto, para encadear chamadas.
     *
     * @param content o novo valor de {@code content}
     * @return este objeto
     */
    public ReceiptPdfDataBodyItem content(List<ReceiptPdfContentItem> content) {
        this.content = content;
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
        ReceiptPdfDataBodyItem other = (ReceiptPdfDataBodyItem) o;
        return Objects.equals(title, other.title)
                && Objects.equals(content, other.content);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(title, content);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceiptPdfDataBodyItem{"
                + "title=" + title
                + ", content=" + content
                + "}";
    }
}

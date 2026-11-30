// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code header} de {@link ReceiptPdfData}.
 *
 * <p>Gerado a partir de {@code ReceiptPdf.data.header} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceiptPdfDataHeader {

    @JsonProperty("imageBase64")
    private String imageBase64;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    /**
     * Cria um {@code ReceiptPdfDataHeader} vazio; preencha com os setters.
     */
    public ReceiptPdfDataHeader() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code imageBase64}: logo do estabelecimento em base64.
     *
     * @return o valor de {@code imageBase64}, ou {@code null} se ausente
     */
    public String getImageBase64() {
        return imageBase64;
    }

    /**
     * Define o campo {@code imageBase64}: logo do estabelecimento em base64.
     *
     * @param imageBase64 o novo valor de {@code imageBase64}
     */
    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }

    /**
     * Define o campo {@code imageBase64} e devolve este objeto, para encadear chamadas.
     *
     * @param imageBase64 o novo valor de {@code imageBase64}
     * @return este objeto
     */
    public ReceiptPdfDataHeader imageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
        return this;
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
    public ReceiptPdfDataHeader title(String title) {
        this.title = title;
        return this;
    }

    /**
     * Devolve o campo {@code description}.
     *
     * @return o valor de {@code description}, ou {@code null} se ausente
     */
    public String getDescription() {
        return description;
    }

    /**
     * Define o campo {@code description}.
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
    public ReceiptPdfDataHeader description(String description) {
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
        ReceiptPdfDataHeader other = (ReceiptPdfDataHeader) o;
        return Objects.equals(imageBase64, other.imageBase64)
                && Objects.equals(title, other.title)
                && Objects.equals(description, other.description);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(imageBase64, title, description);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceiptPdfDataHeader{"
                + "imageBase64=" + imageBase64
                + ", title=" + title
                + ", description=" + description
                + "}";
    }
}

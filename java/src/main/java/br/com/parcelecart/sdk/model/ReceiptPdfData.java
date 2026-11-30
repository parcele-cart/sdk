// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Objeto {@code data} de {@link ReceiptPdf}.
 *
 * <p>Gerado a partir de {@code ReceiptPdf.data} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceiptPdfData {

    @JsonProperty("header")
    private ReceiptPdfDataHeader header;

    @JsonProperty("body")
    private List<ReceiptPdfDataBodyItem> body;

    /**
     * Cria um {@code ReceiptPdfData} vazio; preencha com os setters.
     */
    public ReceiptPdfData() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code header}.
     *
     * @return o valor de {@code header}, ou {@code null} se ausente
     */
    public ReceiptPdfDataHeader getHeader() {
        return header;
    }

    /**
     * Define o campo {@code header}.
     *
     * @param header o novo valor de {@code header}
     */
    public void setHeader(ReceiptPdfDataHeader header) {
        this.header = header;
    }

    /**
     * Define o campo {@code header} e devolve este objeto, para encadear chamadas.
     *
     * @param header o novo valor de {@code header}
     * @return este objeto
     */
    public ReceiptPdfData header(ReceiptPdfDataHeader header) {
        this.header = header;
        return this;
    }

    /**
     * Devolve o campo {@code body}.
     *
     * @return o valor de {@code body}, ou {@code null} se ausente
     */
    public List<ReceiptPdfDataBodyItem> getBody() {
        return body;
    }

    /**
     * Define o campo {@code body}.
     *
     * @param body o novo valor de {@code body}
     */
    public void setBody(List<ReceiptPdfDataBodyItem> body) {
        this.body = body;
    }

    /**
     * Define o campo {@code body} e devolve este objeto, para encadear chamadas.
     *
     * @param body o novo valor de {@code body}
     * @return este objeto
     */
    public ReceiptPdfData body(List<ReceiptPdfDataBodyItem> body) {
        this.body = body;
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
        ReceiptPdfData other = (ReceiptPdfData) o;
        return Objects.equals(header, other.header)
                && Objects.equals(body, other.body);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(header, body);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceiptPdfData{"
                + "header=" + header
                + ", body=" + body
                + "}";
    }
}

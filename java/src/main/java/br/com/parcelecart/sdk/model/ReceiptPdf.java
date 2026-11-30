// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code ReceiptPdf} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code ReceiptPdf} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceiptPdf {

    @JsonProperty("urlPdf")
    private String urlPdf;

    @JsonProperty("data")
    private ReceiptPdfData data;

    /**
     * Cria um {@code ReceiptPdf} vazio; preencha com os setters.
     */
    public ReceiptPdf() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code urlPdf}: URL temporária para download do PDF do comprovante.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @return o valor de {@code urlPdf}, ou {@code null} se ausente
     */
    public String getUrlPdf() {
        return urlPdf;
    }

    /**
     * Define o campo {@code urlPdf}: URL temporária para download do PDF do comprovante.
     *
     * <p>A API pode devolver {@code null} neste campo.
     *
     * @param urlPdf o novo valor de {@code urlPdf}
     */
    public void setUrlPdf(String urlPdf) {
        this.urlPdf = urlPdf;
    }

    /**
     * Define o campo {@code urlPdf} e devolve este objeto, para encadear chamadas.
     *
     * @param urlPdf o novo valor de {@code urlPdf}
     * @return este objeto
     */
    public ReceiptPdf urlPdf(String urlPdf) {
        this.urlPdf = urlPdf;
        return this;
    }

    /**
     * Devolve o campo {@code data}.
     *
     * @return o valor de {@code data}, ou {@code null} se ausente
     */
    public ReceiptPdfData getData() {
        return data;
    }

    /**
     * Define o campo {@code data}.
     *
     * @param data o novo valor de {@code data}
     */
    public void setData(ReceiptPdfData data) {
        this.data = data;
    }

    /**
     * Define o campo {@code data} e devolve este objeto, para encadear chamadas.
     *
     * @param data o novo valor de {@code data}
     * @return este objeto
     */
    public ReceiptPdf data(ReceiptPdfData data) {
        this.data = data;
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
        ReceiptPdf other = (ReceiptPdf) o;
        return Objects.equals(urlPdf, other.urlPdf)
                && Objects.equals(data, other.data);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(urlPdf, data);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceiptPdf{"
                + "urlPdf=" + urlPdf
                + ", data=" + data
                + "}";
    }
}

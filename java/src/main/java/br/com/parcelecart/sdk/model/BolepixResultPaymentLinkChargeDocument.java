// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code chargeDocument} de {@link BolepixResultPaymentLink}.
 *
 * <p>Gerado a partir de {@code BolepixResult.paymentLink.chargeDocument} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentLinkChargeDocument {

    @JsonProperty("urlPdf")
    private String urlPdf;

    @JsonProperty("urlImage")
    private String urlImage;

    /**
     * Cria um {@code BolepixResultPaymentLinkChargeDocument} vazio; preencha com os setters.
     */
    public BolepixResultPaymentLinkChargeDocument() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code urlPdf}.
     *
     * @return o valor de {@code urlPdf}, ou {@code null} se ausente
     */
    public String getUrlPdf() {
        return urlPdf;
    }

    /**
     * Define o campo {@code urlPdf}.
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
    public BolepixResultPaymentLinkChargeDocument urlPdf(String urlPdf) {
        this.urlPdf = urlPdf;
        return this;
    }

    /**
     * Devolve o campo {@code urlImage}.
     *
     * @return o valor de {@code urlImage}, ou {@code null} se ausente
     */
    public String getUrlImage() {
        return urlImage;
    }

    /**
     * Define o campo {@code urlImage}.
     *
     * @param urlImage o novo valor de {@code urlImage}
     */
    public void setUrlImage(String urlImage) {
        this.urlImage = urlImage;
    }

    /**
     * Define o campo {@code urlImage} e devolve este objeto, para encadear chamadas.
     *
     * @param urlImage o novo valor de {@code urlImage}
     * @return este objeto
     */
    public BolepixResultPaymentLinkChargeDocument urlImage(String urlImage) {
        this.urlImage = urlImage;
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
        BolepixResultPaymentLinkChargeDocument other = (BolepixResultPaymentLinkChargeDocument) o;
        return Objects.equals(urlPdf, other.urlPdf)
                && Objects.equals(urlImage, other.urlImage);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(urlPdf, urlImage);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentLinkChargeDocument{"
                + "urlPdf=" + urlPdf
                + ", urlImage=" + urlImage
                + "}";
    }
}

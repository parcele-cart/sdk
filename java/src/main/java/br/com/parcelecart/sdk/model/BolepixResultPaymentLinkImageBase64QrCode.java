// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code qrCode} de {@link BolepixResultPaymentLinkImageBase64}.
 *
 * <p>Gerado a partir de {@code BolepixResult.paymentLink.imageBase64.qrCode} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentLinkImageBase64QrCode {

    @JsonProperty("pix")
    private String pix;

    @JsonProperty("paymentLink")
    private String paymentLink;

    /**
     * Cria um {@code BolepixResultPaymentLinkImageBase64QrCode} vazio; preencha com os setters.
     */
    public BolepixResultPaymentLinkImageBase64QrCode() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code pix}: QR Code Pix em base64.
     *
     * @return o valor de {@code pix}, ou {@code null} se ausente
     */
    public String getPix() {
        return pix;
    }

    /**
     * Define o campo {@code pix}: QR Code Pix em base64.
     *
     * @param pix o novo valor de {@code pix}
     */
    public void setPix(String pix) {
        this.pix = pix;
    }

    /**
     * Define o campo {@code pix} e devolve este objeto, para encadear chamadas.
     *
     * @param pix o novo valor de {@code pix}
     * @return este objeto
     */
    public BolepixResultPaymentLinkImageBase64QrCode pix(String pix) {
        this.pix = pix;
        return this;
    }

    /**
     * Devolve o campo {@code paymentLink}: QR Code do link de pagamento em base64.
     *
     * @return o valor de {@code paymentLink}, ou {@code null} se ausente
     */
    public String getPaymentLink() {
        return paymentLink;
    }

    /**
     * Define o campo {@code paymentLink}: QR Code do link de pagamento em base64.
     *
     * @param paymentLink o novo valor de {@code paymentLink}
     */
    public void setPaymentLink(String paymentLink) {
        this.paymentLink = paymentLink;
    }

    /**
     * Define o campo {@code paymentLink} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentLink o novo valor de {@code paymentLink}
     * @return este objeto
     */
    public BolepixResultPaymentLinkImageBase64QrCode paymentLink(String paymentLink) {
        this.paymentLink = paymentLink;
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
        BolepixResultPaymentLinkImageBase64QrCode other = (BolepixResultPaymentLinkImageBase64QrCode) o;
        return Objects.equals(pix, other.pix)
                && Objects.equals(paymentLink, other.paymentLink);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(pix, paymentLink);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentLinkImageBase64QrCode{"
                + "pix=" + pix
                + ", paymentLink=" + paymentLink
                + "}";
    }
}

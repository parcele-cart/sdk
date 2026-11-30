// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code imageBase64} de {@link BolepixResultPaymentLink}.
 *
 * <p>Gerado a partir de {@code BolepixResult.paymentLink.imageBase64} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BolepixResultPaymentLinkImageBase64 {

    @JsonProperty("boleto")
    private String boleto;

    @JsonProperty("qrCode")
    private BolepixResultPaymentLinkImageBase64QrCode qrCode;

    /**
     * Cria um {@code BolepixResultPaymentLinkImageBase64} vazio; preencha com os setters.
     */
    public BolepixResultPaymentLinkImageBase64() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code boleto}: imagem do boleto em base64.
     *
     * @return o valor de {@code boleto}, ou {@code null} se ausente
     */
    public String getBoleto() {
        return boleto;
    }

    /**
     * Define o campo {@code boleto}: imagem do boleto em base64.
     *
     * @param boleto o novo valor de {@code boleto}
     */
    public void setBoleto(String boleto) {
        this.boleto = boleto;
    }

    /**
     * Define o campo {@code boleto} e devolve este objeto, para encadear chamadas.
     *
     * @param boleto o novo valor de {@code boleto}
     * @return este objeto
     */
    public BolepixResultPaymentLinkImageBase64 boleto(String boleto) {
        this.boleto = boleto;
        return this;
    }

    /**
     * Devolve o campo {@code qrCode}.
     *
     * @return o valor de {@code qrCode}, ou {@code null} se ausente
     */
    public BolepixResultPaymentLinkImageBase64QrCode getQrCode() {
        return qrCode;
    }

    /**
     * Define o campo {@code qrCode}.
     *
     * @param qrCode o novo valor de {@code qrCode}
     */
    public void setQrCode(BolepixResultPaymentLinkImageBase64QrCode qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * Define o campo {@code qrCode} e devolve este objeto, para encadear chamadas.
     *
     * @param qrCode o novo valor de {@code qrCode}
     * @return este objeto
     */
    public BolepixResultPaymentLinkImageBase64 qrCode(BolepixResultPaymentLinkImageBase64QrCode qrCode) {
        this.qrCode = qrCode;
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
        BolepixResultPaymentLinkImageBase64 other = (BolepixResultPaymentLinkImageBase64) o;
        return Objects.equals(boleto, other.boleto)
                && Objects.equals(qrCode, other.qrCode);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(boleto, qrCode);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BolepixResultPaymentLinkImageBase64{"
                + "boleto=" + boleto
                + ", qrCode=" + qrCode
                + "}";
    }
}

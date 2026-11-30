// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code QrCode} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code QrCode} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class QrCode {

    @JsonProperty("paymentUrl")
    private String paymentUrl;

    /**
     * Cria um {@code QrCode} vazio; preencha com os setters.
     */
    public QrCode() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code paymentUrl}: imagem do QR Code em base64 apontando para a URL do checkout.
     *
     * @return o valor de {@code paymentUrl}, ou {@code null} se ausente
     */
    public String getPaymentUrl() {
        return paymentUrl;
    }

    /**
     * Define o campo {@code paymentUrl}: imagem do QR Code em base64 apontando para a URL do checkout.
     *
     * @param paymentUrl o novo valor de {@code paymentUrl}
     */
    public void setPaymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
    }

    /**
     * Define o campo {@code paymentUrl} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentUrl o novo valor de {@code paymentUrl}
     * @return este objeto
     */
    public QrCode paymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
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
        QrCode other = (QrCode) o;
        return Objects.equals(paymentUrl, other.paymentUrl);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(paymentUrl);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "QrCode{"
                + "paymentUrl=" + paymentUrl
                + "}";
    }
}

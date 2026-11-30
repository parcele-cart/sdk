// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code qrcode} de {@link PixQrCodeResultPixQrCode}.
 *
 * <p>Gerado a partir de {@code PixQrCodeResult.pixQrCode.qrcode} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PixQrCodeResultPixQrCodeQrcode {

    @JsonProperty("base64")
    private String base64;

    /**
     * Cria um {@code PixQrCodeResultPixQrCodeQrcode} vazio; preencha com os setters.
     */
    public PixQrCodeResultPixQrCodeQrcode() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code base64}: imagem do QR Code em base64.
     *
     * @return o valor de {@code base64}, ou {@code null} se ausente
     */
    public String getBase64() {
        return base64;
    }

    /**
     * Define o campo {@code base64}: imagem do QR Code em base64.
     *
     * @param base64 o novo valor de {@code base64}
     */
    public void setBase64(String base64) {
        this.base64 = base64;
    }

    /**
     * Define o campo {@code base64} e devolve este objeto, para encadear chamadas.
     *
     * @param base64 o novo valor de {@code base64}
     * @return este objeto
     */
    public PixQrCodeResultPixQrCodeQrcode base64(String base64) {
        this.base64 = base64;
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
        PixQrCodeResultPixQrCodeQrcode other = (PixQrCodeResultPixQrCodeQrcode) o;
        return Objects.equals(base64, other.base64);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(base64);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PixQrCodeResultPixQrCodeQrcode{"
                + "base64=" + base64
                + "}";
    }
}

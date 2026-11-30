// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Objeto {@code pixQrCode} de {@link PixQrCodeResult}.
 *
 * <p>Gerado a partir de {@code PixQrCodeResult.pixQrCode} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PixQrCodeResultPixQrCode {

    @JsonProperty("emv")
    private String emv;

    @JsonProperty("qrcode")
    private PixQrCodeResultPixQrCodeQrcode qrcode;

    /**
     * Cria um {@code PixQrCodeResultPixQrCode} vazio; preencha com os setters.
     */
    public PixQrCodeResultPixQrCode() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code emv}: código Pix copia e cola.
     *
     * @return o valor de {@code emv}, ou {@code null} se ausente
     */
    public String getEmv() {
        return emv;
    }

    /**
     * Define o campo {@code emv}: código Pix copia e cola.
     *
     * @param emv o novo valor de {@code emv}
     */
    public void setEmv(String emv) {
        this.emv = emv;
    }

    /**
     * Define o campo {@code emv} e devolve este objeto, para encadear chamadas.
     *
     * @param emv o novo valor de {@code emv}
     * @return este objeto
     */
    public PixQrCodeResultPixQrCode emv(String emv) {
        this.emv = emv;
        return this;
    }

    /**
     * Devolve o campo {@code qrcode}.
     *
     * @return o valor de {@code qrcode}, ou {@code null} se ausente
     */
    public PixQrCodeResultPixQrCodeQrcode getQrcode() {
        return qrcode;
    }

    /**
     * Define o campo {@code qrcode}.
     *
     * @param qrcode o novo valor de {@code qrcode}
     */
    public void setQrcode(PixQrCodeResultPixQrCodeQrcode qrcode) {
        this.qrcode = qrcode;
    }

    /**
     * Define o campo {@code qrcode} e devolve este objeto, para encadear chamadas.
     *
     * @param qrcode o novo valor de {@code qrcode}
     * @return este objeto
     */
    public PixQrCodeResultPixQrCode qrcode(PixQrCodeResultPixQrCodeQrcode qrcode) {
        this.qrcode = qrcode;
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
        PixQrCodeResultPixQrCode other = (PixQrCodeResultPixQrCode) o;
        return Objects.equals(emv, other.emv)
                && Objects.equals(qrcode, other.qrcode);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(emv, qrcode);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PixQrCodeResultPixQrCode{"
                + "emv=" + emv
                + ", qrcode=" + qrcode
                + "}";
    }
}

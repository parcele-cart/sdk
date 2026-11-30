// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code PixQrCodeResult} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code PixQrCodeResult} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PixQrCodeResult {

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("errors")
    private List<String> errors;

    @JsonProperty("idPaymentLink")
    private String idPaymentLink;

    @JsonProperty("pixQrCode")
    private PixQrCodeResultPixQrCode pixQrCode;

    /**
     * Cria um {@code PixQrCodeResult} vazio; preencha com os setters.
     */
    public PixQrCodeResult() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code status}.
     *
     * @return o valor de {@code status}, ou {@code null} se ausente
     */
    public String getStatus() {
        return status;
    }

    /**
     * Define o campo {@code status}.
     *
     * @param status o novo valor de {@code status}
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Define o campo {@code status} e devolve este objeto, para encadear chamadas.
     *
     * @param status o novo valor de {@code status}
     * @return este objeto
     */
    public PixQrCodeResult status(String status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code message}.
     *
     * @return o valor de {@code message}, ou {@code null} se ausente
     */
    public String getMessage() {
        return message;
    }

    /**
     * Define o campo {@code message}.
     *
     * @param message o novo valor de {@code message}
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Define o campo {@code message} e devolve este objeto, para encadear chamadas.
     *
     * @param message o novo valor de {@code message}
     * @return este objeto
     */
    public PixQrCodeResult message(String message) {
        this.message = message;
        return this;
    }

    /**
     * Devolve o campo {@code errors}.
     *
     * @return o valor de {@code errors}, ou {@code null} se ausente
     */
    public List<String> getErrors() {
        return errors;
    }

    /**
     * Define o campo {@code errors}.
     *
     * @param errors o novo valor de {@code errors}
     */
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    /**
     * Define o campo {@code errors} e devolve este objeto, para encadear chamadas.
     *
     * @param errors o novo valor de {@code errors}
     * @return este objeto
     */
    public PixQrCodeResult errors(List<String> errors) {
        this.errors = errors;
        return this;
    }

    /**
     * Devolve o campo {@code idPaymentLink}.
     *
     * @return o valor de {@code idPaymentLink}, ou {@code null} se ausente
     */
    public String getIdPaymentLink() {
        return idPaymentLink;
    }

    /**
     * Define o campo {@code idPaymentLink}.
     *
     * @param idPaymentLink o novo valor de {@code idPaymentLink}
     */
    public void setIdPaymentLink(String idPaymentLink) {
        this.idPaymentLink = idPaymentLink;
    }

    /**
     * Define o campo {@code idPaymentLink} e devolve este objeto, para encadear chamadas.
     *
     * @param idPaymentLink o novo valor de {@code idPaymentLink}
     * @return este objeto
     */
    public PixQrCodeResult idPaymentLink(String idPaymentLink) {
        this.idPaymentLink = idPaymentLink;
        return this;
    }

    /**
     * Devolve o campo {@code pixQrCode}.
     *
     * @return o valor de {@code pixQrCode}, ou {@code null} se ausente
     */
    public PixQrCodeResultPixQrCode getPixQrCode() {
        return pixQrCode;
    }

    /**
     * Define o campo {@code pixQrCode}.
     *
     * @param pixQrCode o novo valor de {@code pixQrCode}
     */
    public void setPixQrCode(PixQrCodeResultPixQrCode pixQrCode) {
        this.pixQrCode = pixQrCode;
    }

    /**
     * Define o campo {@code pixQrCode} e devolve este objeto, para encadear chamadas.
     *
     * @param pixQrCode o novo valor de {@code pixQrCode}
     * @return este objeto
     */
    public PixQrCodeResult pixQrCode(PixQrCodeResultPixQrCode pixQrCode) {
        this.pixQrCode = pixQrCode;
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
        PixQrCodeResult other = (PixQrCodeResult) o;
        return Objects.equals(status, other.status)
                && Objects.equals(message, other.message)
                && Objects.equals(errors, other.errors)
                && Objects.equals(idPaymentLink, other.idPaymentLink)
                && Objects.equals(pixQrCode, other.pixQrCode);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(status, message, errors, idPaymentLink, pixQrCode);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PixQrCodeResult{"
                + "status=" + status
                + ", message=" + message
                + ", errors=" + errors
                + ", idPaymentLink=" + idPaymentLink
                + ", pixQrCode=" + pixQrCode
                + "}";
    }
}

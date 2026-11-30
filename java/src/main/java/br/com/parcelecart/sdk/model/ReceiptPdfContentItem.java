// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code ReceiptPdfContentItem} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code ReceiptPdfContentItem} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceiptPdfContentItem {

    @JsonProperty("key")
    private String key;

    @JsonProperty("value")
    private String value;

    @JsonProperty("isLarge")
    private Boolean isLarge;

    /**
     * Cria um {@code ReceiptPdfContentItem} vazio; preencha com os setters.
     */
    public ReceiptPdfContentItem() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code key}: rótulo do campo.
     *
     * @return o valor de {@code key}, ou {@code null} se ausente
     */
    public String getKey() {
        return key;
    }

    /**
     * Define o campo {@code key}: rótulo do campo.
     *
     * @param key o novo valor de {@code key}
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * Define o campo {@code key} e devolve este objeto, para encadear chamadas.
     *
     * @param key o novo valor de {@code key}
     * @return este objeto
     */
    public ReceiptPdfContentItem key(String key) {
        this.key = key;
        return this;
    }

    /**
     * Devolve o campo {@code value}: valor do campo.
     *
     * @return o valor de {@code value}, ou {@code null} se ausente
     */
    public String getValue() {
        return value;
    }

    /**
     * Define o campo {@code value}: valor do campo.
     *
     * @param value o novo valor de {@code value}
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Define o campo {@code value} e devolve este objeto, para encadear chamadas.
     *
     * @param value o novo valor de {@code value}
     * @return este objeto
     */
    public ReceiptPdfContentItem value(String value) {
        this.value = value;
        return this;
    }

    /**
     * Devolve o campo {@code isLarge}: indica se o campo deve receber destaque visual.
     *
     * @return o valor de {@code isLarge}, ou {@code null} se ausente
     */
    public Boolean getIsLarge() {
        return isLarge;
    }

    /**
     * Define o campo {@code isLarge}: indica se o campo deve receber destaque visual.
     *
     * @param isLarge o novo valor de {@code isLarge}
     */
    public void setIsLarge(Boolean isLarge) {
        this.isLarge = isLarge;
    }

    /**
     * Define o campo {@code isLarge} e devolve este objeto, para encadear chamadas.
     *
     * @param isLarge o novo valor de {@code isLarge}
     * @return este objeto
     */
    public ReceiptPdfContentItem isLarge(Boolean isLarge) {
        this.isLarge = isLarge;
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
        ReceiptPdfContentItem other = (ReceiptPdfContentItem) o;
        return Objects.equals(key, other.key)
                && Objects.equals(value, other.value)
                && Objects.equals(isLarge, other.isLarge);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(key, value, isLarge);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceiptPdfContentItem{"
                + "key=" + key
                + ", value=" + value
                + ", isLarge=" + isLarge
                + "}";
    }
}

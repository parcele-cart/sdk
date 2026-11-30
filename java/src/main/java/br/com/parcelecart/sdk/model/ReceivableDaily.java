// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code ReceivableDaily} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code ReceivableDaily} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ReceivableDaily {

    @JsonProperty("cardReceivables")
    private List<ReceivableDailyCardReceivable> cardReceivables;

    @JsonProperty("pixReceivables")
    private String pixReceivables;

    /**
     * Cria um {@code ReceivableDaily} vazio; preencha com os setters.
     */
    public ReceivableDaily() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code cardReceivables}.
     *
     * @return o valor de {@code cardReceivables}, ou {@code null} se ausente
     */
    public List<ReceivableDailyCardReceivable> getCardReceivables() {
        return cardReceivables;
    }

    /**
     * Define o campo {@code cardReceivables}.
     *
     * @param cardReceivables o novo valor de {@code cardReceivables}
     */
    public void setCardReceivables(List<ReceivableDailyCardReceivable> cardReceivables) {
        this.cardReceivables = cardReceivables;
    }

    /**
     * Define o campo {@code cardReceivables} e devolve este objeto, para encadear chamadas.
     *
     * @param cardReceivables o novo valor de {@code cardReceivables}
     * @return este objeto
     */
    public ReceivableDaily cardReceivables(List<ReceivableDailyCardReceivable> cardReceivables) {
        this.cardReceivables = cardReceivables;
        return this;
    }

    /**
     * Devolve o campo {@code pixReceivables}: total de Pix a receber, formatado em reais.
     *
     * @return o valor de {@code pixReceivables}, ou {@code null} se ausente
     */
    public String getPixReceivables() {
        return pixReceivables;
    }

    /**
     * Define o campo {@code pixReceivables}: total de Pix a receber, formatado em reais.
     *
     * @param pixReceivables o novo valor de {@code pixReceivables}
     */
    public void setPixReceivables(String pixReceivables) {
        this.pixReceivables = pixReceivables;
    }

    /**
     * Define o campo {@code pixReceivables} e devolve este objeto, para encadear chamadas.
     *
     * @param pixReceivables o novo valor de {@code pixReceivables}
     * @return este objeto
     */
    public ReceivableDaily pixReceivables(String pixReceivables) {
        this.pixReceivables = pixReceivables;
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
        ReceivableDaily other = (ReceivableDaily) o;
        return Objects.equals(cardReceivables, other.cardReceivables)
                && Objects.equals(pixReceivables, other.pixReceivables);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(cardReceivables, pixReceivables);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "ReceivableDaily{"
                + "cardReceivables=" + cardReceivables
                + ", pixReceivables=" + pixReceivables
                + "}";
    }
}

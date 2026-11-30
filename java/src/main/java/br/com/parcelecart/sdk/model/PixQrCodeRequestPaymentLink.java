// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Objeto {@code paymentLink} de {@link PixQrCodeRequest}.
 *
 * <p>Gerado a partir de {@code PixQrCodeRequest.paymentLink} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PixQrCodeRequestPaymentLink {

    @JsonProperty("expirationDate")
    private String expirationDate;

    @JsonProperty("valueLiquid")
    private Integer valueLiquid;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    /**
     * Cria um {@code PixQrCodeRequestPaymentLink} vazio; preencha com os setters.
     */
    public PixQrCodeRequestPaymentLink() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code expirationDate}: data de expiração ({@code AAAA-MM-DD}).
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code expirationDate}, ou {@code null} se ausente
     */
    public String getExpirationDate() {
        return expirationDate;
    }

    /**
     * Define o campo {@code expirationDate}: data de expiração ({@code AAAA-MM-DD}).
     *
     * <p>Obrigatório na requisição.
     *
     * @param expirationDate o novo valor de {@code expirationDate}
     */
    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    /**
     * Define o campo {@code expirationDate} e devolve este objeto, para encadear chamadas.
     *
     * @param expirationDate o novo valor de {@code expirationDate}
     * @return este objeto
     */
    public PixQrCodeRequestPaymentLink expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Devolve o campo {@code valueLiquid}: valor líquido da cobrança, em centavos.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code valueLiquid}, ou {@code null} se ausente
     */
    public Integer getValueLiquid() {
        return valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid}: valor líquido da cobrança, em centavos.
     *
     * <p>Obrigatório na requisição.
     *
     * @param valueLiquid o novo valor de {@code valueLiquid}
     */
    public void setValueLiquid(Integer valueLiquid) {
        this.valueLiquid = valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid} e devolve este objeto, para encadear chamadas.
     *
     * @param valueLiquid o novo valor de {@code valueLiquid}
     * @return este objeto
     */
    public PixQrCodeRequestPaymentLink valueLiquid(Integer valueLiquid) {
        this.valueLiquid = valueLiquid;
        return this;
    }

    /**
     * Devolve o campo {@code orders}.
     *
     * @return o valor de {@code orders}, ou {@code null} se ausente
     */
    public List<OrderInput> getOrders() {
        return orders;
    }

    /**
     * Define o campo {@code orders}.
     *
     * @param orders o novo valor de {@code orders}
     */
    public void setOrders(List<OrderInput> orders) {
        this.orders = orders;
    }

    /**
     * Define o campo {@code orders} e devolve este objeto, para encadear chamadas.
     *
     * @param orders o novo valor de {@code orders}
     * @return este objeto
     */
    public PixQrCodeRequestPaymentLink orders(List<OrderInput> orders) {
        this.orders = orders;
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
        PixQrCodeRequestPaymentLink other = (PixQrCodeRequestPaymentLink) o;
        return Objects.equals(expirationDate, other.expirationDate)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(orders, other.orders);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(expirationDate, valueLiquid, orders);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PixQrCodeRequestPaymentLink{"
                + "expirationDate=" + expirationDate
                + ", valueLiquid=" + valueLiquid
                + ", orders=" + orders
                + "}";
    }
}

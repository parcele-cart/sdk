// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Objeto {@code payment} de {@link BoletoPixRequest}.
 *
 * <p>Gerado a partir de {@code BoletoPixRequest.payment} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class BoletoPixRequestPayment {

    @JsonProperty("dueDate")
    private String dueDate;

    @JsonProperty("valueLiquid")
    private Integer valueLiquid;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    @JsonProperty("showPixOnPDF")
    private Boolean showPixOnPDF = Boolean.TRUE;

    @JsonProperty("showDocument")
    private Boolean showDocument = Boolean.TRUE;

    @JsonProperty("showImagesBase64")
    private Boolean showImagesBase64 = Boolean.TRUE;

    /**
     * Cria um {@code BoletoPixRequestPayment} vazio; preencha com os setters.
     * Já começa com o padrão da documentação em {@code showPixOnPDF}, {@code showDocument}, {@code showImagesBase64}.
     */
    public BoletoPixRequestPayment() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code dueDate}: data de vencimento do boleto ({@code AAAA-MM-DD}). É ajustada para até dois dias úteis antes da expiração do link.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code dueDate}, ou {@code null} se ausente
     */
    public String getDueDate() {
        return dueDate;
    }

    /**
     * Define o campo {@code dueDate}: data de vencimento do boleto ({@code AAAA-MM-DD}). É ajustada para até dois dias úteis antes da expiração do link.
     *
     * <p>Obrigatório na requisição.
     *
     * @param dueDate o novo valor de {@code dueDate}
     */
    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Define o campo {@code dueDate} e devolve este objeto, para encadear chamadas.
     *
     * @param dueDate o novo valor de {@code dueDate}
     * @return este objeto
     */
    public BoletoPixRequestPayment dueDate(String dueDate) {
        this.dueDate = dueDate;
        return this;
    }

    /**
     * Devolve o campo {@code valueLiquid}: valor líquido da cobrança, em centavos. Mínimo de R$ 5,00 para boleto.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code valueLiquid}, ou {@code null} se ausente
     */
    public Integer getValueLiquid() {
        return valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid}: valor líquido da cobrança, em centavos. Mínimo de R$ 5,00 para boleto.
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
    public BoletoPixRequestPayment valueLiquid(Integer valueLiquid) {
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
    public BoletoPixRequestPayment orders(List<OrderInput> orders) {
        this.orders = orders;
        return this;
    }

    /**
     * Devolve o campo {@code showPixOnPDF}: renderiza o Pix QR Code no PDF do boleto (Bolepix).
     *
     * <p>Obrigatório na requisição. Começa com <code>true</code>, o padrão da documentação.
     *
     * @return o valor de {@code showPixOnPDF}, ou {@code null} se ausente
     */
    public Boolean getShowPixOnPDF() {
        return showPixOnPDF;
    }

    /**
     * Define o campo {@code showPixOnPDF}: renderiza o Pix QR Code no PDF do boleto (Bolepix).
     *
     * <p>Obrigatório na requisição. Começa com <code>true</code>, o padrão da documentação.
     *
     * @param showPixOnPDF o novo valor de {@code showPixOnPDF}
     */
    public void setShowPixOnPDF(Boolean showPixOnPDF) {
        this.showPixOnPDF = showPixOnPDF;
    }

    /**
     * Define o campo {@code showPixOnPDF} e devolve este objeto, para encadear chamadas.
     *
     * @param showPixOnPDF o novo valor de {@code showPixOnPDF}
     * @return este objeto
     */
    public BoletoPixRequestPayment showPixOnPDF(Boolean showPixOnPDF) {
        this.showPixOnPDF = showPixOnPDF;
        return this;
    }

    /**
     * Devolve o campo {@code showDocument}: gera o PDF do boleto em URL dinâmica.
     *
     * <p>Obrigatório na requisição. Começa com <code>true</code>, o padrão da documentação.
     *
     * @return o valor de {@code showDocument}, ou {@code null} se ausente
     */
    public Boolean getShowDocument() {
        return showDocument;
    }

    /**
     * Define o campo {@code showDocument}: gera o PDF do boleto em URL dinâmica.
     *
     * <p>Obrigatório na requisição. Começa com <code>true</code>, o padrão da documentação.
     *
     * @param showDocument o novo valor de {@code showDocument}
     */
    public void setShowDocument(Boolean showDocument) {
        this.showDocument = showDocument;
    }

    /**
     * Define o campo {@code showDocument} e devolve este objeto, para encadear chamadas.
     *
     * @param showDocument o novo valor de {@code showDocument}
     * @return este objeto
     */
    public BoletoPixRequestPayment showDocument(Boolean showDocument) {
        this.showDocument = showDocument;
        return this;
    }

    /**
     * Devolve o campo {@code showImagesBase64}: retorna as imagens (boleto, QR Code Pix e QR Code do link) em base64.
     *
     * <p>Obrigatório na requisição. Começa com <code>true</code>, o padrão da documentação.
     *
     * @return o valor de {@code showImagesBase64}, ou {@code null} se ausente
     */
    public Boolean getShowImagesBase64() {
        return showImagesBase64;
    }

    /**
     * Define o campo {@code showImagesBase64}: retorna as imagens (boleto, QR Code Pix e QR Code do link) em base64.
     *
     * <p>Obrigatório na requisição. Começa com <code>true</code>, o padrão da documentação.
     *
     * @param showImagesBase64 o novo valor de {@code showImagesBase64}
     */
    public void setShowImagesBase64(Boolean showImagesBase64) {
        this.showImagesBase64 = showImagesBase64;
    }

    /**
     * Define o campo {@code showImagesBase64} e devolve este objeto, para encadear chamadas.
     *
     * @param showImagesBase64 o novo valor de {@code showImagesBase64}
     * @return este objeto
     */
    public BoletoPixRequestPayment showImagesBase64(Boolean showImagesBase64) {
        this.showImagesBase64 = showImagesBase64;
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
        BoletoPixRequestPayment other = (BoletoPixRequestPayment) o;
        return Objects.equals(dueDate, other.dueDate)
                && Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(orders, other.orders)
                && Objects.equals(showPixOnPDF, other.showPixOnPDF)
                && Objects.equals(showDocument, other.showDocument)
                && Objects.equals(showImagesBase64, other.showImagesBase64);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(dueDate, valueLiquid, orders, showPixOnPDF, showDocument, showImagesBase64);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "BoletoPixRequestPayment{"
                + "dueDate=" + dueDate
                + ", valueLiquid=" + valueLiquid
                + ", orders=" + orders
                + ", showPixOnPDF=" + showPixOnPDF
                + ", showDocument=" + showDocument
                + ", showImagesBase64=" + showImagesBase64
                + "}";
    }
}

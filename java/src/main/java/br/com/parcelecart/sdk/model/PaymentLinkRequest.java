// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Modelo {@code PaymentLinkRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code PaymentLinkRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class PaymentLinkRequest {

    @JsonProperty("valueLiquid")
    private BigDecimal valueLiquid;

    @JsonProperty("expirationDate")
    private String expirationDate;

    @JsonProperty("orders")
    private List<OrderInput> orders;

    @JsonProperty("availableLinkMethods")
    private List<LinkMethod> availableLinkMethods;

    @JsonProperty("urlRedirect")
    private String urlRedirect;

    @JsonProperty("notifications")
    private EmailNotification notifications;

    @JsonProperty("additionalInfo")
    private String additionalInfo;

    /**
     * Cria um {@code PaymentLinkRequest} vazio; preencha com os setters.
     */
    public PaymentLinkRequest() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code valueLiquid}: valor líquido da cobrança, em centavos.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code valueLiquid}, ou {@code null} se ausente
     */
    public BigDecimal getValueLiquid() {
        return valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid}: valor líquido da cobrança, em centavos.
     *
     * <p>Obrigatório na requisição.
     *
     * @param valueLiquid o novo valor de {@code valueLiquid}
     */
    public void setValueLiquid(BigDecimal valueLiquid) {
        this.valueLiquid = valueLiquid;
    }

    /**
     * Define o campo {@code valueLiquid} e devolve este objeto, para encadear chamadas.
     *
     * @param valueLiquid o novo valor de {@code valueLiquid}
     * @return este objeto
     */
    public PaymentLinkRequest valueLiquid(BigDecimal valueLiquid) {
        this.valueLiquid = valueLiquid;
        return this;
    }

    /**
     * Devolve o campo {@code expirationDate}: data de expiração do link, no formato {@code AAAA-MM-DD}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code expirationDate}, ou {@code null} se ausente
     */
    public String getExpirationDate() {
        return expirationDate;
    }

    /**
     * Define o campo {@code expirationDate}: data de expiração do link, no formato {@code AAAA-MM-DD}.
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
    public PaymentLinkRequest expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Devolve o campo {@code orders}: pedidos associados à cobrança.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code orders}, ou {@code null} se ausente
     */
    public List<OrderInput> getOrders() {
        return orders;
    }

    /**
     * Define o campo {@code orders}: pedidos associados à cobrança.
     *
     * <p>Obrigatório na requisição.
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
    public PaymentLinkRequest orders(List<OrderInput> orders) {
        this.orders = orders;
        return this;
    }

    /**
     * Devolve o campo {@code availableLinkMethods}: métodos de pagamento liberados no checkout. Se omitido, todos os métodos habilitados para o estabelecimento ficam disponíveis.
     *
     * @return o valor de {@code availableLinkMethods}, ou {@code null} se ausente
     */
    public List<LinkMethod> getAvailableLinkMethods() {
        return availableLinkMethods;
    }

    /**
     * Define o campo {@code availableLinkMethods}: métodos de pagamento liberados no checkout. Se omitido, todos os métodos habilitados para o estabelecimento ficam disponíveis.
     *
     * @param availableLinkMethods o novo valor de {@code availableLinkMethods}
     */
    public void setAvailableLinkMethods(List<LinkMethod> availableLinkMethods) {
        this.availableLinkMethods = availableLinkMethods;
    }

    /**
     * Define o campo {@code availableLinkMethods} e devolve este objeto, para encadear chamadas.
     *
     * @param availableLinkMethods o novo valor de {@code availableLinkMethods}
     * @return este objeto
     */
    public PaymentLinkRequest availableLinkMethods(List<LinkMethod> availableLinkMethods) {
        this.availableLinkMethods = availableLinkMethods;
        return this;
    }

    /**
     * Devolve o campo {@code urlRedirect}: URL para redirecionamento do cliente após o pagamento.
     *
     * @return o valor de {@code urlRedirect}, ou {@code null} se ausente
     */
    public String getUrlRedirect() {
        return urlRedirect;
    }

    /**
     * Define o campo {@code urlRedirect}: URL para redirecionamento do cliente após o pagamento.
     *
     * @param urlRedirect o novo valor de {@code urlRedirect}
     */
    public void setUrlRedirect(String urlRedirect) {
        this.urlRedirect = urlRedirect;
    }

    /**
     * Define o campo {@code urlRedirect} e devolve este objeto, para encadear chamadas.
     *
     * @param urlRedirect o novo valor de {@code urlRedirect}
     * @return este objeto
     */
    public PaymentLinkRequest urlRedirect(String urlRedirect) {
        this.urlRedirect = urlRedirect;
        return this;
    }

    /**
     * Devolve o campo {@code notifications}.
     *
     * @return o valor de {@code notifications}, ou {@code null} se ausente
     */
    public EmailNotification getNotifications() {
        return notifications;
    }

    /**
     * Define o campo {@code notifications}.
     *
     * @param notifications o novo valor de {@code notifications}
     */
    public void setNotifications(EmailNotification notifications) {
        this.notifications = notifications;
    }

    /**
     * Define o campo {@code notifications} e devolve este objeto, para encadear chamadas.
     *
     * @param notifications o novo valor de {@code notifications}
     * @return este objeto
     */
    public PaymentLinkRequest notifications(EmailNotification notifications) {
        this.notifications = notifications;
        return this;
    }

    /**
     * Devolve o campo {@code additionalInfo}: informação extra enviada na notificação ao cliente.
     *
     * @return o valor de {@code additionalInfo}, ou {@code null} se ausente
     */
    public String getAdditionalInfo() {
        return additionalInfo;
    }

    /**
     * Define o campo {@code additionalInfo}: informação extra enviada na notificação ao cliente.
     *
     * @param additionalInfo o novo valor de {@code additionalInfo}
     */
    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    /**
     * Define o campo {@code additionalInfo} e devolve este objeto, para encadear chamadas.
     *
     * @param additionalInfo o novo valor de {@code additionalInfo}
     * @return este objeto
     */
    public PaymentLinkRequest additionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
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
        PaymentLinkRequest other = (PaymentLinkRequest) o;
        return Objects.equals(valueLiquid, other.valueLiquid)
                && Objects.equals(expirationDate, other.expirationDate)
                && Objects.equals(orders, other.orders)
                && Objects.equals(availableLinkMethods, other.availableLinkMethods)
                && Objects.equals(urlRedirect, other.urlRedirect)
                && Objects.equals(notifications, other.notifications)
                && Objects.equals(additionalInfo, other.additionalInfo);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(valueLiquid, expirationDate, orders, availableLinkMethods, urlRedirect, notifications, additionalInfo);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "PaymentLinkRequest{"
                + "valueLiquid=" + valueLiquid
                + ", expirationDate=" + expirationDate
                + ", orders=" + orders
                + ", availableLinkMethods=" + availableLinkMethods
                + ", urlRedirect=" + urlRedirect
                + ", notifications=" + notifications
                + ", additionalInfo=" + additionalInfo
                + "}";
    }
}

package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.MessageResponse;
import br.com.parcelecart.sdk.model.PaymentLink;
import br.com.parcelecart.sdk.model.PaymentLinkDetail;
import br.com.parcelecart.sdk.model.PaymentLinkListResponse;
import br.com.parcelecart.sdk.model.PaymentLinkRequest;
import br.com.parcelecart.sdk.model.ReceiptPdf;
import java.util.Collections;
import java.util.Objects;

/**
 * Links de pagamento: criar, listar, consultar, gerar comprovante e cancelar.
 *
 * <p>Obtido por {@link ParceleCart#paymentLinks()}.
 */
public class PaymentLinksResource {

    private final ApiClient api;

    PaymentLinksResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Gera um link de pagamento ({@code POST /v1/payment-link}).
     *
     * <p>Atenção à unidade: {@code valueLiquid} vai em centavos na requisição e volta em reais na
     * resposta, como na documentação.
     *
     * @param request dados do link (valor em centavos, vencimento e pedidos)
     * @return o link criado, com {@code paymentUrl}
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public PaymentLink create(PaymentLinkRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.post("/v1/payment-link", request, api.type(PaymentLink.class));
    }

    /**
     * Lista links de pagamento ({@code GET /v1/payment-link/list}).
     *
     * @param params filtros e paginação; parâmetros não informados ficam fora da URL
     * @return a página de links
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public PaymentLinkListResponse list(PaymentLinkListParams params) {
        Objects.requireNonNull(params, "params é obrigatório");
        return api.get("/v1/payment-link/list", params.toQuery(), api.type(PaymentLinkListResponse.class));
    }

    /**
     * Consulta um link de pagamento ({@code GET /v1/payment-link/{idLinkPayment}}).
     *
     * @param idLinkPayment identificador do link
     * @return os detalhes do link, com pedidos e tentativas de pagamento
     * @throws br.com.parcelecart.sdk.exception.NotFoundException se o link não existir
     */
    public PaymentLinkDetail get(String idLinkPayment) {
        String id = ApiClient.pathSegment(idLinkPayment, "o id do link de pagamento");
        return api.get("/v1/payment-link/" + id, Collections.emptyMap(),
                api.type(PaymentLinkDetail.class));
    }

    /**
     * Gera o comprovante em PDF de um link pago
     * ({@code GET /v1/payment-link/receipt-pdf/{idPaymentLink}}).
     *
     * @param idPaymentLink identificador do link
     * @return a URL temporária do PDF e os dados do comprovante
     * @throws br.com.parcelecart.sdk.exception.NotFoundException se o link não existir ou ainda não
     *     estiver pago
     */
    public ReceiptPdf getReceiptPdf(String idPaymentLink) {
        String id = ApiClient.pathSegment(idPaymentLink, "o id do link de pagamento");
        return api.get("/v1/payment-link/receipt-pdf/" + id, Collections.emptyMap(),
                api.type(ReceiptPdf.class));
    }

    /**
     * Cancela um link de pagamento ({@code POST /v1/payment-link/cancel/{id}}).
     *
     * @param id identificador do link
     * @return a mensagem de confirmação da API
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public MessageResponse cancel(String id) {
        String encoded = ApiClient.pathSegment(id, "o id do link de pagamento");
        return api.post("/v1/payment-link/cancel/" + encoded, null, api.type(MessageResponse.class));
    }
}

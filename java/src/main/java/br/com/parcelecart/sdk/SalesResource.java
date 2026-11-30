package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.SaleDetail;
import br.com.parcelecart.sdk.model.SaleListResponse;
import java.util.Collections;
import java.util.Objects;

/**
 * Vendas (maquininha e link de pagamento).
 *
 * <p>Obtido por {@link ParceleCart#sales()}.
 */
public class SalesResource {

    private final ApiClient api;

    SalesResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Lista vendas ({@code GET /v1/sale/list}).
     *
     * @param params filtros e paginação; parâmetros não informados ficam fora da URL
     * @return a página de vendas
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public SaleListResponse list(SaleListParams params) {
        Objects.requireNonNull(params, "params é obrigatório");
        return api.get("/v1/sale/list", params.toQuery(), api.type(SaleListResponse.class));
    }

    /**
     * Consulta uma venda ({@code GET /v1/sale/{id}}).
     *
     * @param id identificador da venda
     * @return os detalhes da venda
     * @throws br.com.parcelecart.sdk.exception.NotFoundException se a venda não existir
     */
    public SaleDetail get(String id) {
        String encoded = ApiClient.pathSegment(id, "o id da venda");
        return api.get("/v1/sale/" + encoded, Collections.emptyMap(), api.type(SaleDetail.class));
    }
}

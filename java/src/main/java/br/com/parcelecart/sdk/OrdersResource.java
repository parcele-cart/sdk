package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.OrderUpsertRequest;
import java.util.Objects;

/**
 * Pedidos associados a links de pagamento ou vendas.
 *
 * <p>Obtido por {@link ParceleCart#orders()}.
 */
public class OrdersResource {

    private final ApiClient api;

    OrdersResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Adiciona ou atualiza pedidos de um link de pagamento ou de uma venda ({@code POST /v1/order}).
     * A API responde com corpo vazio.
     *
     * @param request alvo ({@code idTypeAllocated} e {@code typeAllocated}) e pedidos
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public void upsert(OrderUpsertRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        api.post("/v1/order", request, null);
    }
}

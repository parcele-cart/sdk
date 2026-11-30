<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\JsonBody;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\OrderUpsertRequest;

/**
 * Pedidos associados a links de pagamento ou vendas.
 *
 * @phpstan-import-type OrderUpsertRequestArray from OrderUpsertRequest
 */
final class Orders
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->orders()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Adiciona ou atualiza pedidos de um link (`PAYMENTS`) ou de uma venda
     * (`SALES`) (`POST /v1/order`). A API não devolve corpo.
     *
     * @param OrderUpsertRequest|OrderUpsertRequestArray $request
     * @throws ParceleCartException
     */
    public function upsert($request): void
    {
        $body = JsonBody::take($request, OrderUpsertRequest::class, 'orders()->upsert()');
        $this->http->request('POST', '/v1/order', [], $body);
    }
}

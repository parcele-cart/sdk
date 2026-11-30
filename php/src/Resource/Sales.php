<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\Internal\Path;
use ParceleCart\Sdk\Internal\Query;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\ListSalesParams;
use ParceleCart\Sdk\Model\SaleDetail;
use ParceleCart\Sdk\Model\SaleListResponse;

/**
 * Vendas (cartão, Pix e boleto) do estabelecimento.
 *
 * @phpstan-import-type ListSalesParamsArray from ListSalesParams
 */
final class Sales
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->sales()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Lista as vendas de um período (`GET /v1/sale/list`).
     *
     * @param ListSalesParams|ListSalesParamsArray $params
     * @throws ParceleCartException
     */
    public function list($params): SaleListResponse
    {
        $query = Query::from($params, ListSalesParams::class, 'sales()->list()');
        $result = $this->http->request('GET', '/v1/sale/list', $query);
        return SaleListResponse::fromArray(ModelData::asArray($result));
    }

    /**
     * Consulta uma venda (`GET /v1/sale/{id}`).
     *
     * @throws ParceleCartException
     */
    public function get(string $id): SaleDetail
    {
        $segment = Path::segment($id, 'o id da venda');
        $result = $this->http->request('GET', "/v1/sale/{$segment}");
        return SaleDetail::fromArray(ModelData::asArray($result));
    }
}

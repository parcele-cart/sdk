<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\JsonBody;
use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\Internal\Path;
use ParceleCart\Sdk\Internal\Query;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\ListPaymentLinksParams;
use ParceleCart\Sdk\Model\MessageResponse;
use ParceleCart\Sdk\Model\PaymentLink;
use ParceleCart\Sdk\Model\PaymentLinkDetail;
use ParceleCart\Sdk\Model\PaymentLinkListResponse;
use ParceleCart\Sdk\Model\PaymentLinkRequest;
use ParceleCart\Sdk\Model\ReceiptPdf;

/**
 * Links de pagamento.
 *
 * @phpstan-import-type PaymentLinkRequestArray from PaymentLinkRequest
 * @phpstan-import-type ListPaymentLinksParamsArray from ListPaymentLinksParams
 */
final class PaymentLinks
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->paymentLinks()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Cria um link de pagamento (`POST /v1/payment-link`). `valueLiquid` em centavos.
     *
     * @param PaymentLinkRequest|PaymentLinkRequestArray $request
     * @throws ParceleCartException
     */
    public function create($request): PaymentLink
    {
        $body = JsonBody::take($request, PaymentLinkRequest::class, 'paymentLinks()->create()');
        $result = $this->http->request('POST', '/v1/payment-link', [], $body);
        return PaymentLink::fromArray(ModelData::asArray($result));
    }

    /**
     * Lista os links de pagamento de um período (`GET /v1/payment-link/list`).
     *
     * @param ListPaymentLinksParams|ListPaymentLinksParamsArray $params
     * @throws ParceleCartException
     */
    public function list($params): PaymentLinkListResponse
    {
        $query = Query::from($params, ListPaymentLinksParams::class, 'paymentLinks()->list()');
        $result = $this->http->request('GET', '/v1/payment-link/list', $query);
        return PaymentLinkListResponse::fromArray(ModelData::asArray($result));
    }

    /**
     * Consulta um link de pagamento, com pedidos e tentativas (`GET /v1/payment-link/{idLinkPayment}`).
     *
     * @throws ParceleCartException
     */
    public function get(string $idLinkPayment): PaymentLinkDetail
    {
        $id = Path::segment($idLinkPayment, 'o id do link de pagamento');
        $result = $this->http->request('GET', "/v1/payment-link/{$id}");
        return PaymentLinkDetail::fromArray(ModelData::asArray($result));
    }

    /**
     * Comprovante do link pago (`GET /v1/payment-link/receipt-pdf/{idPaymentLink}`).
     *
     * @throws ParceleCartException
     */
    public function getReceiptPdf(string $idPaymentLink): ReceiptPdf
    {
        $id = Path::segment($idPaymentLink, 'o id do link de pagamento');
        $result = $this->http->request('GET', "/v1/payment-link/receipt-pdf/{$id}");
        return ReceiptPdf::fromArray(ModelData::asArray($result));
    }

    /**
     * Cancela um link de pagamento pendente (`POST /v1/payment-link/cancel/{id}`).
     *
     * @throws ParceleCartException
     */
    public function cancel(string $id): MessageResponse
    {
        $segment = Path::segment($id, 'o id do link de pagamento');
        $result = $this->http->request('POST', "/v1/payment-link/cancel/{$segment}");
        return MessageResponse::fromArray(ModelData::asArray($result));
    }
}

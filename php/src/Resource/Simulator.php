<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\JsonBody;
use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\FeeSimulationRequest;
use ParceleCart\Sdk\Model\FeeSimulationResult;

/**
 * Simulador de taxas.
 *
 * @phpstan-import-type FeeSimulationRequestArray from FeeSimulationRequest
 */
final class Simulator
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->simulator()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Simula as condições de pagamento (crédito por parcela, débito e Pix) para
     * um valor (`POST /v1/simulator/consult-payment-fees`).
     *
     * @param FeeSimulationRequest|FeeSimulationRequestArray $request
     * @throws ParceleCartException
     */
    public function consultPaymentFees($request): FeeSimulationResult
    {
        $body = JsonBody::take($request, FeeSimulationRequest::class, 'simulator()->consultPaymentFees()');
        $result = $this->http->request('POST', '/v1/simulator/consult-payment-fees', [], $body);
        return FeeSimulationResult::fromArray(ModelData::asArray($result));
    }
}

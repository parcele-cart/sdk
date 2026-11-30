<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Resource;

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\JsonBody;
use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Model\BolepixResult;
use ParceleCart\Sdk\Model\BoletoPixRequest;
use ParceleCart\Sdk\Model\CreditCardChargeRequest;
use ParceleCart\Sdk\Model\CreditCardChargeResult;
use ParceleCart\Sdk\Model\PixQrCodeRequest;
use ParceleCart\Sdk\Model\PixQrCodeResult;

/**
 * Cobranças: cartão de crédito, Pix QR Code e Bolepix.
 *
 * O resultado de negócio (aprovado, recusado, `errors`) vem no corpo da
 * resposta e é devolvido, não lançado. Exceção só para resposta HTTP fora de 2xx.
 *
 * @phpstan-import-type BoletoPixRequestArray from BoletoPixRequest
 * @phpstan-import-type PixQrCodeRequestArray from PixQrCodeRequest
 * @phpstan-import-type CreditCardChargeRequestArray from CreditCardChargeRequest
 */
final class Charges
{
    private Requester $http;

    /**
     * @internal Use `$parcelecart->charges()`.
     */
    public function __construct(Requester $http)
    {
        $this->http = $http;
    }

    /**
     * Gera um Bolepix (boleto com Pix) para um link (`POST /v1/payment-link/add-payment-boleto-pix`).
     *
     * @param BoletoPixRequest|BoletoPixRequestArray $request
     * @throws ParceleCartException
     */
    public function createBoletoPix($request): BolepixResult
    {
        $body = JsonBody::take($request, BoletoPixRequest::class, 'charges()->createBoletoPix()');
        $result = $this->http->request('POST', '/v1/payment-link/add-payment-boleto-pix', [], $body);
        return BolepixResult::fromArray(ModelData::asArray($result));
    }

    /**
     * Gera o Pix QR Code de um link (`POST /v1/payment/pix-qrcode/generate`).
     *
     * @param PixQrCodeRequest|PixQrCodeRequestArray $request
     * @throws ParceleCartException
     */
    public function generatePixQrCode($request): PixQrCodeResult
    {
        $body = JsonBody::take($request, PixQrCodeRequest::class, 'charges()->generatePixQrCode()');
        $result = $this->http->request('POST', '/v1/payment/pix-qrcode/generate', [], $body);
        return PixQrCodeResult::fromArray(ModelData::asArray($result));
    }

    /**
     * Cria o link e cobra no cartão de crédito numa chamada só
     * (`POST /v1/payment/credit-card/pay`). `valueBrute` em centavos.
     *
     * Recebe os dados do cartão: chame só do seu servidor e nunca registre o
     * corpo em log. Esta chamada nunca é repetida automaticamente, para não
     * cobrar duas vezes.
     *
     * @param CreditCardChargeRequest|CreditCardChargeRequestArray $request
     * @throws ParceleCartException
     */
    public function payWithCreditCard($request): CreditCardChargeResult
    {
        $body = JsonBody::take($request, CreditCardChargeRequest::class, 'charges()->payWithCreditCard()');
        $result = $this->http->request('POST', '/v1/payment/credit-card/pay', [], $body);
        return CreditCardChargeResult::fromArray(ModelData::asArray($result));
    }
}

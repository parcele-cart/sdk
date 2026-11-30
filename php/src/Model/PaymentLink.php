<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Link de pagamento criado.
 *
 * Monte com `new PaymentLink()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkArray`). Origem: `components.schemas.PaymentLink`.
 *
 * @phpstan-import-type QrCodeArray from QrCode
 * @phpstan-type PaymentLinkArray array{
 *     id?: string|null,
 *     valueLiquid?: int|float|null,
 *     expirationDate?: string|null,
 *     paymentUrl?: string|null,
 *     availableLinkMethods?: string|null,
 *     status?: PaymentLinkStatus::*|null,
 *     urlRedirect?: string|null,
 *     qrCode?: QrCode|QrCodeArray|null
 * }
 */
final class PaymentLink implements ModelInterface
{
    /**
     * Identificador do link de pagamento.
     */
    public ?string $id = null;

    /**
     * Valor líquido da cobrança, em reais.
     *
     * @var int|float|null
     */
    public $valueLiquid;

    /**
     * Data de expiração do link (`AAAA-MM-DD`).
     */
    public ?string $expirationDate = null;

    /**
     * URL pública do checkout.
     */
    public ?string $paymentUrl = null;

    /**
     * Métodos liberados, separados por vírgula (ex.: `CARD,PIX_QR_CODE,BOLETO`).
     */
    public ?string $availableLinkMethods = null;

    /**
     * Status do link de pagamento.
     *
     * Valores em {@see PaymentLinkStatus}.
     *
     * @var PaymentLinkStatus::*|null
     */
    public ?string $status = null;

    /**
     * URL de redirecionamento pós-pagamento.
     *
     * Pode vir `null`.
     */
    public ?string $urlRedirect = null;

    public ?QrCode $qrCode = null;

    /**
     * Monta o objeto a partir de um array no formato da API (por exemplo, o JSON da
     * resposta já decodificado). Campos desconhecidos são ignorados.
     *
     * @param array<mixed> $data
     * @return static
     */
    public static function fromArray(array $data): self
    {
        $model = new self();
        $model->id = ModelData::string($data, 'id');
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->expirationDate = ModelData::string($data, 'expirationDate');
        $model->paymentUrl = ModelData::string($data, 'paymentUrl');
        $model->availableLinkMethods = ModelData::string($data, 'availableLinkMethods');
        /** @var PaymentLinkStatus::*|null $value */
        $value = ModelData::string($data, 'status');
        $model->status = $value;
        $model->urlRedirect = ModelData::string($data, 'urlRedirect');
        $model->qrCode = ModelData::object($data, 'qrCode', QrCode::class);
        return $model;
    }

    /**
     * Converte para array no formato da API. Campos nulos ficam de fora.
     *
     * @return array<string, mixed>
     */
    public function toArray(): array
    {
        return ModelData::withoutNulls([
            'id' => $this->id,
            'valueLiquid' => $this->valueLiquid,
            'expirationDate' => $this->expirationDate,
            'paymentUrl' => $this->paymentUrl,
            'availableLinkMethods' => $this->availableLinkMethods,
            'status' => $this->status,
            'urlRedirect' => $this->urlRedirect,
            'qrCode' => $this->qrCode !== null ? $this->qrCode->toArray() : null,
        ]);
    }

    /**
     * @return array<string, mixed>
     */
    public function jsonSerialize(): array
    {
        return $this->toArray();
    }
}

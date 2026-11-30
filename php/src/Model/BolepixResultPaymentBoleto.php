<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPaymentBoleto()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentBoletoArray`). Origem: `components.schemas.BolepixResult.properties.payment.properties.boleto`.
 *
 * @phpstan-type BolepixResultPaymentBoletoArray array{
 *     transactionId?: string|null,
 *     status?: string|null,
 *     bankEmissor?: string|null,
 *     bankLine?: string|null,
 *     bankNumber?: string|null,
 *     bankAgency?: string|null,
 *     bankAccount?: string|null,
 *     barCode?: string|null,
 *     bankAssignor?: string|null,
 *     amount?: int|float|null,
 *     boletoInstructions?: list<string>|null
 * }
 */
final class BolepixResultPaymentBoleto implements ModelInterface
{
    public ?string $transactionId = null;

    public ?string $status = null;

    public ?string $bankEmissor = null;

    /**
     * Linha digitável.
     */
    public ?string $bankLine = null;

    public ?string $bankNumber = null;

    public ?string $bankAgency = null;

    public ?string $bankAccount = null;

    /**
     * Código de barras.
     */
    public ?string $barCode = null;

    public ?string $bankAssignor = null;

    /**
     * @var int|float|null
     */
    public $amount;

    /**
     * @var list<string>|null
     */
    public ?array $boletoInstructions = null;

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
        $model->transactionId = ModelData::string($data, 'transactionId');
        $model->status = ModelData::string($data, 'status');
        $model->bankEmissor = ModelData::string($data, 'bankEmissor');
        $model->bankLine = ModelData::string($data, 'bankLine');
        $model->bankNumber = ModelData::string($data, 'bankNumber');
        $model->bankAgency = ModelData::string($data, 'bankAgency');
        $model->bankAccount = ModelData::string($data, 'bankAccount');
        $model->barCode = ModelData::string($data, 'barCode');
        $model->bankAssignor = ModelData::string($data, 'bankAssignor');
        $model->amount = ModelData::number($data, 'amount');
        $model->boletoInstructions = ModelData::stringList($data, 'boletoInstructions');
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
            'transactionId' => $this->transactionId,
            'status' => $this->status,
            'bankEmissor' => $this->bankEmissor,
            'bankLine' => $this->bankLine,
            'bankNumber' => $this->bankNumber,
            'bankAgency' => $this->bankAgency,
            'bankAccount' => $this->bankAccount,
            'barCode' => $this->barCode,
            'bankAssignor' => $this->bankAssignor,
            'amount' => $this->amount,
            'boletoInstructions' => $this->boletoInstructions,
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

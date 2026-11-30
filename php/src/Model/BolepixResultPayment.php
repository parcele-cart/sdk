<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BolepixResultPayment()` e preencha as propriedades, ou use a forma em array
 * (`BolepixResultPaymentArray`). Origem: `components.schemas.BolepixResult.properties.payment`.
 *
 * @phpstan-import-type BolepixResultPaymentBoletoArray from BolepixResultPaymentBoleto
 * @phpstan-import-type BolepixResultPaymentDebtorArray from BolepixResultPaymentDebtor
 * @phpstan-import-type BolepixResultPaymentPixArray from BolepixResultPaymentPix
 * @phpstan-import-type BolepixResultPaymentReceiverArray from BolepixResultPaymentReceiver
 * @phpstan-type BolepixResultPaymentArray array{
 *     debtor?: BolepixResultPaymentDebtor|BolepixResultPaymentDebtorArray|null,
 *     receiver?: BolepixResultPaymentReceiver|BolepixResultPaymentReceiverArray|null,
 *     pix?: BolepixResultPaymentPix|BolepixResultPaymentPixArray|null,
 *     boleto?: BolepixResultPaymentBoleto|BolepixResultPaymentBoletoArray|null
 * }
 */
final class BolepixResultPayment implements ModelInterface
{
    public ?BolepixResultPaymentDebtor $debtor = null;

    public ?BolepixResultPaymentReceiver $receiver = null;

    public ?BolepixResultPaymentPix $pix = null;

    public ?BolepixResultPaymentBoleto $boleto = null;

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
        $model->debtor = ModelData::object($data, 'debtor', BolepixResultPaymentDebtor::class);
        $model->receiver = ModelData::object($data, 'receiver', BolepixResultPaymentReceiver::class);
        $model->pix = ModelData::object($data, 'pix', BolepixResultPaymentPix::class);
        $model->boleto = ModelData::object($data, 'boleto', BolepixResultPaymentBoleto::class);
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
            'debtor' => $this->debtor !== null ? $this->debtor->toArray() : null,
            'receiver' => $this->receiver !== null ? $this->receiver->toArray() : null,
            'pix' => $this->pix !== null ? $this->pix->toArray() : null,
            'boleto' => $this->boleto !== null ? $this->boleto->toArray() : null,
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

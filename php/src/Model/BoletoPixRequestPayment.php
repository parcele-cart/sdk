<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new BoletoPixRequestPayment()` e preencha as propriedades, ou use a forma em array
 * (`BoletoPixRequestPaymentArray`). Origem: `components.schemas.BoletoPixRequest.properties.payment`.
 *
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type BoletoPixRequestPaymentArray array{
 *     dueDate: string,
 *     valueLiquid: int,
 *     orders?: list<OrderInput|OrderInputArray>|null,
 *     showPixOnPDF: bool,
 *     showDocument: bool,
 *     showImagesBase64: bool
 * }
 */
final class BoletoPixRequestPayment implements ModelInterface
{
    /**
     * Data de vencimento do boleto (`AAAA-MM-DD`). É ajustada para até dois dias úteis antes
     * da expiração do link.
     *
     * Obrigatório.
     */
    public ?string $dueDate = null;

    /**
     * Valor líquido da cobrança, em centavos. Mínimo de R$ 5,00 para boleto.
     *
     * Obrigatório.
     */
    public ?int $valueLiquid = null;

    /**
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

    /**
     * Renderiza o Pix QR Code no PDF do boleto (Bolepix).
     *
     * Obrigatório. Padrão na API: `true`.
     */
    public ?bool $showPixOnPDF = null;

    /**
     * Gera o PDF do boleto em URL dinâmica.
     *
     * Obrigatório. Padrão na API: `true`.
     */
    public ?bool $showDocument = null;

    /**
     * Retorna as imagens (boleto, QR Code Pix e QR Code do link) em base64.
     *
     * Obrigatório. Padrão na API: `true`.
     */
    public ?bool $showImagesBase64 = null;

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
        $model->dueDate = ModelData::string($data, 'dueDate');
        $model->valueLiquid = ModelData::int($data, 'valueLiquid');
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
        $model->showPixOnPDF = ModelData::bool($data, 'showPixOnPDF');
        $model->showDocument = ModelData::bool($data, 'showDocument');
        $model->showImagesBase64 = ModelData::bool($data, 'showImagesBase64');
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
            'dueDate' => $this->dueDate,
            'valueLiquid' => $this->valueLiquid,
            'orders' => ModelData::listToArray($this->orders),
            'showPixOnPDF' => $this->showPixOnPDF,
            'showDocument' => $this->showDocument,
            'showImagesBase64' => $this->showImagesBase64,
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

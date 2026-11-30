<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new PaymentLinkRequest()` e preencha as propriedades, ou use a forma em array
 * (`PaymentLinkRequestArray`). Origem: `components.schemas.PaymentLinkRequest`.
 *
 * @phpstan-import-type EmailNotificationArray from EmailNotification
 * @phpstan-import-type OrderInputArray from OrderInput
 * @phpstan-type PaymentLinkRequestArray array{
 *     valueLiquid: int|float,
 *     expirationDate: string,
 *     orders: list<OrderInput|OrderInputArray>,
 *     availableLinkMethods?: list<LinkMethod::*>|null,
 *     urlRedirect?: string|null,
 *     notifications?: EmailNotification|EmailNotificationArray|null,
 *     additionalInfo?: string|null
 * }
 */
final class PaymentLinkRequest implements ModelInterface
{
    /**
     * Valor líquido da cobrança, em centavos.
     *
     * Obrigatório.
     *
     * @var int|float|null
     */
    public $valueLiquid;

    /**
     * Data de expiração do link, no formato `AAAA-MM-DD`.
     *
     * Obrigatório.
     */
    public ?string $expirationDate = null;

    /**
     * Pedidos associados à cobrança.
     *
     * Obrigatório.
     *
     * @var list<OrderInput>|null
     */
    public ?array $orders = null;

    /**
     * Métodos de pagamento liberados no checkout. Se omitido, todos os métodos habilitados
     * para o estabelecimento ficam disponíveis.
     *
     * Valores em {@see LinkMethod}.
     *
     * @var list<LinkMethod::*>|null
     */
    public ?array $availableLinkMethods = null;

    /**
     * URL para redirecionamento do cliente após o pagamento.
     */
    public ?string $urlRedirect = null;

    /**
     * Notificação por e-mail do link de pagamento.
     */
    public ?EmailNotification $notifications = null;

    /**
     * Informação extra enviada na notificação ao cliente.
     */
    public ?string $additionalInfo = null;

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
        $model->valueLiquid = ModelData::number($data, 'valueLiquid');
        $model->expirationDate = ModelData::string($data, 'expirationDate');
        $model->orders = ModelData::objectList($data, 'orders', OrderInput::class);
        /** @var list<LinkMethod::*>|null $values */
        $values = ModelData::stringList($data, 'availableLinkMethods');
        $model->availableLinkMethods = $values;
        $model->urlRedirect = ModelData::string($data, 'urlRedirect');
        $model->notifications = ModelData::object($data, 'notifications', EmailNotification::class);
        $model->additionalInfo = ModelData::string($data, 'additionalInfo');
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
            'valueLiquid' => $this->valueLiquid,
            'expirationDate' => $this->expirationDate,
            'orders' => ModelData::listToArray($this->orders),
            'availableLinkMethods' => $this->availableLinkMethods,
            'urlRedirect' => $this->urlRedirect,
            'notifications' => $this->notifications !== null ? $this->notifications->toArray() : null,
            'additionalInfo' => $this->additionalInfo,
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

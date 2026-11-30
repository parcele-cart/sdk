<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Notificação por e-mail do link de pagamento.
 *
 * Monte com `new EmailNotification()` e preencha as propriedades, ou use a forma em array
 * (`EmailNotificationArray`). Origem: `components.schemas.EmailNotification`.
 *
 * @phpstan-import-type EmailNotificationEmailArray from EmailNotificationEmail
 * @phpstan-type EmailNotificationArray array{
 *     email?: EmailNotificationEmail|EmailNotificationEmailArray|null
 * }
 */
final class EmailNotification implements ModelInterface
{
    public ?EmailNotificationEmail $email = null;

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
        $model->email = ModelData::object($data, 'email', EmailNotificationEmail::class);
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
            'email' => $this->email !== null ? $this->email->toArray() : null,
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

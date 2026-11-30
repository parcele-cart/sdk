<?php

// Gerado por php/scripts/generate-models.php a partir de openapi/openapi.json. Não edite à mão.

declare(strict_types=1);

namespace ParceleCart\Sdk\Model;

use ParceleCart\Sdk\Internal\ModelData;
use ParceleCart\Sdk\ModelInterface;

/**
 * Monte com `new EmailNotificationEmail()` e preencha as propriedades, ou use a forma em array
 * (`EmailNotificationEmailArray`). Origem: `components.schemas.EmailNotification.properties.email`.
 *
 * @phpstan-type EmailNotificationEmailArray array{
 *     to?: list<string>|null,
 *     cc?: list<string>|null
 * }
 */
final class EmailNotificationEmail implements ModelInterface
{
    /**
     * Destinatários.
     *
     * @var list<string>|null
     */
    public ?array $to = null;

    /**
     * Cópias.
     *
     * @var list<string>|null
     */
    public ?array $cc = null;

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
        $model->to = ModelData::stringList($data, 'to');
        $model->cc = ModelData::stringList($data, 'cc');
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
            'to' => $this->to,
            'cc' => $this->cc,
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

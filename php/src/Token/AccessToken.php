<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Token;

/**
 * Token de acesso (JWT) e o momento em que vence.
 *
 * O valor fica guardado fora das propriedades: não aparece em var_dump(),
 * print_r(), var_export() nem json_encode(). serialize() inclui o valor, para
 * um {@see TokenStoreInterface} poder guardar o objeto num cache.
 */
final class AccessToken
{
    /** @var \Closure(): string */
    private \Closure $value;
    private int $expiresAt;

    /**
     * @param string $value O token JWT.
     * @param int $expiresAt Quando vence, em segundos desde 1970 (timestamp Unix).
     */
    public function __construct(string $value, int $expiresAt)
    {
        if ($value === '') {
            throw new \InvalidArgumentException('O token não pode ser vazio.');
        }
        $this->value = static function () use ($value): string {
            return $value;
        };
        $this->expiresAt = $expiresAt;
    }

    /**
     * O token JWT, para o cabeçalho `Authorization: Bearer <token>`.
     */
    public function getValue(): string
    {
        return ($this->value)();
    }

    /**
     * Quando vence, em segundos desde 1970 (timestamp Unix).
     */
    public function getExpiresAt(): int
    {
        return $this->expiresAt;
    }

    /**
     * Indica se ainda vale por mais de `$marginSeconds` segundos.
     */
    public function isValid(int $marginSeconds = 0, ?int $now = null): bool
    {
        return ($now ?? time()) < $this->expiresAt - $marginSeconds;
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return ['value' => '***', 'expiresAt' => $this->expiresAt];
    }

    /**
     * Serializa com o valor, para caches que guardam objetos (PSR-16, APCu).
     * Atenção: o resultado contém o token.
     *
     * @return array{value: string, expiresAt: int}
     */
    public function __serialize(): array
    {
        return ['value' => $this->getValue(), 'expiresAt' => $this->expiresAt];
    }

    /**
     * @param array<mixed> $data
     */
    public function __unserialize(array $data): void
    {
        $value = isset($data['value']) && is_string($data['value']) ? $data['value'] : '';
        $this->value = static function () use ($value): string {
            return $value;
        };
        $this->expiresAt = isset($data['expiresAt']) && is_int($data['expiresAt']) ? $data['expiresAt'] : 0;
    }
}

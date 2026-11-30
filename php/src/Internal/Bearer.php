<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

/**
 * Token pronto para o cabeçalho `Authorization`, no caminho até o transporte.
 * Uso interno do SDK.
 *
 * Aparece nos argumentos da pilha de chamadas de uma exceção, então nunca
 * mostra o valor: nem em var_dump()/print_r(), nem em var_export(), nem em
 * serialize().
 *
 * @internal
 */
final class Bearer
{
    /** @var \Closure(): string */
    private \Closure $value;

    public function __construct(string $value)
    {
        $this->value = static function () use ($value): string {
            return $value;
        };
    }

    public function getValue(): string
    {
        return ($this->value)();
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return ['value' => '***'];
    }

    /**
     * @return array<string, mixed>
     */
    public function __serialize(): array
    {
        return ['value' => '***'];
    }

    /**
     * @param array<mixed> $data
     */
    public function __unserialize(array $data): void
    {
        $this->value = static function (): string {
            return '';
        };
    }
}

<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Token;

/**
 * Guarda o token em memória, enquanto o objeto existir. É o padrão.
 *
 * Para reaproveitar o mesmo login em vários clientes do mesmo processo, passe
 * a mesma instância na opção `tokenStore` de cada um.
 */
final class InMemoryTokenStore implements TokenStoreInterface
{
    /** @var array<string, AccessToken> */
    private array $tokens = [];

    public function get(string $key): ?AccessToken
    {
        return $this->tokens[$key] ?? null;
    }

    public function set(string $key, AccessToken $token): void
    {
        $this->tokens[$key] = $token;
    }

    public function delete(string $key): void
    {
        unset($this->tokens[$key]);
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return ['tokens' => count($this->tokens)];
    }
}

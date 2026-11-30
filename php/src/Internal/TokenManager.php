<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

use ParceleCart\Sdk\Token\AccessToken;
use ParceleCart\Sdk\Token\SharedTokenStoreInterface;
use ParceleCart\Sdk\Token\TokenStoreInterface;

/**
 * Pega o token no armazenamento e faz o login quando precisa. Uso interno do SDK.
 *
 * @internal
 */
final class TokenManager
{
    /** Renova antes de vencer, para a chamada não chegar com o token no limite. */
    private const RENEW_MARGIN = 60;

    /** Validade quando o token não traz `exp` legível (240 minutos, como na documentação). */
    private const DEFAULT_LIFETIME = 240 * 60;

    private TokenStoreInterface $store;
    private string $key;
    /** @var \Closure(): string */
    private \Closure $login;

    /**
     * @param \Closure(): string $login Faz o login e devolve o token.
     */
    public function __construct(TokenStoreInterface $store, string $key, \Closure $login)
    {
        $this->store = $store;
        $this->key = $key;
        $this->login = $login;
    }

    /**
     * Devolve um token válido, fazendo login se não houver ou se faltar menos de 60 s para vencer.
     */
    public function getBearer(): Bearer
    {
        $current = $this->store->get($this->key);
        if ($current !== null && $current->isValid(self::RENEW_MARGIN)) {
            return new Bearer($current->getValue());
        }
        // Armazenamento compartilhado entre processos: um login por vez, e quem
        // esperava reaproveita o token novo (ou o erro do login que falhou).
        $token = $this->store instanceof SharedTokenStoreInterface
            ? $this->store->synchronizeLogin($this->key, function (): AccessToken {
                return $this->renew();
            })
            : $this->renew();
        return new Bearer($token->getValue());
    }

    /**
     * Descarta o token recusado pela API (só se ainda for o guardado).
     */
    public function invalidate(Bearer $rejected): void
    {
        if ($this->store instanceof SharedTokenStoreInterface) {
            // Comparar e apagar numa operação só: não apaga o token novo que outro processo gravou.
            $this->store->deleteIfSame($this->key, new AccessToken($rejected->getValue(), 0));
            return;
        }
        $current = $this->store->get($this->key);
        if ($current !== null && hash_equals($current->getValue(), $rejected->getValue())) {
            $this->store->delete($this->key);
        }
    }

    /**
     * Confere de novo o token (outro processo pode ter acabado de renovar) e,
     * se ainda precisar, faz o login e grava.
     */
    private function renew(): AccessToken
    {
        $current = $this->store->get($this->key);
        if ($current !== null && $current->isValid(self::RENEW_MARGIN)) {
            return $current;
        }
        $value = ($this->login)();
        $token = new AccessToken($value, Jwt::expiresAt($value) ?? time() + self::DEFAULT_LIFETIME);
        $this->store->set($this->key, $token);
        return $token;
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return ['store' => get_class($this->store), 'key' => $this->key];
    }
}

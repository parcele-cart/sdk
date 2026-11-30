<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Token;

/**
 * Onde o cliente guarda o token entre as chamadas.
 *
 * O padrão é {@see InMemoryTokenStore}: o token vive enquanto o objeto do
 * cliente existir. No PHP-FPM cada requisição web cria um cliente novo, então
 * use {@see FileTokenStore} ou implemente esta interface sobre o seu cache
 * (Redis, APCu, PSR-16) para reaproveitar o token entre requisições.
 *
 * A chave já vem pronta (só letras, números e `_`, segura para PSR-16) e
 * muda com a URL da API e o `clientId`. O token vale por até 240 minutos.
 */
interface TokenStoreInterface
{
    /**
     * Devolve o token guardado nesta chave, ou null se não houver.
     * Pode devolver um token vencido: o cliente confere a validade.
     */
    public function get(string $key): ?AccessToken;

    /**
     * Guarda o token nesta chave (substitui o anterior).
     */
    public function set(string $key, AccessToken $token): void;

    /**
     * Apaga o token desta chave (a API recusou o token).
     */
    public function delete(string $key): void;
}

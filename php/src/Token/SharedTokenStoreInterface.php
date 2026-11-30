<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Token;

/**
 * Armazenamento compartilhado entre processos (opcional).
 *
 * Quando o `tokenStore` implementa esta interface, como o
 * {@see FileTokenStore}, vários processos do PHP-FPM com o token vencido
 * fazem **um** login só, e um processo nunca apaga o token novo que outro
 * acabou de gravar.
 *
 * Quem implementa só {@see TokenStoreInterface} continua funcionando: cada
 * processo faz o próprio login quando o token vence.
 */
interface SharedTokenStoreInterface extends TokenStoreInterface
{
    /**
     * Apaga o token da chave só se ainda for o mesmo valor de `$rejected`,
     * numa operação atômica (comparar e apagar sob a mesma trava).
     */
    public function deleteIfSame(string $key, AccessToken $rejected): void;

    /**
     * Roda `$renew` com uma trava exclusiva da chave, entre processos: um
     * login por vez. `$renew` confere de novo o token guardado (outro processo
     * pode ter acabado de renovar) e, se preciso, faz o login e grava.
     *
     * Login com falha é compartilhado: quem estava esperando a trava enquanto
     * outro processo falhava recebe o mesmo erro, sem fazer outro login. Do
     * erro só se guardam o status e as mensagens da API, por pouco tempo.
     *
     * @param \Closure(): AccessToken $renew
     */
    public function synchronizeLogin(string $key, \Closure $renew): AccessToken;
}

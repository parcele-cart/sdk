<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Http;

/**
 * Envia uma requisição HTTP e devolve a resposta.
 *
 * O padrão é {@see CurlTransport}. Implemente esta interface para usar outro
 * cliente HTTP (por exemplo, um adaptador PSR-18) ou para testes.
 */
interface TransportInterface
{
    /**
     * Envia a requisição e devolve a resposta, qualquer que seja o status HTTP
     * (inclusive 4xx e 5xx: quem interpreta é o SDK).
     *
     * Respeite `Request::getTimeout()` e verifique o certificado TLS.
     *
     * @throws TransportException Quando não houve resposta: falha de rede ou tempo esgotado.
     */
    public function send(Request $request): Response;
}

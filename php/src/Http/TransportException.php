<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Http;

/**
 * Falha de rede ou tempo esgotado: a requisição não teve resposta.
 *
 * Lançada pelo transporte; o SDK a converte em
 * {@see \ParceleCart\Sdk\Exception\ConnectionException}.
 */
final class TransportException extends \RuntimeException
{
    private bool $timeout;

    public function __construct(string $message, bool $timeout = false, ?\Throwable $previous = null)
    {
        parent::__construct($message, 0, $previous);
        $this->timeout = $timeout;
    }

    /**
     * Indica se a falha foi por tempo esgotado.
     */
    public function isTimeout(): bool
    {
        return $this->timeout;
    }
}

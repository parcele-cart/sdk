<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Exception;

/**
 * Não houve resposta da API: falha de rede ou tempo esgotado (getStatus() é 0).
 */
final class ConnectionException extends ParceleCartException
{
}

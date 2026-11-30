<?php

declare(strict_types=1);

namespace ParceleCart\Sdk;

/**
 * Ambientes da API, para a opção `environment` do cliente.
 *
 * | Ambiente | Endereço |
 * |---|---|
 * | `sandbox` | `https://api-sandbox.parcelecart.com.br` |
 * | `production` | `https://api.parcelecart.com.br` |
 */
final class Environment
{
    /** Para testar. */
    public const SANDBOX = 'sandbox';

    /** Para valer. */
    public const PRODUCTION = 'production';

    private function __construct()
    {
    }
}

<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Support;

/**
 * Cenários E: reconhece produção pelo host da URL, não por comparação de texto
 * (veja "Transporte seguro" no CONTRIBUTING.md).
 */
final class ProductionGuard
{
    public const PRODUCTION_HOST = 'api.parcelecart.com.br';

    private function __construct()
    {
    }

    /**
     * Produção quando `PARCELECART_ENVIRONMENT=production` ou quando o host da
     * `PARCELECART_BASE_URL` (minúsculas, sem porta, sem ponto final) é o de
     * produção. URL que não dá para interpretar, ou sem host, conta como
     * produção (na dúvida, recusa).
     */
    public static function isProduction(string $environment, string $baseUrl): bool
    {
        if (strtolower(trim($environment)) === 'production') {
            return true;
        }
        $url = trim($baseUrl);
        if ($url === '') {
            return false;
        }
        $host = parse_url($url, PHP_URL_HOST);
        if (!is_string($host) || $host === '') {
            return true;
        }
        return rtrim(strtolower($host), '.') === self::PRODUCTION_HOST;
    }
}

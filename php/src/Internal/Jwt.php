<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

/**
 * Leitura do `exp` de um JWT, sem validar a assinatura. Uso interno do SDK.
 *
 * @internal
 */
final class Jwt
{
    private function __construct()
    {
    }

    /**
     * Momento em que o token vence (segundos desde 1970), ou null se não der para ler.
     */
    public static function expiresAt(string $token): ?int
    {
        $parts = explode('.', $token);
        if (count($parts) < 2 || $parts[1] === '') {
            return null;
        }
        $base64 = strtr($parts[1], '-_', '+/');
        $padding = (4 - strlen($base64) % 4) % 4;
        $json = base64_decode($base64 . str_repeat('=', $padding), true);
        if ($json === false) {
            return null;
        }
        $claims = json_decode($json, true);
        if (!is_array($claims)) {
            return null;
        }
        $exp = $claims['exp'] ?? null;
        if (is_int($exp)) {
            return $exp;
        }
        if (is_float($exp) && is_finite($exp)) {
            return (int) floor($exp);
        }
        return null;
    }
}

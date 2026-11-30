<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Support;

/**
 * Respostas de exemplo em ../fixtures (as mesmas de todas as linguagens).
 */
final class Fixtures
{
    /**
     * @return mixed
     */
    public static function load(string $name)
    {
        $path = dirname(__DIR__, 3) . '/fixtures/' . $name . '.json';
        $content = file_get_contents($path);
        if ($content === false) {
            throw new \RuntimeException("Fixture não encontrada: {$path}");
        }
        return json_decode($content, true, 512, JSON_THROW_ON_ERROR);
    }

    /**
     * @return array<string, mixed>
     */
    public static function object(string $name): array
    {
        $data = self::load($name);
        if (!is_array($data)) {
            throw new \RuntimeException("Fixture {$name} não é um objeto.");
        }
        return $data;
    }

    public static function token(string $name = 'auth-login'): string
    {
        $token = self::object($name)['token'] ?? null;
        if (!is_string($token)) {
            throw new \RuntimeException("Fixture {$name} sem token.");
        }
        return $token;
    }

    /**
     * JWT falso com `exp` em segundos (o SDK não confere a assinatura).
     */
    public static function jwt(string $subject, int $expiresAt): string
    {
        $part = static function (array $value): string {
            return rtrim(strtr(base64_encode((string) json_encode($value)), '+/', '-_'), '=');
        };
        return $part(['alg' => 'HS256', 'typ' => 'JWT']) . '.' . $part(['sub' => $subject, 'exp' => $expiresAt]) . '.assinatura-falsa';
    }
}

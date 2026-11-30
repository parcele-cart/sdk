<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Http;

/**
 * Transporte padrão, com a extensão curl.
 *
 * - Verifica o certificado TLS (não há opção para desligar).
 * - Tempo máximo de conexão e tempo máximo total por requisição.
 * - Não segue redirecionamentos e só fala HTTP/HTTPS.
 *
 * ```php
 * // Hospedagem sem a cadeia de certificados configurada no PHP:
 * $transport = new CurlTransport(['caBundle' => '/caminho/cacert.pem']);
 * ```
 */
final class CurlTransport implements TransportInterface
{
    /** Código do curl para tempo esgotado (CURLE_OPERATION_TIMEDOUT). */
    private const CURL_TIMEOUT = 28;

    private float $connectTimeout;
    /** @var non-empty-string|null */
    private ?string $caBundle;

    /**
     * @param array{connectTimeout?: int|float, caBundle?: string|null} $options
     *   `connectTimeout`: tempo máximo para abrir a conexão, em segundos (padrão 10;
     *   nunca passa do `timeout` do cliente). `caBundle`: arquivo com as
     *   autoridades certificadoras, quando o PHP não tem a cadeia configurada.
     */
    public function __construct(array $options = [])
    {
        if (!extension_loaded('curl')) {
            throw new \LogicException('A extensão curl do PHP não está instalada (o SDK precisa de ext-curl).');
        }
        $unknown = self::unknownKeys($options, ['connectTimeout', 'caBundle']);
        if ($unknown !== []) {
            throw new \InvalidArgumentException('Opção desconhecida do CurlTransport: ' . implode(', ', $unknown) . '.');
        }
        $this->connectTimeout = self::positiveSeconds($options['connectTimeout'] ?? 10);
        $this->caBundle = self::existingFile($options['caBundle'] ?? null);
    }

    public function send(Request $request): Response
    {
        $url = $request->getUrl();
        $method = $request->getMethod();
        if ($url === '' || $method === '') {
            throw new TransportException('Requisição sem URL ou sem método.');
        }

        $handle = curl_init();
        if ($handle === false) {
            throw new TransportException('Não foi possível iniciar o curl.');
        }

        $timeoutMs = max(1, (int) ceil($request->getTimeout() * 1000));
        $connectMs = max(1, (int) ceil(min($this->connectTimeout, $request->getTimeout()) * 1000));

        $headers = ['Expect:'];
        foreach ($request->getHeaders() as $name => $value) {
            $headers[] = $name . ': ' . $value;
        }

        $options = [
            CURLOPT_URL => $url,
            CURLOPT_CUSTOMREQUEST => $method,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HEADER => false,
            CURLOPT_FOLLOWLOCATION => false,
            CURLOPT_PROTOCOLS => CURLPROTO_HTTP | CURLPROTO_HTTPS,
            CURLOPT_SSL_VERIFYPEER => true,
            CURLOPT_SSL_VERIFYHOST => 2,
            CURLOPT_TIMEOUT_MS => $timeoutMs,
            CURLOPT_CONNECTTIMEOUT_MS => $connectMs,
            // Necessário para tempos menores que 1 s com o resolvedor de DNS padrão.
            CURLOPT_NOSIGNAL => true,
            CURLOPT_ENCODING => '',
        ];
        if ($this->caBundle !== null) {
            $options[CURLOPT_CAINFO] = $this->caBundle;
        }

        $body = $request->getBody();
        if ($body !== null) {
            $options[CURLOPT_POSTFIELDS] = $body;
        } elseif ($method !== 'GET') {
            // POST sem corpo: manda Content-Length 0 e tira o Content-Type que o
            // curl colocaria sozinho.
            $options[CURLOPT_POSTFIELDS] = '';
            $headers[] = 'Content-Type:';
        }
        $options[CURLOPT_HTTPHEADER] = $headers;

        if (!curl_setopt_array($handle, $options)) {
            throw new TransportException('Não foi possível configurar o curl.');
        }

        $result = curl_exec($handle);
        if (!is_string($result)) {
            $errno = curl_errno($handle);
            $error = curl_error($handle);
            throw new TransportException($error !== '' ? $error : "curl falhou (código {$errno})", $errno === self::CURL_TIMEOUT);
        }

        return new Response(curl_getinfo($handle, CURLINFO_RESPONSE_CODE), $result);
    }

    /**
     * @param mixed $value
     */
    private static function positiveSeconds($value): float
    {
        if ((!is_int($value) && !is_float($value)) || $value <= 0) {
            throw new \InvalidArgumentException('connectTimeout deve ser maior que zero (segundos).');
        }
        return (float) $value;
    }

    /**
     * @param mixed $value
     * @return non-empty-string|null
     */
    private static function existingFile($value): ?string
    {
        if ($value === null) {
            return null;
        }
        if (!is_string($value) || $value === '' || !is_file($value)) {
            throw new \InvalidArgumentException('caBundle deve ser o caminho de um arquivo de certificados que existe.');
        }
        return $value;
    }

    /**
     * @param array<mixed> $options
     * @param list<string> $allowed
     * @return list<string>
     */
    private static function unknownKeys(array $options, array $allowed): array
    {
        $unknown = [];
        foreach (array_keys($options) as $key) {
            if (!in_array($key, $allowed, true)) {
                $unknown[] = (string) $key;
            }
        }
        return $unknown;
    }
}

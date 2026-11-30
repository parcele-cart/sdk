<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Http;

/**
 * Requisição HTTP pronta para enviar (método, URL completa, cabeçalhos e corpo).
 *
 * O corpo pode ter dados de cartão ou o `clientSecret`, e o cabeçalho
 * `Authorization` leva o token: por isso ficam guardados fora das
 * propriedades e não aparecem em var_dump(), print_r() nem var_export().
 */
final class Request
{
    private string $method;
    private string $url;
    private float $timeout;
    /** @var \Closure(): array<string, string> */
    private \Closure $headers;
    /** @var \Closure(): ?string */
    private \Closure $body;

    /**
     * @param string $method `GET` ou `POST`.
     * @param string $url URL completa, já com os parâmetros de consulta.
     * @param array<string, string> $headers Cabeçalhos (nome => valor).
     * @param string|null $body Corpo já em JSON, ou null quando não há corpo.
     * @param float $timeout Tempo máximo da requisição, em segundos.
     */
    public function __construct(string $method, string $url, array $headers, ?string $body, float $timeout)
    {
        $this->method = $method;
        $this->url = $url;
        $this->timeout = $timeout;
        $this->headers = static function () use ($headers): array {
            return $headers;
        };
        $this->body = static function () use ($body): ?string {
            return $body;
        };
    }

    public function getMethod(): string
    {
        return $this->method;
    }

    public function getUrl(): string
    {
        return $this->url;
    }

    /**
     * @return array<string, string>
     */
    public function getHeaders(): array
    {
        return ($this->headers)();
    }

    /**
     * Valor de um cabeçalho (nome sem diferença de maiúsculas), ou null.
     */
    public function getHeader(string $name): ?string
    {
        foreach ($this->getHeaders() as $key => $value) {
            if (strcasecmp($key, $name) === 0) {
                return $value;
            }
        }
        return null;
    }

    /**
     * Corpo em JSON, ou null quando a requisição não tem corpo.
     */
    public function getBody(): ?string
    {
        return ($this->body)();
    }

    /**
     * Tempo máximo da requisição, em segundos.
     */
    public function getTimeout(): float
    {
        return $this->timeout;
    }

    /**
     * Serializa sem o corpo e sem o token (uma exceção serializada leva os
     * argumentos da pilha, inclusive esta requisição).
     *
     * @return array<string, mixed>
     */
    public function __serialize(): array
    {
        $info = $this->__debugInfo();
        $info['body'] = null;
        return $info;
    }

    /**
     * @param array<mixed> $data
     */
    public function __unserialize(array $data): void
    {
        $this->method = isset($data['method']) && is_string($data['method']) ? $data['method'] : '';
        $this->url = isset($data['url']) && is_string($data['url']) ? $data['url'] : '';
        $this->timeout = isset($data['timeout']) && is_float($data['timeout']) ? $data['timeout'] : 0.0;
        $headers = [];
        foreach (isset($data['headers']) && is_array($data['headers']) ? $data['headers'] : [] as $name => $value) {
            if (is_string($value)) {
                $headers[(string) $name] = $value;
            }
        }
        $this->headers = static function () use ($headers): array {
            return $headers;
        };
        $this->body = static function (): ?string {
            return null;
        };
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        $headers = [];
        foreach ($this->getHeaders() as $name => $value) {
            $headers[$name] = strcasecmp($name, 'Authorization') === 0 ? 'Bearer ***' : $value;
        }
        $body = $this->getBody();
        return [
            'method' => $this->method,
            'url' => $this->url,
            'headers' => $headers,
            'body' => $body === null ? null : '*** (' . strlen($body) . ' bytes)',
            'timeout' => $this->timeout,
        ];
    }
}

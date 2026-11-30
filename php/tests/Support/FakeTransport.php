<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Support;

use ParceleCart\Sdk\Http\Request;
use ParceleCart\Sdk\Http\Response;
use ParceleCart\Sdk\Http\TransportException;
use ParceleCart\Sdk\Http\TransportInterface;

/**
 * Transporte falso: responde na ordem da lista e guarda cada requisição.
 */
final class FakeTransport implements TransportInterface
{
    /** @var list<callable(Request): Response> */
    private array $handlers;

    /** @var list<Request> */
    public array $requests = [];

    /**
     * @param callable(Request): Response ...$handlers
     */
    public function __construct(callable ...$handlers)
    {
        $this->handlers = array_values($handlers);
    }

    public function send(Request $request): Response
    {
        $this->requests[] = $request;
        $handler = array_shift($this->handlers);
        if ($handler === null) {
            throw new \LogicException("chamada inesperada: {$request->getMethod()} {$request->getUrl()}");
        }
        return $handler($request);
    }

    /**
     * Resposta JSON (corpo vazio quando `$body` é null).
     *
     * @param mixed $body
     * @return callable(Request): Response
     */
    public static function json(int $status, $body = null): callable
    {
        $text = $body === null ? '' : (string) json_encode($body, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE);
        return static function () use ($status, $text): Response {
            return new Response($status, $text);
        };
    }

    /**
     * @return callable(Request): Response
     */
    public static function text(int $status, string $text): callable
    {
        return static function () use ($status, $text): Response {
            return new Response($status, $text);
        };
    }

    /**
     * Falha de rede (sem resposta).
     *
     * @return callable(Request): Response
     */
    public static function offline(string $message = 'Could not resolve host: api.teste.local'): callable
    {
        return static function () use ($message): Response {
            throw new TransportException($message);
        };
    }

    /**
     * Tempo esgotado.
     *
     * @return callable(Request): Response
     */
    public static function timeout(): callable
    {
        return static function (): Response {
            throw new TransportException('Operation timed out after 50 milliseconds', true);
        };
    }

    /**
     * Caminho (sem a base) de cada requisição.
     *
     * @return list<string>
     */
    public function paths(string $base): array
    {
        return array_map(static function (Request $request) use ($base): string {
            return substr($request->getUrl(), strlen($base));
        }, $this->requests);
    }

    /**
     * Quantos logins foram feitos.
     */
    public function logins(): int
    {
        return count(array_filter($this->requests, static function (Request $request): bool {
            return substr($request->getUrl(), -strlen('/v1/auth/login')) === '/v1/auth/login';
        }));
    }

    /**
     * Corpo JSON decodificado da requisição de índice `$index`.
     *
     * @return mixed
     */
    public function body(int $index)
    {
        $body = $this->requests[$index]->getBody();
        return $body === null ? null : json_decode($body, true);
    }
}

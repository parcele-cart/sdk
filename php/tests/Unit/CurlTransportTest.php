<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Exception\ConnectionException;
use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Http\CurlTransport;
use ParceleCart\Sdk\Http\Request;
use ParceleCart\Sdk\Http\TransportException;
use ParceleCart\Sdk\ParceleCart;
use PHPUnit\Framework\TestCase;

/**
 * O transporte de verdade (curl) contra um servidor de eco local (127.0.0.1),
 * sem rede externa.
 */
final class CurlTransportTest extends TestCase
{
    /** @var resource|null */
    private static $server;
    private static string $base = '';

    public static function setUpBeforeClass(): void
    {
        $port = self::freePort();
        $router = dirname(__DIR__) . '/Support/echo-server.php';
        $log = sys_get_temp_dir() . '/parcelecart-sdk-echo-server.log';
        $process = proc_open(
            [PHP_BINARY, '-S', "127.0.0.1:{$port}", $router],
            [0 => ['pipe', 'r'], 1 => ['file', $log, 'a'], 2 => ['file', $log, 'a']],
            $pipes,
            null,
            ['PHP_CLI_SERVER_WORKERS' => '2']
        );
        if (!is_resource($process)) {
            self::fail('Não consegui subir o servidor de eco.');
        }
        self::$server = $process;
        self::$base = "http://127.0.0.1:{$port}";

        $deadline = microtime(true) + 10;
        while (microtime(true) < $deadline) {
            $socket = @fsockopen('127.0.0.1', $port, $errno, $error, 0.2);
            if (is_resource($socket)) {
                fclose($socket);
                return;
            }
            usleep(50000);
        }
        self::fail('O servidor de eco não respondeu.');
    }

    public static function tearDownAfterClass(): void
    {
        if (is_resource(self::$server)) {
            proc_terminate(self::$server);
            proc_close(self::$server);
        }
        self::$server = null;
    }

    /**
     * @testdox U13 POST com corpo: JSON, cabeçalhos e sem Expect: 100-continue
     */
    public function testU13PostWithBody(): void
    {
        $body = (string) json_encode(['valueLiquid' => 15075, 'texto' => str_repeat('á', 800)], JSON_UNESCAPED_UNICODE);
        $echo = self::send(new Request('POST', self::$base . '/v1/payment-link', [
            'Accept' => 'application/json',
            'User-Agent' => 'parcelecart-sdk-php/' . ParceleCart::VERSION,
            'Authorization' => 'Bearer abc',
            'Content-Type' => 'application/json',
        ], $body, 5));

        self::assertSame('POST', $echo['method']);
        self::assertSame($body, $echo['body']);
        $headers = self::lower($echo['headers']);
        self::assertSame('application/json', $headers['content-type'] ?? null);
        self::assertSame('Bearer abc', $headers['authorization'] ?? null);
        self::assertSame('parcelecart-sdk-php/' . ParceleCart::VERSION, $headers['user-agent'] ?? null);
        self::assertArrayNotHasKey('expect', $headers);
    }

    /**
     * @testdox U13 POST sem corpo: Content-Length 0 e sem Content-Type
     */
    public function testU13PostWithoutBody(): void
    {
        $echo = self::send(new Request('POST', self::$base . '/v1/payment-link/cancel/x', ['Accept' => 'application/json'], null, 5));

        self::assertSame('POST', $echo['method']);
        self::assertSame('', $echo['body']);
        $headers = self::lower($echo['headers']);
        self::assertArrayNotHasKey('content-type', $headers);
        self::assertSame('0', $headers['content-length'] ?? null);
    }

    /**
     * @testdox U13 GET com consulta e status de erro devolvido como resposta
     */
    public function testU13GetWithQueryAndErrorStatus(): void
    {
        $response = (new CurlTransport())->send(
            new Request('GET', self::$base . '/v1/sale/list?startTime=00%3A00%3A00&status=503', [], null, 5)
        );

        self::assertSame(503, $response->getStatus());
        $echo = json_decode($response->getBody(), true);
        self::assertIsArray($echo);
        self::assertSame('GET', $echo['method']);
        self::assertSame('/v1/sale/list?startTime=00%3A00%3A00&status=503', $echo['uri']);
    }

    /**
     * @testdox U12 tempo esgotado no curl vira TransportException de timeout e ConnectionException no cliente
     */
    public function testU12Timeout(): void
    {
        $error = null;
        try {
            (new CurlTransport())->send(new Request('GET', self::$base . '/?sleep=1500', [], null, 0.3));
        } catch (TransportException $exception) {
            $error = $exception;
        }
        self::assertNotNull($error);
        self::assertTrue($error->isTimeout());

        $parcelecart = new ParceleCart([
            'clientId' => 'a',
            'clientSecret' => 'b',
            'baseUrl' => self::$base . '/?sleep=1500&x=',
            'timeout' => 0.3,
            'maxRetries' => 0,
        ]);
        try {
            $parcelecart->auth()->login(['clientId' => 'a', 'clientSecret' => 'b']);
            self::fail('Era esperado tempo esgotado.');
        } catch (ConnectionException $exception) {
            self::assertSame(0, $exception->getStatus());
            self::assertSame('Sem resposta da ParceleCart em 0,3 s', $exception->getMessage());
        }
    }

    /**
     * @testdox U12 o timeout vale para a chamada inteira, inclusive a leitura do corpo
     */
    public function testU12TimeoutCoversBodyDownload(): void
    {
        $started = microtime(true);
        $error = null;
        try {
            (new CurlTransport())->send(new Request('GET', self::$base . '/?slowbody=2000', [], null, 0.5));
        } catch (TransportException $exception) {
            $error = $exception;
        }

        self::assertNotNull($error, 'Os cabeçalhos chegam logo, mas o corpo demora: tem de esgotar o tempo.');
        self::assertTrue($error->isTimeout());
        self::assertLessThan(1.8, microtime(true) - $started);

        // Com tempo suficiente, o mesmo corpo lento chega inteiro.
        $response = (new CurlTransport())->send(new Request('GET', self::$base . '/?slowbody=200', [], null, 5));
        self::assertSame('{"parte":1}', $response->getBody());
    }

    /**
     * @testdox U13 redirecionamento nunca é seguido: 3xx vira erro com o status dele
     */
    public function testU13RedirectIsNeverFollowed(): void
    {
        $response = (new CurlTransport())->send(
            new Request('POST', self::$base . '/?redirect=1', ['Content-Type' => 'application/json'], '{"cvv":"9173"}', 5)
        );
        self::assertSame(302, $response->getStatus());
        self::assertSame('{"redirect":true}', $response->getBody());

        $parcelecart = new ParceleCart([
            'clientId' => 'a',
            'clientSecret' => 'b',
            'baseUrl' => self::$base . '/?redirect=1&x=',
            'maxRetries' => 0,
        ]);
        try {
            $parcelecart->auth()->login(['clientId' => 'a', 'clientSecret' => 'b']);
            self::fail('Era esperado erro com o status do redirecionamento.');
        } catch (ParceleCartException $exception) {
            self::assertSame(302, $exception->getStatus());
            self::assertStringStartsWith('ParceleCart respondeu 302', $exception->getMessage());
        }
    }

    /**
     * @testdox U12 conexão recusada vira ConnectionException com status 0
     */
    public function testU12ConnectionRefused(): void
    {
        $parcelecart = new ParceleCart([
            'clientId' => 'a',
            'clientSecret' => 'b',
            'baseUrl' => 'http://127.0.0.1:' . self::freePort(),
            'timeout' => 2,
            'maxRetries' => 0,
        ]);
        try {
            $parcelecart->sales()->get('venda-1');
            self::fail('Era esperada falha de conexão.');
        } catch (ConnectionException $exception) {
            self::assertSame(0, $exception->getStatus());
            self::assertStringStartsWith('Não foi possível conectar à ParceleCart: ', $exception->getMessage());
        }
    }

    /**
     * @testdox U17 CurlTransport recusa opção desconhecida
     */
    public function testU17UnknownTransportOption(): void
    {
        $this->expectException(\InvalidArgumentException::class);
        $this->expectExceptionMessage('Opção desconhecida do CurlTransport: verify');
        // @phpstan-ignore-next-line de propósito: opção que não existe
        new CurlTransport(['verify' => false]);
    }

    /**
     * @return array{method: string, uri: string, headers: array<string, string>, body: string}
     */
    private static function send(Request $request): array
    {
        $response = (new CurlTransport())->send($request);
        self::assertSame(200, $response->getStatus());
        /** @var array{method: string, uri: string, headers: array<string, string>, body: string} $echo */
        $echo = json_decode($response->getBody(), true);
        return $echo;
    }

    /**
     * @param array<string, string> $headers
     * @return array<string, string>
     */
    private static function lower(array $headers): array
    {
        return array_change_key_case($headers, CASE_LOWER);
    }

    private static function freePort(): int
    {
        $socket = stream_socket_server('tcp://127.0.0.1:0', $errno, $error);
        if ($socket === false) {
            self::fail("Não consegui reservar uma porta: {$error}");
        }
        $name = (string) stream_socket_get_name($socket, false);
        fclose($socket);
        return (int) substr($name, (int) strrpos($name, ':') + 1);
    }
}

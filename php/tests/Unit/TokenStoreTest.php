<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Http\Response;
use ParceleCart\Sdk\Internal\PrivateFile;
use ParceleCart\Sdk\Tests\Support\FakeTransport;
use ParceleCart\Sdk\Tests\Support\Fixtures;
use ParceleCart\Sdk\Token\AccessToken;
use ParceleCart\Sdk\Token\FileTokenStore;

/**
 * PHP-FPM: cada requisição web cria um cliente novo; o FileTokenStore
 * reaproveita o login entre elas.
 */
final class TokenStoreTest extends ClientTestCase
{
    private string $directory = '';

    protected function setUp(): void
    {
        $this->directory = sys_get_temp_dir() . '/parcelecart-sdk-test-' . bin2hex(random_bytes(6));
        mkdir($this->directory, 0700);
    }

    protected function tearDown(): void
    {
        foreach (glob($this->directory . '/*') ?: [] as $file) {
            unlink($file);
        }
        rmdir($this->directory);
        unset($_SERVER['DOCUMENT_ROOT']);
    }

    /**
     * @testdox U03 dois clientes (duas requisições do PHP-FPM) com o mesmo FileTokenStore fazem um login só
     */
    public function testU03FileTokenStoreSharesLoginAcrossClients(): void
    {
        $path = $this->directory . '/token.json';
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        self::client($transport, ['tokenStore' => new FileTokenStore($path)])->paymentLinks()->cancel('a');
        self::client($transport, ['tokenStore' => new FileTokenStore($path)])->paymentLinks()->cancel('b');

        self::assertSame(1, $transport->logins());
        self::assertSame('Bearer ' . Fixtures::token(), $transport->requests[2]->getHeader('Authorization'));

        $content = (string) file_get_contents($path);
        self::assertStringContainsString(Fixtures::token(), $content);
        self::assertStringNotContainsString(self::SECRET, $content);
        if (DIRECTORY_SEPARATOR === '/') {
            clearstatcache();
            self::assertSame(0600, fileperms($path) & 0777);
        }
    }

    /**
     * @testdox U04 token recusado (401) sai do arquivo e o novo entra
     */
    public function testU04RejectedTokenIsReplacedInFile(): void
    {
        $path = $this->directory . '/token.json';
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(401, Fixtures::load('error-401')),
            FakeTransport::json(200, Fixtures::load('auth-login-renewed')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $store = new FileTokenStore($path);
        self::client($transport, ['tokenStore' => $store])->paymentLinks()->cancel('a');

        $content = (string) file_get_contents($path);
        self::assertStringContainsString(Fixtures::token('auth-login-renewed'), $content);
        self::assertStringNotContainsString(Fixtures::token(), $content);
    }

    /**
     * @testdox U17 FileTokenStore recusa arquivo dentro do DOCUMENT_ROOT e pasta que não existe
     */
    public function testU17FileTokenStoreRefusesUnsafePaths(): void
    {
        $_SERVER['DOCUMENT_ROOT'] = $this->directory;
        $error = self::catchThrowable(function (): void {
            new FileTokenStore($this->directory . '/token.json');
        });
        self::assertInstanceOf(\InvalidArgumentException::class, $error);
        self::assertStringContainsString('DOCUMENT_ROOT', $error->getMessage());

        unset($_SERVER['DOCUMENT_ROOT']);
        $error = self::catchThrowable(function (): void {
            new FileTokenStore($this->directory . '/nao-existe/token.json');
        });
        self::assertInstanceOf(\InvalidArgumentException::class, $error);
        self::assertStringContainsString('não existe', $error->getMessage());
    }

    /**
     * @testdox U07 arquivo corrompido ou token vencido levam a um login novo
     */
    public function testU07CorruptOrExpiredFileLeadsToNewLogin(): void
    {
        $path = $this->directory . '/token.json';
        file_put_contents($path, '{isto não é json');
        $store = new FileTokenStore($path);
        self::assertNull($store->get('qualquer'));

        $store->set('chave', new AccessToken('token-vencido', time() - 10));
        self::assertNotNull($store->get('chave'));
        self::assertFalse($store->get('chave')->isValid());
        $store->delete('chave');
        self::assertNull($store->get('chave'));
    }

    /**
     * @testdox U16 AccessToken esconde o valor em var_dump() e var_export(), mas serializa para cache
     */
    public function testU16AccessTokenDumpAndSerialize(): void
    {
        $token = new AccessToken('valor-do-token-secreto', 2000000000);
        ob_start();
        var_dump($token);
        $dump = (string) ob_get_clean() . print_r($token, true) . var_export($token, true) . json_encode($token);

        self::assertStringNotContainsString('valor-do-token-secreto', $dump);
        $copy = unserialize(serialize($token));
        self::assertInstanceOf(AccessToken::class, $copy);
        self::assertSame('valor-do-token-secreto', $copy->getValue());
        self::assertSame(2000000000, $copy->getExpiresAt());
    }

    /**
     * @testdox U16 arquivo do token nasce 0600, mesmo com umask 0022 (nunca fica legível por outros usuários)
     */
    public function testU16TokenFileIsBornPrivate(): void
    {
        if (DIRECTORY_SEPARATOR !== '/') {
            self::markTestSkipped('Permissões Unix.');
        }
        $previous = umask(0022);
        try {
            // O passo de criação, isolado: antes de qualquer chmod.
            $raw = $this->directory . '/criado.json';
            fclose(PrivateFile::open($raw));
            clearstatcache();
            self::assertSame(0600, fileperms($raw) & 0777);
            self::assertSame(0022, umask(), 'O umask do processo volta ao que era.');

            // O fluxo completo: arquivo do token e arquivo da trava do login.
            $path = $this->directory . '/token.json';
            $transport = new FakeTransport(
                FakeTransport::json(200, Fixtures::load('auth-login')),
                FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
            );
            self::client($transport, ['tokenStore' => new FileTokenStore($path)])->paymentLinks()->cancel('a');
            clearstatcache();
            self::assertSame(0600, fileperms($path) & 0777);
            self::assertSame(0600, fileperms($path . '.lock') & 0777);
        } finally {
            umask($previous);
        }
    }

    /**
     * @testdox U03 dois workers do PHP-FPM ao mesmo tempo, com o token vencido, fazem um login só
     */
    public function testU03ConcurrentWorkersMakeOneLogin(): void
    {
        $path = $this->directory . '/token.json';
        $worker = null;
        $transport = new FakeTransport(
            static function () use (&$worker, $path): Response {
                // Este processo está no meio do login (com a trava); o outro começa agora e espera.
                $worker = self::startWorker($path);
                return new Response(200, (string) json_encode(Fixtures::load('auth-login')));
            },
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        self::client($transport, ['tokenStore' => new FileTokenStore($path)])->paymentLinks()->cancel('a');
        self::assertNotNull($worker);
        $other = self::finishWorker($worker);

        self::assertSame(1, $transport->logins());
        self::assertSame(0, $other['logins'], 'O outro worker reaproveita o token, sem login.');
        self::assertNull($other['class']);
    }

    /**
     * @testdox U06 login com falha é compartilhado: o worker que esperava recebe o mesmo erro, sem outro login
     */
    public function testU06FailedLoginIsSharedWithWaitingWorker(): void
    {
        $path = $this->directory . '/token.json';
        $worker = null;
        $transport = new FakeTransport(
            static function () use (&$worker, $path): Response {
                $worker = self::startWorker($path);
                return new Response(401, (string) json_encode(Fixtures::load('error-401')));
            }
        );
        $error = self::catchThrowable(static function () use ($transport, $path): void {
            self::client($transport, ['tokenStore' => new FileTokenStore($path)])->paymentLinks()->cancel('a');
        });
        self::assertNotNull($worker);
        $other = self::finishWorker($worker);

        self::assertInstanceOf(AuthenticationException::class, $error);
        self::assertSame(0, $other['logins'], 'O worker que esperava não faz outro login.');
        self::assertSame(AuthenticationException::class, $other['class']);
        self::assertSame(401, $other['status']);
        self::assertSame($error->getMessage(), $other['message']);

        // Quem chega depois (não estava esperando) tenta de novo normalmente.
        $later = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        self::client($later, ['tokenStore' => new FileTokenStore($path)])->paymentLinks()->cancel('c');
        self::assertSame(1, $later->logins());
        self::assertStringNotContainsString(self::SECRET, (string) file_get_contents($path . '.lock'));
    }

    /**
     * @testdox U04 o 401 não apaga o token novo que outro worker gravou: comparar e apagar é atômico
     */
    public function testU04InvalidateKeepsTokenRenewedByAnotherWorker(): void
    {
        $path = $this->directory . '/token.json';
        $key = 'parcelecart_' . sha1(self::BASE . '|cliente-teste');
        $renewed = Fixtures::token('auth-login-renewed');
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            static function () use ($path, $key, $renewed): Response {
                // Outro worker renovou o token enquanto esta chamada ia e voltava com 401.
                (new FileTokenStore($path))->set($key, new AccessToken($renewed, time() + 3600));
                return new Response(401, (string) json_encode(Fixtures::load('error-401')));
            },
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $store = new FileTokenStore($path);
        self::client($transport, ['tokenStore' => $store])->paymentLinks()->cancel('a');

        self::assertSame(1, $transport->logins(), 'Reaproveita o token do outro worker, sem novo login.');
        self::assertSame('Bearer ' . $renewed, $transport->requests[2]->getHeader('Authorization'));
        $kept = $store->get($key);
        self::assertNotNull($kept);
        self::assertSame($renewed, $kept->getValue());

        // Direto no armazenamento: só apaga se ainda for o mesmo token.
        $store->deleteIfSame($key, new AccessToken(Fixtures::token(), 0));
        self::assertNotNull($store->get($key));
        $store->deleteIfSame($key, new AccessToken($renewed, 0));
        self::assertNull($store->get($key));
    }

    /**
     * Sobe o outro worker e espera ele chegar na chamada; dá tempo de ele parar na trava.
     *
     * @return array{process: resource, stdout: resource}
     */
    private static function startWorker(string $path): array
    {
        $script = dirname(__DIR__) . '/Support/token-worker.php';
        $log = sys_get_temp_dir() . '/parcelecart-sdk-token-worker.log';
        $process = proc_open(
            [PHP_BINARY, $script, $path],
            [0 => ['pipe', 'r'], 1 => ['pipe', 'w'], 2 => ['file', $log, 'a']],
            $pipes
        );
        if (!is_resource($process)) {
            self::fail('Não consegui subir o outro worker.');
        }
        self::assertSame("pronto\n", fgets($pipes[1]));
        usleep(500000);
        return ['process' => $process, 'stdout' => $pipes[1]];
    }

    /**
     * @param array{process: resource, stdout: resource} $worker
     * @return array{logins: int, class: ?string, status: ?int, message: ?string}
     */
    private static function finishWorker(array $worker): array
    {
        $output = (string) stream_get_contents($worker['stdout']);
        fclose($worker['stdout']);
        $code = proc_close($worker['process']);
        self::assertSame(0, $code, "O outro worker terminou com erro: {$output}");
        /** @var array{logins: int, class: ?string, status: ?int, message: ?string} $result */
        $result = json_decode(trim($output), true);
        return $result;
    }
}

<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Token;

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Exception\BadRequestException;
use ParceleCart\Sdk\Exception\ConnectionException;
use ParceleCart\Sdk\Exception\NotFoundException;
use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Internal\Bearer;
use ParceleCart\Sdk\Internal\PrivateFile;

/**
 * Guarda o token num arquivo, para reaproveitar o login entre requisições do
 * PHP-FPM (cada requisição web cria um cliente novo).
 *
 * ```php
 * $parcelecart = new ParceleCart([
 *     // ...
 *     'tokenStore' => new FileTokenStore('/var/lib/minha-loja/parcelecart-token.json'),
 * ]);
 * ```
 *
 * Cuidados:
 * - O arquivo guarda o token de acesso (vale até 240 minutos), não o
 *   `clientSecret`. Mesmo assim, quem ler o arquivo pode chamar a API em seu
 *   nome até o token vencer.
 * - Escolha uma pasta **fora** da pasta pública do site. O SDK recusa caminho
 *   dentro do `DOCUMENT_ROOT`.
 * - O arquivo nasce com permissão 0600 (só o usuário do PHP lê). Em
 *   hospedagem compartilhada, confira se a pasta não é acessível por outros
 *   usuários.
 * - Vários processos ao mesmo tempo: leitura e gravação com `flock()`, e o
 *   login com uma trava no arquivo `<caminho>.lock` (um login por vez; quem
 *   esperava reaproveita o token novo, ou o erro do login que falhou).
 */
final class FileTokenStore implements SharedTokenStoreInterface
{
    /** Por quanto tempo uma falha de login fica guardada para quem esperava a trava. */
    private const FAILURE_TTL = 60;

    private string $path;
    private string $lockPath;

    /**
     * @param string $path Caminho do arquivo. A pasta precisa existir; o arquivo é criado na primeira gravação.
     */
    public function __construct(string $path)
    {
        if (trim($path) === '') {
            throw new \InvalidArgumentException('Informe o caminho do arquivo do token.');
        }
        $directory = dirname($path);
        $realDirectory = realpath($directory);
        if ($realDirectory === false || !is_dir($realDirectory)) {
            throw new \InvalidArgumentException("A pasta do arquivo do token não existe: {$directory}.");
        }
        $file = rtrim($realDirectory, '/\\') . DIRECTORY_SEPARATOR . basename($path);
        if (is_dir($file)) {
            throw new \InvalidArgumentException("O caminho do token é uma pasta; informe um arquivo: {$file}.");
        }
        $documentRoot = self::documentRoot();
        if ($documentRoot !== null && self::isInside($file, $documentRoot)) {
            throw new \InvalidArgumentException(
                'O arquivo do token não pode ficar dentro da pasta pública do site (DOCUMENT_ROOT): '
                . 'qualquer pessoa poderia baixá-lo. Use uma pasta fora dela, como /var/lib/sua-aplicacao.'
            );
        }
        $this->path = $file;
        $this->lockPath = $file . '.lock';
    }

    /**
     * Caminho completo do arquivo.
     */
    public function getPath(): string
    {
        return $this->path;
    }

    public function get(string $key): ?AccessToken
    {
        if (!is_file($this->path)) {
            return null;
        }
        $handle = @fopen($this->path, 'rb');
        if ($handle === false) {
            return null;
        }
        try {
            flock($handle, LOCK_SH);
            $content = stream_get_contents($handle);
        } finally {
            flock($handle, LOCK_UN);
            fclose($handle);
        }
        $entry = self::decodeTokens(is_string($content) ? $content : '')[$key] ?? null;
        return $entry === null ? null : new AccessToken($entry['token'], $entry['expiresAt']);
    }

    public function set(string $key, AccessToken $token): void
    {
        // O valor vai embrulhado (Bearer): se a gravação falhar, a pilha da
        // exceção não mostra o token.
        $value = new Bearer($token->getValue());
        $expiresAt = $token->getExpiresAt();
        unset($token);
        $this->update(static function (array $entries) use ($key, $value, $expiresAt): array {
            $entries[$key] = ['token' => $value->getValue(), 'expiresAt' => $expiresAt];
            return $entries;
        });
    }

    public function delete(string $key): void
    {
        if (!is_file($this->path)) {
            return;
        }
        $this->update(static function (array $entries) use ($key): array {
            unset($entries[$key]);
            return $entries;
        });
    }

    public function deleteIfSame(string $key, AccessToken $rejected): void
    {
        if (!is_file($this->path)) {
            return;
        }
        $value = new Bearer($rejected->getValue());
        unset($rejected);
        $this->update(static function (array $entries) use ($key, $value): array {
            if (isset($entries[$key]) && hash_equals($entries[$key]['token'], $value->getValue())) {
                unset($entries[$key]);
            }
            return $entries;
        });
    }

    public function synchronizeLogin(string $key, \Closure $renew): AccessToken
    {
        $waitingSince = microtime(true);
        $handle = PrivateFile::open($this->lockPath);
        try {
            self::restrictPermissions($this->lockPath);
            if (!flock($handle, LOCK_EX)) {
                throw new \RuntimeException("Não foi possível travar o arquivo do token: {$this->lockPath}.");
            }
            $content = stream_get_contents($handle);
            $failures = self::decodeFailures(is_string($content) ? $content : '');

            // Outro processo falhou no login enquanto este esperava: mesmo erro, sem outro login.
            $failure = $failures[$key] ?? null;
            if ($failure !== null && $failure['at'] >= $waitingSince) {
                throw self::failureException($failure);
            }

            try {
                $token = $renew();
            } catch (ParceleCartException $error) {
                $failures[$key] = [
                    'at' => microtime(true),
                    'status' => $error->getStatus(),
                    'message' => $error->getMessage(),
                    'messages' => $error->getMessages(),
                ];
                self::rewrite($handle, $failures, $this->lockPath);
                throw $error;
            }
            if (isset($failures[$key])) {
                unset($failures[$key]);
                self::rewrite($handle, $failures, $this->lockPath);
            }
            return $token;
        } finally {
            flock($handle, LOCK_UN);
            fclose($handle);
        }
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return ['path' => $this->path];
    }

    /**
     * Lê, altera e grava o arquivo com trava exclusiva.
     *
     * @param \Closure(array<string, array{token: string, expiresAt: int}>): array<string, array{token: string, expiresAt: int}> $change
     */
    private function update(\Closure $change): void
    {
        $handle = PrivateFile::open($this->path);
        try {
            // Arquivo que já existia com permissão aberta: corrige antes de gravar.
            self::restrictPermissions($this->path);
            if (!flock($handle, LOCK_EX)) {
                throw new \RuntimeException("Não foi possível travar o arquivo do token: {$this->path}.");
            }
            $content = stream_get_contents($handle);
            $now = time();
            $entries = [];
            foreach (self::decodeTokens(is_string($content) ? $content : '') as $entryKey => $entry) {
                if ($entry['expiresAt'] > $now) {
                    $entries[$entryKey] = $entry;
                }
            }
            self::rewrite($handle, $change($entries), $this->path);
        } finally {
            flock($handle, LOCK_UN);
            fclose($handle);
        }
    }

    /**
     * Troca o conteúdo do arquivo já travado.
     *
     * @param resource $handle
     * @param array<string, mixed> $data
     */
    private static function rewrite($handle, array $data, string $path): void
    {
        $json = json_encode($data, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR);
        if (!ftruncate($handle, 0) || !rewind($handle) || fwrite($handle, $json) !== strlen($json)) {
            throw new \RuntimeException("Não foi possível gravar o arquivo do token: {$path}.");
        }
        fflush($handle);
    }

    /**
     * @return array<string, array{token: string, expiresAt: int}>
     */
    private static function decodeTokens(string $content): array
    {
        $entries = [];
        foreach (self::decodeObject($content) as $key => $entry) {
            if (
                is_array($entry)
                && isset($entry['token'], $entry['expiresAt'])
                && is_string($entry['token'])
                && $entry['token'] !== ''
                && is_int($entry['expiresAt'])
            ) {
                $entries[$key] = ['token' => $entry['token'], 'expiresAt' => $entry['expiresAt']];
            }
        }
        return $entries;
    }

    /**
     * Falhas de login recentes, por chave.
     *
     * @return array<string, array{at: float, status: int, message: string, messages: list<string>}>
     */
    private static function decodeFailures(string $content): array
    {
        $limit = microtime(true) - self::FAILURE_TTL;
        $failures = [];
        foreach (self::decodeObject($content) as $key => $entry) {
            if (
                !is_array($entry)
                || !isset($entry['at'], $entry['status'], $entry['message'])
                || (!is_float($entry['at']) && !is_int($entry['at']))
                || !is_int($entry['status'])
                || !is_string($entry['message'])
                || $entry['at'] < $limit
            ) {
                continue;
            }
            $messages = [];
            foreach (is_array($entry['messages'] ?? null) ? $entry['messages'] : [] as $message) {
                if (is_string($message)) {
                    $messages[] = $message;
                }
            }
            $failures[$key] = [
                'at' => (float) $entry['at'],
                'status' => $entry['status'],
                'message' => $entry['message'],
                'messages' => $messages,
            ];
        }
        return $failures;
    }

    /**
     * @return array<string, mixed>
     */
    private static function decodeObject(string $content): array
    {
        if (trim($content) === '') {
            return [];
        }
        $data = json_decode($content, true);
        if (!is_array($data)) {
            return [];
        }
        $result = [];
        foreach ($data as $key => $value) {
            if (is_string($key)) {
                $result[$key] = $value;
            }
        }
        return $result;
    }

    /**
     * Recria o erro do login que falhou em outro processo (sem o corpo da resposta).
     *
     * @param array{at: float, status: int, message: string, messages: list<string>} $failure
     */
    private static function failureException(array $failure): ParceleCartException
    {
        switch ($failure['status']) {
            case 0:
                return new ConnectionException($failure['message']);
            case 400:
                return new BadRequestException($failure['message'], 400, $failure['messages']);
            case 401:
                return new AuthenticationException($failure['message'], 401, $failure['messages']);
            case 404:
                return new NotFoundException($failure['message'], 404, $failure['messages']);
            default:
                return new ParceleCartException($failure['message'], $failure['status'], $failure['messages']);
        }
    }

    private static function restrictPermissions(string $path): void
    {
        if (DIRECTORY_SEPARATOR !== '/') {
            return; // No Windows a permissão vem das ACLs da pasta.
        }
        @chmod($path, 0600);
        clearstatcache(true, $path);
        $permissions = @fileperms($path);
        if ($permissions !== false && ($permissions & 0077) !== 0) {
            throw new \RuntimeException(
                "O arquivo do token pode ser lido por outros usuários do servidor e o SDK não conseguiu corrigir: {$path}. "
                . 'Ajuste para 0600 (chmod 600) ou escolha outro caminho.'
            );
        }
    }

    private static function documentRoot(): ?string
    {
        $root = $_SERVER['DOCUMENT_ROOT'] ?? null;
        if (!is_string($root) || trim($root) === '') {
            return null;
        }
        $real = realpath($root);
        return $real === false ? null : $real;
    }

    private static function isInside(string $file, string $directory): bool
    {
        $prefix = rtrim($directory, '/\\') . DIRECTORY_SEPARATOR;
        if (DIRECTORY_SEPARATOR === '\\') {
            return stripos($file, $prefix) === 0;
        }
        return strpos($file, $prefix) === 0;
    }
}

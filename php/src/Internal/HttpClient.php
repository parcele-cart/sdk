<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Exception\BadRequestException;
use ParceleCart\Sdk\Exception\ConnectionException;
use ParceleCart\Sdk\Exception\NotFoundException;
use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Http\Request;
use ParceleCart\Sdk\Http\TransportException;
use ParceleCart\Sdk\Http\TransportInterface;
use ParceleCart\Sdk\ParceleCart;

/**
 * Envia as requisições: URL, cabeçalhos, retentativas de GET e tradução de
 * erros. Não conhece o login; só recebe o token pronto. Uso interno do SDK.
 *
 * @internal
 */
final class HttpClient
{
    /** Status que justificam repetir um GET. */
    private const RETRYABLE_STATUS = [429, 502, 503, 504];

    private string $baseUrl;
    private float $timeout;
    private int $maxRetries;
    private TransportInterface $transport;

    public function __construct(string $baseUrl, float $timeout, int $maxRetries, TransportInterface $transport)
    {
        $this->baseUrl = $baseUrl;
        $this->timeout = $timeout;
        $this->maxRetries = $maxRetries;
        $this->transport = $transport;
    }

    /**
     * @param 'GET'|'POST' $method
     * @param string $path Caminho a partir da raiz da API, com os parâmetros já codificados.
     * @param array<string, string|list<string>> $query
     * @return mixed O JSON da resposta decodificado (null quando o corpo vem vazio).
     */
    public function send(string $method, string $path, array $query, ?JsonBody $body, ?Bearer $bearer)
    {
        $url = $this->baseUrl . $path;
        if ($query !== []) {
            $url .= '?' . Query::build($query);
        }

        $headers = [
            'Accept' => 'application/json',
            'User-Agent' => 'parcelecart-sdk-php/' . ParceleCart::VERSION,
        ];
        if ($bearer !== null) {
            $headers['Authorization'] = 'Bearer ' . $bearer->getValue();
        }
        if ($body !== null) {
            $headers['Content-Type'] = 'application/json';
        }
        $request = new Request($method, $url, $headers, $body !== null ? $body->getJson() : null, $this->timeout);

        // POST nunca é repetido aqui: repetir uma cobrança pode cobrar duas vezes.
        $retries = $method === 'GET' ? $this->maxRetries : 0;

        for ($attempt = 0;; $attempt++) {
            try {
                $response = $this->transport->send($request);
            } catch (TransportException $exception) {
                if ($attempt < $retries) {
                    self::pause($attempt);
                    continue;
                }
                // Montada aqui (e não numa função que recebe a exceção) para a pilha
                // não carregar a exceção do transporte como argumento.
                throw new ConnectionException(
                    $this->connectionMessage($exception->isTimeout(), $exception->getMessage()),
                    0,
                    [],
                    null,
                    null,
                    $exception
                );
            }

            if ($attempt < $retries && in_array($response->getStatus(), self::RETRYABLE_STATUS, true)) {
                self::pause($attempt);
                continue;
            }

            // Interpretado aqui (e não numa função que recebe a resposta) para a
            // pilha de uma exceção não carregar o corpo como argumento.
            $status = $response->getStatus();
            [$decoded, $isJson] = self::decode($response->getBody());
            unset($response);

            if ($status < 200 || $status >= 300) {
                throw self::errorFromResponse($status, $decoded);
            }
            if (!$isJson) {
                // Sem o corpo: na rota de login ele poderia trazer o token.
                throw new ParceleCartException("ParceleCart respondeu {$status} com um corpo que não é JSON", $status);
            }
            return $decoded;
        }
    }

    /**
     * Decodifica o corpo sem lançar exceção. Vazio (ou só com espaços) vira
     * null; texto que não é JSON volta como texto, com `false` no segundo item.
     *
     * @return array{0: mixed, 1: bool}
     */
    private static function decode(string $text): array
    {
        if (trim($text) === '') {
            return [null, true];
        }
        try {
            return [json_decode($text, true, 512, JSON_THROW_ON_ERROR), true];
        } catch (\JsonException $exception) {
            return [$text, false];
        }
    }

    /**
     * Monta a exceção certa para uma resposta fora de 2xx.
     *
     * @param mixed $body
     */
    private static function errorFromResponse(int $status, $body): ParceleCartException
    {
        $messages = self::extractMessages($body);
        $path = is_array($body) && isset($body['path']) && is_string($body['path']) ? $body['path'] : null;
        $message = "ParceleCart respondeu {$status}" . ($messages !== [] ? ': ' . implode('; ', $messages) : '');

        switch ($status) {
            case 400:
                return new BadRequestException($message, $status, $messages, $path, $body);
            case 401:
                return new AuthenticationException($message, $status, $messages, $path, $body);
            case 404:
                return new NotFoundException($message, $status, $messages, $path, $body);
            default:
                return new ParceleCartException($message, $status, $messages, $path, $body);
        }
    }

    /**
     * Mensagens do envelope de erro da API (`message` em lista ou texto).
     *
     * @param mixed $body
     * @return list<string>
     */
    private static function extractMessages($body): array
    {
        if (is_array($body)) {
            $message = $body['message'] ?? null;
            if (is_array($message)) {
                $messages = [];
                foreach ($message as $item) {
                    if (is_string($item) || is_int($item) || is_float($item)) {
                        $messages[] = (string) $item;
                    }
                }
                return $messages;
            }
            if (is_string($message) && $message !== '') {
                return [$message];
            }
            $error = $body['error'] ?? null;
            if (is_string($error) && $error !== '') {
                return [$error];
            }
            return [];
        }
        if (is_string($body) && trim($body) !== '') {
            $text = trim($body);
            return [preg_match('/^.{0,500}/su', $text, $match) === 1 ? $match[0] : substr($text, 0, 500)];
        }
        return [];
    }

    private function connectionMessage(bool $timeout, string $detail): string
    {
        return $timeout
            ? 'Sem resposta da ParceleCart em ' . self::seconds($this->timeout) . ' s'
            : 'Não foi possível conectar à ParceleCart: ' . $detail;
    }

    /** Segundos em pt-BR: 30 vira "30"; 0.05 vira "0,05". */
    private static function seconds(float $seconds): string
    {
        return rtrim(rtrim(number_format($seconds, 3, ',', ''), '0'), ',');
    }

    /** Espera da retentativa: 0,5 s, 1 s, 2 s…, com variação de ±20%. */
    private static function pause(int $attempt): void
    {
        $microseconds = 500000 * (2 ** $attempt) * (0.8 + random_int(0, 400) / 1000);
        usleep((int) round($microseconds));
    }
}

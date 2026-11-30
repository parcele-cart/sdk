<?php

declare(strict_types=1);

namespace ParceleCart\Sdk;

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Http\CurlTransport;
use ParceleCart\Sdk\Http\TransportInterface;
use ParceleCart\Sdk\Internal\HttpClient;
use ParceleCart\Sdk\Internal\JsonBody;
use ParceleCart\Sdk\Internal\Requester;
use ParceleCart\Sdk\Internal\TokenManager;
use ParceleCart\Sdk\Resource\Auth;
use ParceleCart\Sdk\Resource\Charges;
use ParceleCart\Sdk\Resource\Orders;
use ParceleCart\Sdk\Resource\PaymentLinks;
use ParceleCart\Sdk\Resource\Receivables;
use ParceleCart\Sdk\Resource\Sales;
use ParceleCart\Sdk\Resource\Simulator;
use ParceleCart\Sdk\Token\InMemoryTokenStore;
use ParceleCart\Sdk\Token\TokenStoreInterface;

/**
 * Cliente da API da ParceleCart.
 *
 * ```php
 * $parcelecart = new ParceleCart([
 *     'clientId' => (string) getenv('PARCELECART_CLIENT_ID'),
 *     'clientSecret' => (string) getenv('PARCELECART_CLIENT_SECRET'),
 *     'environment' => 'sandbox',
 * ]);
 * $link = $parcelecart->paymentLinks()->create([...]);
 * ```
 *
 * O login acontece na primeira chamada e o token é renovado sozinho.
 *
 * @phpstan-type ParceleCartOptions array{
 *     clientId: string,
 *     clientSecret: string,
 *     environment?: 'sandbox'|'production'|null,
 *     baseUrl?: string|null,
 *     timeout?: int|float,
 *     maxRetries?: int,
 *     transport?: TransportInterface|null,
 *     tokenStore?: TokenStoreInterface|null
 * }
 */
final class ParceleCart
{
    /** Versão do SDK, enviada no `User-Agent`. */
    public const VERSION = '0.1.0';

    /** Endereço de cada ambiente. */
    public const ENVIRONMENT_URLS = [
        Environment::SANDBOX => 'https://api-sandbox.parcelecart.com.br',
        Environment::PRODUCTION => 'https://api.parcelecart.com.br',
    ];

    private const OPTIONS = [
        'clientId',
        'clientSecret',
        'environment',
        'baseUrl',
        'timeout',
        'maxRetries',
        'transport',
        'tokenStore',
    ];

    private string $baseUrl;
    private string $clientId;
    private float $timeout;
    private int $maxRetries;
    private TransportInterface $transport;
    private TokenStoreInterface $tokenStore;

    private Auth $auth;
    private PaymentLinks $paymentLinks;
    private Charges $charges;
    private Orders $orders;
    private Sales $sales;
    private Receivables $receivables;
    private Simulator $simulator;

    /**
     * @param ParceleCartOptions $options
     *   - `clientId` e `clientSecret` (obrigatórios): credenciais do integrador.
     *   - `environment`: `'sandbox'` ou `'production'` (obrigatório sem `baseUrl`).
     *   - `baseUrl`: outro endereço da API (substitui o `environment`).
     *   - `timeout`: tempo máximo de cada chamada, em segundos (padrão 30).
     *   - `maxRetries`: quantas vezes repetir uma consulta (GET) em falha de rede,
     *     429, 502, 503 ou 504 (padrão 2). POST nunca é repetido.
     *   - `transport`: outro cliente HTTP (padrão {@see CurlTransport}).
     *   - `tokenStore`: onde guardar o token (padrão {@see InMemoryTokenStore}).
     * @throws \InvalidArgumentException Opção faltando ou inválida (antes de chamar a API).
     */
    public function __construct(array $options)
    {
        [$clientId, $clientSecret, $environment, $baseUrl, $timeout, $maxRetries, $transport, $tokenStore, $unknown]
            = self::read($options);
        // O array tem o clientSecret: zerado para não aparecer na pilha de uma exceção.
        $options = [];

        if ($unknown !== []) {
            throw new \InvalidArgumentException(
                'Opção desconhecida: ' . implode(', ', $unknown) . '. Opções aceitas: ' . implode(', ', self::OPTIONS) . '.'
            );
        }
        if (!is_string($clientId) || trim($clientId) === '') {
            throw new \InvalidArgumentException('Informe o clientId.');
        }
        if (!is_string($clientSecret) || trim($clientSecret) === '') {
            throw new \InvalidArgumentException('Informe o clientSecret.');
        }
        $this->clientId = $clientId;
        $this->baseUrl = self::resolveBaseUrl($environment, $baseUrl);

        if ((!is_int($timeout) && !is_float($timeout)) || $timeout <= 0) {
            throw new \InvalidArgumentException('timeout deve ser maior que zero (segundos).');
        }
        $this->timeout = (float) $timeout;

        if (!is_int($maxRetries) || $maxRetries < 0) {
            throw new \InvalidArgumentException('maxRetries deve ser um inteiro maior ou igual a zero.');
        }
        $this->maxRetries = $maxRetries;

        if ($transport !== null && !$transport instanceof TransportInterface) {
            throw new \InvalidArgumentException('transport deve implementar ' . TransportInterface::class . '.');
        }
        $this->transport = $transport ?? new CurlTransport();

        if ($tokenStore !== null && !$tokenStore instanceof TokenStoreInterface) {
            throw new \InvalidArgumentException('tokenStore deve implementar ' . TokenStoreInterface::class . '.');
        }
        $this->tokenStore = $tokenStore ?? new InMemoryTokenStore();

        $http = new HttpClient($this->baseUrl, $this->timeout, $this->maxRetries, $this->transport);

        // O segredo fica só dentro desta função: não vira propriedade do cliente.
        $login = static function () use ($http, $clientId, $clientSecret): string {
            $payload = ['clientId' => $clientId, 'clientSecret' => $clientSecret];
            $body = JsonBody::take($payload);
            $result = $http->send('POST', '/v1/auth/login', [], $body, null);
            $token = is_array($result) ? ($result['token'] ?? null) : null;
            if (!is_string($token) || $token === '') {
                throw new AuthenticationException('ParceleCart não devolveu o token no login', 200);
            }
            return $token;
        };
        $key = 'parcelecart_' . sha1($this->baseUrl . '|' . $clientId);
        $requester = new Requester($http, new TokenManager($this->tokenStore, $key, $login));

        $this->auth = new Auth($requester);
        $this->paymentLinks = new PaymentLinks($requester);
        $this->charges = new Charges($requester);
        $this->orders = new Orders($requester);
        $this->sales = new Sales($requester);
        $this->receivables = new Receivables($requester);
        $this->simulator = new Simulator($requester);
    }

    /** Links de pagamento: criar, listar, consultar, cancelar e comprovante. */
    public function paymentLinks(): PaymentLinks
    {
        return $this->paymentLinks;
    }

    /** Cobranças: cartão de crédito, Pix QR Code e Bolepix. */
    public function charges(): Charges
    {
        return $this->charges;
    }

    /** Pedidos associados a links ou vendas. */
    public function orders(): Orders
    {
        return $this->orders;
    }

    /** Vendas. */
    public function sales(): Sales
    {
        return $this->sales;
    }

    /** Recebíveis do dia e do mês. */
    public function receivables(): Receivables
    {
        return $this->receivables;
    }

    /** Simulador de taxas. */
    public function simulator(): Simulator
    {
        return $this->simulator;
    }

    /** Login e renovação manuais (opcional: o cliente já cuida do token). */
    public function auth(): Auth
    {
        return $this->auth;
    }

    /** Endereço da API usado por este cliente. */
    public function getBaseUrl(): string
    {
        return $this->baseUrl;
    }

    /**
     * O que aparece em var_dump() e print_r(): nunca o segredo nem o token.
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'baseUrl' => $this->baseUrl,
            'clientId' => $this->clientId,
            'clientSecret' => '***',
            'timeout' => $this->timeout,
            'maxRetries' => $this->maxRetries,
            'transport' => get_class($this->transport),
            'tokenStore' => get_class($this->tokenStore),
        ];
    }

    /**
     * O cliente guarda credenciais: não pode ser serializado (sessão, cache).
     *
     * @return array<string, mixed>
     */
    public function __serialize(): array
    {
        throw new \LogicException('O cliente da ParceleCart não pode ser serializado (guarda credenciais). Crie um novo em cada processo.');
    }

    /**
     * Lê as opções sem validar (validar aqui poria o array, com o segredo, na pilha de uma exceção).
     *
     * @param array<mixed> $options
     * @return array{0: mixed, 1: mixed, 2: mixed, 3: mixed, 4: mixed, 5: mixed, 6: mixed, 7: mixed, 8: list<string>}
     */
    private static function read(array $options): array
    {
        $unknown = [];
        foreach (array_keys($options) as $key) {
            if (!in_array($key, self::OPTIONS, true)) {
                $unknown[] = (string) $key;
            }
        }
        return [
            $options['clientId'] ?? null,
            $options['clientSecret'] ?? null,
            $options['environment'] ?? null,
            $options['baseUrl'] ?? null,
            $options['timeout'] ?? 30,
            $options['maxRetries'] ?? 2,
            $options['transport'] ?? null,
            $options['tokenStore'] ?? null,
            $unknown,
        ];
    }

    /**
     * @param mixed $environment
     * @param mixed $baseUrl
     */
    private static function resolveBaseUrl($environment, $baseUrl): string
    {
        if ($baseUrl !== null) {
            if (!is_string($baseUrl) || preg_match('#^https?://#i', $baseUrl) !== 1) {
                throw new \InvalidArgumentException('baseUrl deve começar com http:// ou https://.');
            }
            return rtrim($baseUrl, '/');
        }
        if ($environment === null) {
            throw new \InvalidArgumentException("Informe o environment: 'sandbox' ou 'production'.");
        }
        if (!is_string($environment) || !isset(self::ENVIRONMENT_URLS[$environment])) {
            throw new \InvalidArgumentException("environment inválido: use 'sandbox' ou 'production'.");
        }
        return self::ENVIRONMENT_URLS[$environment];
    }
}

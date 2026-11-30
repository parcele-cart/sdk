<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\ParceleCart;
use ParceleCart\Sdk\Tests\Support\FakeTransport;
use PHPUnit\Framework\TestCase;

abstract class ClientTestCase extends TestCase
{
    protected const BASE = 'https://api.teste.local';
    protected const SECRET = 'segredo-de-teste-123';
    protected const CARD_NUMBER = '4111111111111111';
    protected const CARD_CVV = '9173';
    protected const CARD_HOLDER = 'TITULAR SIGILOSO';

    /**
     * @param array<string, mixed> $extra
     */
    protected static function client(FakeTransport $transport, array $extra = []): ParceleCart
    {
        /** @var array{clientId: string, clientSecret: string} $options */
        $options = array_merge([
            'clientId' => 'cliente-teste',
            'clientSecret' => self::SECRET,
            'baseUrl' => self::BASE,
            'transport' => $transport,
        ], $extra);
        return new ParceleCart($options);
    }

    /**
     * @return array<string, mixed>
     */
    protected static function cardRequest(): array
    {
        return [
            'customer' => ['name' => 'Cliente Teste', 'email' => 'cliente@exemplo.com', 'document' => '00000000000'],
            'payment' => ['paymentMethod' => 'CREDIT_CARD', 'installment' => 1],
            'cardInfo' => [
                'number' => self::CARD_NUMBER,
                'holderName' => self::CARD_HOLDER,
                'month' => 12,
                'year' => 2030,
                'cvv' => self::CARD_CVV,
            ],
            'paymentLink' => ['valueBrute' => 10000, 'orders' => [['orderIds' => ['PEDIDO-1']]], 'expirationDate' => '2026-12-31'],
        ];
    }

    /**
     * Argumentos das chamadas do SDK guardados na pilha da exceção (o que um
     * var_export()/serialize() da exceção mostraria além do código do app).
     *
     * @return list<mixed>
     */
    protected static function sdkFrameArgs(\Throwable $error): array
    {
        $args = [];
        for ($current = $error; $current !== null; $current = $current->getPrevious()) {
            foreach ($current->getTrace() as $frame) {
                $class = $frame['class'] ?? '';
                if (strpos($class, 'ParceleCart\\Sdk\\') === 0 && strpos($class, 'ParceleCart\\Sdk\\Tests\\') !== 0) {
                    $args[] = $frame['args'] ?? [];
                }
            }
        }
        return $args;
    }

    /**
     * @return \Throwable
     */
    protected static function catchThrowable(callable $call): \Throwable
    {
        try {
            $call();
        } catch (\Throwable $throwable) {
            return $throwable;
        }
        self::fail('Era esperada uma exceção.');
    }
}

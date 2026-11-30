<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Model\CreditCardChargeResultStatus;
use ParceleCart\Sdk\ParceleCart;
use ParceleCart\Sdk\Tests\Support\FakeTransport;
use ParceleCart\Sdk\Tests\Support\Fixtures;
use ParceleCart\Sdk\Token\InMemoryTokenStore;

final class AuthenticationTest extends ClientTestCase
{
    /**
     * @testdox U01 faz login na primeira chamada e manda o Bearer no recurso
     */
    public function testU01LogsInOnFirstCallAndSendsBearer(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-create'))
        );
        $link = self::client($transport)->paymentLinks()->create([
            'valueLiquid' => 15075,
            'expirationDate' => '2026-12-31',
            'orders' => [['orderIds' => ['PEDIDO-123']]],
        ]);

        self::assertStringContainsString('/link/', (string) $link->paymentUrl);
        self::assertCount(2, $transport->requests);
        [$login, $create] = $transport->requests;
        self::assertSame('POST', $login->getMethod());
        self::assertSame(self::BASE . '/v1/auth/login', $login->getUrl());
        self::assertSame(['clientId' => 'cliente-teste', 'clientSecret' => self::SECRET], $transport->body(0));
        self::assertNull($login->getHeader('Authorization'));
        self::assertSame('Bearer ' . Fixtures::token(), $create->getHeader('Authorization'));
        self::assertSame('parcelecart-sdk-php/' . ParceleCart::VERSION, $create->getHeader('User-Agent'));
        self::assertSame('application/json', $create->getHeader('Accept'));
        self::assertSame('application/json', $create->getHeader('Content-Type'));
    }

    /**
     * @testdox U01 auth()->login e auth()->refreshToken não levam Authorization
     */
    public function testU01ManualAuthRoutesHaveNoAuthorization(): void
    {
        $renewed = Fixtures::token('auth-login-renewed');
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, ['newToken' => $renewed, 'message' => 'ok', 'isValidRequest' => true])
        );
        $parcelecart = self::client($transport);
        $login = $parcelecart->auth()->login(['clientId' => 'x', 'clientSecret' => 'y']);
        $refreshed = $parcelecart->auth()->refreshToken(['token' => (string) $login->token]);

        self::assertSame(Fixtures::token(), $login->token);
        self::assertSame($renewed, $refreshed->newToken);
        self::assertTrue($refreshed->isValidRequest);
        foreach ($transport->requests as $request) {
            self::assertNull($request->getHeader('Authorization'));
        }
    }

    /**
     * @testdox U02 reaproveita o token na segunda chamada
     */
    public function testU02ReusesToken(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $parcelecart = self::client($transport);
        $parcelecart->paymentLinks()->cancel('a');
        $parcelecart->paymentLinks()->cancel('b');

        self::assertSame(1, $transport->logins());
        self::assertCount(3, $transport->requests);
    }

    /**
     * @testdox U03 clientes que compartilham o tokenStore fazem um login só (no PHP não há chamadas simultâneas no mesmo processo)
     */
    public function testU03SharedTokenStoreMeansSingleLogin(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $store = new InMemoryTokenStore();
        // Dois clientes, como duas requisições web do mesmo processo.
        self::client($transport, ['tokenStore' => $store])->paymentLinks()->cancel('a');
        self::client($transport, ['tokenStore' => $store])->paymentLinks()->cancel('b');

        self::assertSame(1, $transport->logins());
        self::assertSame('Bearer ' . Fixtures::token(), $transport->requests[2]->getHeader('Authorization'));
    }

    /**
     * @testdox U04 com 401 no recurso, faz login de novo e repete uma única vez
     */
    public function testU04RetriesOnceAfter401(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(401, Fixtures::load('error-401')),
            FakeTransport::json(200, Fixtures::load('auth-login-renewed')),
            FakeTransport::json(200, Fixtures::load('credit-card-pay'))
        );
        $result = self::client($transport)->charges()->payWithCreditCard(self::cardRequest());

        self::assertSame(CreditCardChargeResultStatus::PAGO, $result->status);
        self::assertSame(
            ['/v1/auth/login', '/v1/payment/credit-card/pay', '/v1/auth/login', '/v1/payment/credit-card/pay'],
            $transport->paths(self::BASE)
        );
        self::assertSame('Bearer ' . Fixtures::token('auth-login-renewed'), $transport->requests[3]->getHeader('Authorization'));
        self::assertSame($transport->body(1), $transport->body(3));
    }

    /**
     * @testdox U05 com 401 de novo depois do novo login, lança AuthenticationException sem laço
     */
    public function testU05SecondUnauthorizedThrowsWithoutLoop(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(401, Fixtures::load('error-401')),
            FakeTransport::json(200, Fixtures::load('auth-login-renewed')),
            FakeTransport::json(401, Fixtures::load('error-401'))
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->sales()->get('venda-1');
        });

        self::assertInstanceOf(AuthenticationException::class, $error);
        self::assertCount(4, $transport->requests);
    }

    /**
     * @testdox U06 com 401 no próprio login, lança AuthenticationException sem laço
     */
    public function testU06LoginUnauthorizedThrowsWithoutLoop(): void
    {
        $transport = new FakeTransport(FakeTransport::json(401, Fixtures::load('error-401')));
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->sales()->get('venda-1');
        });

        self::assertInstanceOf(AuthenticationException::class, $error);
        self::assertSame(401, $error->getStatus());
        self::assertSame(['Credenciais inválidas'], $error->getMessages());
        self::assertSame('ParceleCart respondeu 401: Credenciais inválidas', $error->getMessage());
        self::assertCount(1, $transport->requests);
    }

    /**
     * @testdox U06 login sem token na resposta vira AuthenticationException
     */
    public function testU06LoginWithoutTokenThrows(): void
    {
        $transport = new FakeTransport(FakeTransport::json(200, ['message' => 'ok']));
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->sales()->get('venda-1');
        });

        self::assertInstanceOf(AuthenticationException::class, $error);
        self::assertSame('ParceleCart não devolveu o token no login', $error->getMessage());
    }

    /**
     * @testdox U07 renova antes de vencer quando faltam menos de 60 s
     */
    public function testU07RenewsTokenCloseToExpiry(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, ['token' => Fixtures::jwt('quase-vencendo', time() + 30)]),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel')),
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $parcelecart = self::client($transport);
        $parcelecart->paymentLinks()->cancel('a');
        $parcelecart->paymentLinks()->cancel('b');

        self::assertSame(2, $transport->logins());
        self::assertSame('Bearer ' . Fixtures::token(), $transport->requests[3]->getHeader('Authorization'));
    }

    /**
     * @testdox U07 token sem exp legível vale 240 minutos e é reaproveitado
     */
    public function testU07TokenWithoutExpUsesDefaultLifetime(): void
    {
        $store = new InMemoryTokenStore();
        $transport = new FakeTransport(
            FakeTransport::json(200, ['token' => 'token-opaco-sem-exp']),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $parcelecart = self::client($transport, ['tokenStore' => $store]);
        $parcelecart->paymentLinks()->cancel('a');
        $parcelecart->paymentLinks()->cancel('b');

        self::assertSame(1, $transport->logins());
        $key = 'parcelecart_' . sha1(self::BASE . '|cliente-teste');
        $token = $store->get($key);
        self::assertNotNull($token);
        self::assertEqualsWithDelta(time() + 240 * 60, $token->getExpiresAt(), 5);
    }
}

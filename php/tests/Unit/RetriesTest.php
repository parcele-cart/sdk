<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Exception\ConnectionException;
use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Http\TransportException;
use ParceleCart\Sdk\Tests\Support\FakeTransport;
use ParceleCart\Sdk\Tests\Support\Fixtures;

final class RetriesTest extends ClientTestCase
{
    /**
     * @testdox U10 repete GET em 503
     */
    public function testU10RetriesGetOn503(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(503, ['message' => 'indisponível']),
            FakeTransport::json(200, Fixtures::load('receivable-monthly'))
        );
        $days = self::client($transport, ['maxRetries' => 1])->receivables()->getMonthly(2026, 12);

        self::assertCount(2, $days);
        self::assertSame('2026-12-01', $days[0]->day);
        self::assertCount(3, $transport->requests);
    }

    /**
     * @testdox U11 não repete POST em 503
     */
    public function testU11DoesNotRetryPostOn503(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(503, ['message' => 'indisponível'])
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport, ['maxRetries' => 2])->charges()->payWithCreditCard(self::cardRequest());
        });

        self::assertInstanceOf(ParceleCartException::class, $error);
        self::assertSame(503, $error->getStatus());
        self::assertCount(2, $transport->requests);
    }

    /**
     * @testdox U11 não repete POST em falha de rede
     */
    public function testU11DoesNotRetryPostOnNetworkFailure(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::offline()
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport, ['maxRetries' => 2])->paymentLinks()->cancel('link-1');
        });

        self::assertInstanceOf(ConnectionException::class, $error);
        self::assertCount(2, $transport->requests);
    }

    /**
     * @testdox U12 repete GET em falha de rede e desiste depois de maxRetries
     */
    public function testU12RetriesGetOnNetworkFailureThenGivesUp(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::offline(),
            FakeTransport::offline()
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport, ['maxRetries' => 1])->sales()->get('venda-1');
        });

        self::assertInstanceOf(ConnectionException::class, $error);
        self::assertSame(0, $error->getStatus());
        self::assertSame('Não foi possível conectar à ParceleCart: Could not resolve host: api.teste.local', $error->getMessage());
        self::assertInstanceOf(TransportException::class, $error->getPrevious());
        self::assertCount(3, $transport->requests);
    }

    /**
     * @testdox U12 tempo esgotado vira ConnectionException
     */
    public function testU12TimeoutBecomesConnectionException(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::timeout()
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport, ['timeout' => 0.05, 'maxRetries' => 0])->sales()->get('venda-1');
        });

        self::assertInstanceOf(ConnectionException::class, $error);
        self::assertSame(0, $error->getStatus());
        self::assertSame('Sem resposta da ParceleCart em 0,05 s', $error->getMessage());
        self::assertSame(0.05, $transport->requests[1]->getTimeout());
    }
}

<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Exception\BadRequestException;
use ParceleCart\Sdk\Exception\NotFoundException;
use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Model\CardInfo;
use ParceleCart\Sdk\Model\CreditCardChargeRequest;
use ParceleCart\Sdk\Tests\Support\FakeTransport;
use ParceleCart\Sdk\Tests\Support\Fixtures;

final class ErrorsTest extends ClientTestCase
{
    /**
     * @testdox U08 400 vira BadRequestException com as mensagens da API
     */
    public function testU08BadRequest(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(400, Fixtures::load('error-400'))
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->paymentLinks()->create(['valueLiquid' => 0, 'expirationDate' => 'x', 'orders' => []]);
        });

        self::assertInstanceOf(BadRequestException::class, $error);
        self::assertInstanceOf(ParceleCartException::class, $error);
        self::assertSame(400, $error->getStatus());
        self::assertSame(Fixtures::object('error-400')['message'], $error->getMessages());
        self::assertSame('/v1/payment-link', $error->getPath());
        self::assertSame(Fixtures::load('error-400'), $error->getBody());
        self::assertSame(
            'ParceleCart respondeu 400: valueLiquid deve ser maior que zero; expirationDate deve estar no formato AAAA-MM-DD',
            $error->getMessage()
        );
    }

    /**
     * @testdox U08 aceita message em texto solto e corpo que não é JSON
     */
    public function testU08LooseMessageAndNonJsonBody(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(500, ['message' => 'Erro interno']),
            FakeTransport::text(500, '<html>Bad Gateway</html>')
        );
        $orders = self::client($transport, ['maxRetries' => 0])->orders();
        $first = self::catchThrowable(static function () use ($orders): void {
            $orders->upsert(['idTypeAllocated' => 'x', 'typeAllocated' => 'PAYMENTS', 'orders' => []]);
        });
        $second = self::catchThrowable(static function () use ($orders): void {
            $orders->upsert(['idTypeAllocated' => 'x', 'typeAllocated' => 'PAYMENTS', 'orders' => []]);
        });

        self::assertSame(ParceleCartException::class, get_class($first));
        self::assertInstanceOf(ParceleCartException::class, $first);
        self::assertSame(['Erro interno'], $first->getMessages());
        self::assertInstanceOf(ParceleCartException::class, $second);
        self::assertSame(500, $second->getStatus());
        self::assertSame(['<html>Bad Gateway</html>'], $second->getMessages());
        self::assertSame('<html>Bad Gateway</html>', $second->getBody());
    }

    /**
     * @testdox U08 resposta 2xx que não é JSON vira ParceleCartException
     */
    public function testU08SuccessWithNonJsonBody(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::text(200, 'ok')
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->sales()->get('venda-1');
        });

        self::assertInstanceOf(ParceleCartException::class, $error);
        self::assertStringContainsString('corpo que não é JSON', $error->getMessage());
        self::assertSame(200, $error->getStatus());
        self::assertNull($error->getBody());
    }

    /**
     * @testdox U08 login 2xx que não é JSON vira erro sem o corpo (que poderia trazer o token)
     */
    public function testU08LoginNonJsonBodyIsNotKeptInError(): void
    {
        $leak = 'token=eyJ-TOKEN-NO-CORPO-NAO-JSON';
        $transport = new FakeTransport(FakeTransport::text(200, $leak));
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->sales()->get('venda-1');
        });

        self::assertInstanceOf(ParceleCartException::class, $error);
        self::assertSame('ParceleCart respondeu 200 com um corpo que não é JSON', $error->getMessage());
        self::assertNull($error->getBody());
        self::assertSame([], $error->getMessages());
        foreach (self::dumps($error) as $dump) {
            self::assertStringNotContainsString($leak, $dump);
        }
    }

    /**
     * @testdox U15 corpo só com espaços conta como vazio (sucesso e erro)
     */
    public function testU15WhitespaceOnlyBodyIsEmpty(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::text(200, " \n\t "),
            FakeTransport::text(200, "\r\n"),
            FakeTransport::text(500, "  \n ")
        );
        $parcelecart = self::client($transport, ['maxRetries' => 0]);
        $parcelecart->orders()->upsert(['idTypeAllocated' => 'x', 'typeAllocated' => 'PAYMENTS']);
        $sale = $parcelecart->sales()->get('venda-1');
        $error = self::catchThrowable(static function () use ($parcelecart): void {
            $parcelecart->sales()->get('venda-2');
        });

        self::assertNull($sale->id);
        self::assertSame([], $sale->toArray());
        self::assertInstanceOf(ParceleCartException::class, $error);
        self::assertSame(500, $error->getStatus());
        self::assertSame('ParceleCart respondeu 500', $error->getMessage());
        self::assertNull($error->getBody());
    }

    /**
     * @testdox U09 404 vira NotFoundException
     */
    public function testU09NotFound(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(404, Fixtures::load('error-404'))
        );
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->paymentLinks()->get('inexistente');
        });

        self::assertInstanceOf(NotFoundException::class, $error);
        self::assertSame(404, $error->getStatus());
        self::assertSame(['Link de pagamento não encontrado'], $error->getMessages());
    }

    /**
     * @testdox U16 número do cartão, CVV, titular, segredo e token nunca aparecem no erro (array)
     */
    public function testU16CardDataNeverInErrorWithArrayRequest(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(400, Fixtures::load('error-400'))
        );
        $parcelecart = self::client($transport);
        $error = self::catchThrowable(static function () use ($parcelecart): void {
            $parcelecart->charges()->payWithCreditCard(self::cardRequest());
        });

        self::assertInstanceOf(BadRequestException::class, $error);
        self::assertNoSecrets(self::dumps($error));
    }

    /**
     * @testdox U16 número do cartão, CVV, titular, segredo e token nunca aparecem no erro (objeto e falha de rede)
     */
    public function testU16CardDataNeverInErrorWithModelRequest(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::offline()
        );
        $parcelecart = self::client($transport);
        $request = CreditCardChargeRequest::fromArray(self::cardRequest());
        $error = self::catchThrowable(static function () use ($parcelecart, $request): void {
            $parcelecart->charges()->payWithCreditCard($request);
        });

        self::assertInstanceOf(ParceleCartException::class, $error);
        self::assertSame(0, $error->getStatus());
        self::assertNoSecrets(self::dumps($error));
        // O modelo do cartão também esconde os dados em var_dump()/print_r().
        $cardInfo = $request->cardInfo;
        self::assertInstanceOf(CardInfo::class, $cardInfo);
        self::assertNoSecrets([print_r($request, true), self::varDump($request)]);
        self::assertSame(self::CARD_NUMBER, $cardInfo->number);
    }

    /**
     * @testdox U16 o segredo e o token não aparecem ao inspecionar o cliente
     */
    public function testU16ClientDumpHasNoSecrets(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $parcelecart = self::client($transport);
        $parcelecart->paymentLinks()->cancel('a');

        self::assertNoSecrets([
            print_r($parcelecart, true),
            self::varDump($parcelecart),
            var_export($parcelecart, true),
            (string) json_encode($parcelecart),
        ]);
        $error = self::catchThrowable(static function () use ($parcelecart): void {
            serialize($parcelecart);
        });
        self::assertInstanceOf(\LogicException::class, $error);
        self::assertStringContainsString('não pode ser serializado', $error->getMessage());
    }

    /**
     * Tudo o que um log ou uma tela de erro costuma mostrar de uma exceção.
     *
     * @return list<string>
     */
    private static function dumps(\Throwable $error): array
    {
        $frames = self::sdkFrameArgs($error);
        self::assertNotSame([], $frames);
        $dumps = [
            $error->getMessage(),
            (string) $error,
            $error->getTraceAsString(),
            print_r($error, true),
            self::varDump($error),
            (string) json_encode($error),
            var_export($frames, true),
            print_r($frames, true),
            self::varDump($frames),
            serialize($frames),
        ];
        $previous = $error->getPrevious();
        if ($previous !== null) {
            $dumps[] = (string) $previous;
        }
        return $dumps;
    }

    /**
     * @param list<string> $dumps
     */
    private static function assertNoSecrets(array $dumps): void
    {
        foreach ($dumps as $dump) {
            self::assertStringNotContainsString(self::CARD_NUMBER, $dump);
            self::assertStringNotContainsString(self::CARD_CVV, $dump);
            self::assertStringNotContainsString(self::CARD_HOLDER, $dump);
            self::assertStringNotContainsString(self::SECRET, $dump);
            self::assertStringNotContainsString(Fixtures::token(), $dump);
        }
    }

    /**
     * @param mixed $value
     */
    private static function varDump($value): string
    {
        ob_start();
        var_dump($value);
        return (string) ob_get_clean();
    }
}

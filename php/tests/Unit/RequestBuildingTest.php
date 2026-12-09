<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Model\CreditCardChargeRequestPaymentFeePayer;
use ParceleCart\Sdk\Model\CreditCardChargeResultFeePayer;
use ParceleCart\Sdk\Model\DateType;
use ParceleCart\Sdk\Model\FeeSimulationRequest;
use ParceleCart\Sdk\Model\FeeSimulationRequestFeePayer;
use ParceleCart\Sdk\Model\LinkMethod;
use ParceleCart\Sdk\Model\ListSalesParams;
use ParceleCart\Sdk\Model\ListSalesParamsTypeOfPayment;
use ParceleCart\Sdk\Model\OrderInput;
use ParceleCart\Sdk\Model\PaymentLink;
use ParceleCart\Sdk\Model\PaymentLinkRequest;
use ParceleCart\Sdk\Model\PaymentLinkStatus;
use ParceleCart\Sdk\Model\TypeAllocated;
use ParceleCart\Sdk\Tests\Support\FakeTransport;
use ParceleCart\Sdk\Tests\Support\Fixtures;

final class RequestBuildingTest extends ClientTestCase
{
    /**
     * @testdox U13 parâmetros de consulta: mesmos nomes, vazios ficam de fora
     */
    public function testU13QueryParameters(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-list'))
        );
        $page = self::client($transport)->paymentLinks()->list([
            'dateType' => DateType::CREATION,
            'startDate' => '2026-09-01',
            'endDate' => '2026-09-30',
            'startTime' => '00:00:00',
            'endTime' => '23:59:59',
            'page' => 2,
            'status' => null,
            'order' => '',
        ]);

        $edges = $page->edges ?? [];
        self::assertNotNull($edges[0]->node ?? null);
        self::assertSame(PaymentLinkStatus::PENDENTE, $edges[0]->node->status);
        self::assertSame(1, $page->pageInfo !== null ? $page->pageInfo->totalItems : null);

        $url = parse_url($transport->requests[1]->getUrl());
        self::assertIsArray($url);
        self::assertSame('/v1/payment-link/list', $url['path'] ?? null);
        parse_str($url['query'] ?? '', $query);
        self::assertSame([
            'dateType' => 'CREATION',
            'startDate' => '2026-09-01',
            'endDate' => '2026-09-30',
            'startTime' => '00:00:00',
            'endTime' => '23:59:59',
            'page' => '2',
        ], $query);
        self::assertNull($transport->requests[1]->getBody());
        self::assertNull($transport->requests[1]->getHeader('Content-Type'));
    }

    /**
     * @testdox U13 parâmetros de consulta pelo modelo, com acento codificado
     */
    public function testU13QueryParametersFromModel(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, ['pageInfo' => ['totalItems' => 0], 'edges' => []])
        );
        $params = new ListSalesParams();
        $params->startDate = '2026-09-01';
        $params->endDate = '2026-09-30';
        $params->startTime = '00:00:00';
        $params->endTime = '23:59:59';
        $params->typeOfPayment = ListSalesParamsTypeOfPayment::CREDITO_A_VISTA;
        $params->limit = 5;
        $page = self::client($transport)->sales()->list($params);

        self::assertSame([], $page->edges);
        self::assertSame(
            self::BASE . '/v1/sale/list?limit=5&startDate=2026-09-01&endDate=2026-09-30&startTime=00%3A00%3A00'
            . '&endTime=23%3A59%3A59&typeOfPayment=Cr%C3%A9dito%20%C3%A0%20Vista',
            $transport->requests[1]->getUrl()
        );
    }

    /**
     * @testdox U13 parâmetros de caminho são codificados
     */
    public function testU13PathParametersAreEncoded(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, [])
        );
        self::client($transport)->paymentLinks()->get('a/b c');

        self::assertSame(self::BASE . '/v1/payment-link/a%2Fb%20c', $transport->requests[1]->getUrl());
    }

    /**
     * @testdox U13 cancel não manda corpo nem Content-Type
     */
    public function testU13CancelHasNoBody(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-cancel'))
        );
        $result = self::client($transport)->paymentLinks()->cancel('link-1');

        self::assertStringContainsString('cancelado', (string) $result->message);
        self::assertSame('POST', $transport->requests[1]->getMethod());
        self::assertSame(self::BASE . '/v1/payment-link/cancel/link-1', $transport->requests[1]->getUrl());
        self::assertNull($transport->requests[1]->getBody());
        self::assertNull($transport->requests[1]->getHeader('Content-Type'));
    }

    /**
     * @testdox U13 o corpo aceita o modelo, com modelos dentro, e omite os nulos
     */
    public function testU13RequestBodyFromModel(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, Fixtures::load('payment-link-create')),
            FakeTransport::json(200, Fixtures::load('payment-link-create'))
        );
        $order = new OrderInput();
        $order->orderIds = ['PEDIDO-123'];
        $request = new PaymentLinkRequest();
        $request->valueLiquid = 15075;
        $request->expirationDate = '2026-12-31';
        $request->orders = [$order];
        $request->availableLinkMethods = [LinkMethod::PIX_QR_CODE, LinkMethod::CARD];
        $parcelecart = self::client($transport);
        $link = $parcelecart->paymentLinks()->create($request);
        // Array com um modelo dentro e um campo nulo.
        $parcelecart->paymentLinks()->create([
            'valueLiquid' => 15075,
            'expirationDate' => '2026-12-31',
            'orders' => [$order],
            'availableLinkMethods' => [LinkMethod::PIX_QR_CODE, LinkMethod::CARD],
            'urlRedirect' => null,
        ]);

        self::assertInstanceOf(PaymentLink::class, $link);
        $expected = '{"valueLiquid":15075,"expirationDate":"2026-12-31","orders":[{"orderIds":["PEDIDO-123"]}],'
            . '"availableLinkMethods":["PIX_QR_CODE","CARD"]}';
        self::assertSame($expected, $transport->requests[1]->getBody());
        self::assertSame($expected, $transport->requests[2]->getBody());
    }

    /**
     * @testdox U14 recebíveis: número ganha dois dígitos, texto passa como veio
     */
    public function testU14ReceivablesPath(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200, ['cardReceivables' => [['creditValue' => 'R$ 10,00', 'brand' => 'VISA']], 'pixReceivables' => 'R$ 0,00']),
            FakeTransport::json(200, [])
        );
        $parcelecart = self::client($transport);
        $daily = $parcelecart->receivables()->getDaily(2026, 9, 2);
        $monthly = $parcelecart->receivables()->getMonthly('2026', '11');

        self::assertSame(self::BASE . '/v1/receivable/date/2026/09/02', $transport->requests[1]->getUrl());
        self::assertSame(self::BASE . '/v1/receivable/2026/11', $transport->requests[2]->getUrl());
        self::assertSame('R$ 10,00', ($daily->cardReceivables ?? [])[0]->creditValue ?? null);
        self::assertSame([], $monthly);
    }

    /**
     * @testdox U15 orders()->upsert envia o JSON e aceita corpo vazio
     */
    public function testU15OrdersUpsert(): void
    {
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(200)
        );
        $body = [
            'idTypeAllocated' => 'link-1',
            'typeAllocated' => TypeAllocated::PAYMENTS,
            'orders' => [['orderIds' => ['PEDIDO-1'], 'description' => 'Pedido de teste']],
        ];
        self::client($transport)->orders()->upsert($body);

        self::assertSame($body, $transport->body(1));
        self::assertSame('application/json', $transport->requests[1]->getHeader('Content-Type'));
        self::assertSame(self::BASE . '/v1/order', $transport->requests[1]->getUrl());
    }

    /**
     * @testdox U15 feePayer é opcional: vai como veio e, sem ele, fica de fora
     */
    public function testU15FeePayerIsOptional(): void
    {
        $paid = Fixtures::load('credit-card-pay');
        $paid['feePayer'] = 'ESTABLISHMENT';
        $transport = new FakeTransport(
            FakeTransport::json(200, Fixtures::load('auth-login')),
            FakeTransport::json(201, $paid),
            FakeTransport::json(201, Fixtures::load('credit-card-pay')),
            FakeTransport::json(200, []),
            FakeTransport::json(200, [])
        );
        $parcelecart = self::client($transport);
        $request = self::cardRequest();
        $request['payment']['feePayer'] = CreditCardChargeRequestPaymentFeePayer::ESTABLISHMENT;
        $simulation = new FeeSimulationRequest();
        $simulation->value = 10000;
        $simulation->typeOut = 'CENTS';
        $simulation->feePayer = FeeSimulationRequestFeePayer::CUSTOMER;

        $result = $parcelecart->charges()->payWithCreditCard($request);
        $parcelecart->charges()->payWithCreditCard(self::cardRequest());
        $parcelecart->simulator()->consultPaymentFees($simulation);
        $parcelecart->simulator()->consultPaymentFees(['value' => 10000, 'typeOut' => 'CENTS']);

        self::assertSame(CreditCardChargeResultFeePayer::ESTABLISHMENT, $result->feePayer);
        self::assertSame('{"paymentMethod":"CREDIT_CARD","installment":1,"feePayer":"ESTABLISHMENT"}', json_encode($transport->body(1)['payment']));
        self::assertSame('{"paymentMethod":"CREDIT_CARD","installment":1}', json_encode($transport->body(2)['payment']));
        self::assertSame('{"value":10000,"typeOut":"CENTS","feePayer":"CUSTOMER"}', $transport->requests[3]->getBody());
        self::assertSame('{"value":10000,"typeOut":"CENTS"}', $transport->requests[4]->getBody());
    }

    /**
     * @testdox U17 id "." ou ".." é recusado antes de chamar a API (mudaria a rota)
     */
    public function testU17DotIdsAreRejected(): void
    {
        $transport = new FakeTransport();
        $parcelecart = self::client($transport);
        $calls = [
            static function () use ($parcelecart): void {
                $parcelecart->sales()->get('..');
            },
            static function () use ($parcelecart): void {
                $parcelecart->paymentLinks()->get(' . ');
            },
            static function () use ($parcelecart): void {
                $parcelecart->paymentLinks()->cancel('..');
            },
            static function () use ($parcelecart): void {
                $parcelecart->receivables()->getMonthly('2026', '..');
            },
        ];
        foreach ($calls as $call) {
            $error = self::catchThrowable($call);
            self::assertInstanceOf(\InvalidArgumentException::class, $error);
            self::assertStringContainsString("'.' e '..' não são aceitos", $error->getMessage());
        }
        self::assertCount(0, $transport->requests);

        // Ponto dentro do id continua valendo (vai codificado como veio).
        $ok = new FakeTransport(FakeTransport::json(200, Fixtures::load('auth-login')), FakeTransport::json(200, []));
        self::client($ok)->sales()->get('a.b');
        self::assertSame(self::BASE . '/v1/sale/a.b', $ok->requests[1]->getUrl());
    }

    /**
     * @testdox U17 id vazio é recusado antes de chamar a API
     */
    public function testU17EmptyIdIsRejected(): void
    {
        $transport = new FakeTransport();
        $error = self::catchThrowable(static function () use ($transport): void {
            self::client($transport)->sales()->get('  ');
        });

        self::assertInstanceOf(\InvalidArgumentException::class, $error);
        self::assertSame('Informe o id da venda.', $error->getMessage());
        self::assertCount(0, $transport->requests);
    }

    /**
     * @testdox U17 corpo com tipo errado é recusado antes de chamar a API
     */
    public function testU17WrongBodyTypeIsRejected(): void
    {
        $transport = new FakeTransport();
        $parcelecart = self::client($transport);
        $wrongModel = new PaymentLink();
        $error = self::catchThrowable(static function () use ($parcelecart, $wrongModel): void {
            // @phpstan-ignore-next-line de propósito: modelo errado
            $parcelecart->paymentLinks()->create($wrongModel);
        });

        self::assertInstanceOf(\InvalidArgumentException::class, $error);
        self::assertSame(
            'paymentLinks()->create() espera PaymentLinkRequest ou array; recebeu ParceleCart\Sdk\Model\PaymentLink.',
            $error->getMessage()
        );
        self::assertCount(0, $transport->requests);
    }
}

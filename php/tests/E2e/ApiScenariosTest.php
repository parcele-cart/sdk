<?php

// Cenários contra a API de verdade (sandbox ou release-v2).
// Catálogo e regras: ../../../scenarios/README.md. Rodar: `vendor/bin/phpunit --group e2e`.
// Sem as variáveis de ambiente, tudo aparece como pulado e nada é chamado.

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\E2e;

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Exception\BadRequestException;
use ParceleCart\Sdk\Exception\NotFoundException;
use ParceleCart\Sdk\Model\CreditCardChargeResultStatus;
use ParceleCart\Sdk\Model\DateType;
use ParceleCart\Sdk\Model\LinkMethod;
use ParceleCart\Sdk\Model\OrderInput;
use ParceleCart\Sdk\Model\PaymentLinkStatus;
use ParceleCart\Sdk\Model\ReceivableDaily;
use ParceleCart\Sdk\Model\TypeAllocated;
use ParceleCart\Sdk\ParceleCart;
use ParceleCart\Sdk\Tests\Support\ProductionGuard;
use PHPUnit\Framework\TestCase;

/**
 * @group e2e
 */
final class ApiScenariosTest extends TestCase
{
    private static bool $configured = false;
    private static bool $isProduction = false;
    private static bool $enabled = false;
    private static bool $outsideProduction = false;
    private static bool $cardEnabled = false;
    private static bool $bolepixEnabled = false;
    private static string $skipReason = '';

    private static string $clientId = '';
    private static string $clientSecret = '';
    /** @var array{environment?: 'sandbox'|'production', baseUrl?: string} */
    private static array $target = [];

    private static string $today = '';
    private static string $tomorrow = '';
    private static string $weekAgo = '';
    private static string $year = '';
    private static string $month = '';
    private static string $day = '';
    /** Prefixo dos pedidos desta rodada, para achar no banco. */
    private static string $runTag = '';

    private static ?ParceleCart $parcelecart = null;
    /** @var array<string, true> Links criados nesta rodada; os que ainda estiverem abertos são cancelados no fim. */
    private static array $openLinks = [];
    private static ?string $linkId = null;
    private static ?string $saleId = null;
    private static ?string $paidCardLinkId = null;

    public static function setUpBeforeClass(): void
    {
        self::$clientId = self::env('PARCELECART_CLIENT_ID');
        self::$clientSecret = self::env('PARCELECART_CLIENT_SECRET');
        $environment = self::env('PARCELECART_ENVIRONMENT');
        $baseUrl = self::env('PARCELECART_BASE_URL');

        self::$configured = self::$clientId !== '' && self::$clientSecret !== '' && ($baseUrl !== '' || $environment !== '');
        // Pelo host da URL (minúsculas, sem porta, sem ponto final); URL sem host conta como produção.
        self::$isProduction = ProductionGuard::isProduction($environment, $baseUrl);
        $productionBlocked = self::$isProduction && self::env('PARCELECART_E2E_ALLOW_PRODUCTION') !== '1';

        self::$enabled = self::$configured && !$productionBlocked;
        // Cenários que geram cobrança no banco ou no cartão: nunca em produção.
        self::$outsideProduction = self::$enabled && !self::$isProduction;
        self::$cardEnabled = self::$outsideProduction && self::env('PARCELECART_E2E_CARD') === '1';
        self::$bolepixEnabled = self::$outsideProduction && self::env('PARCELECART_E2E_BOLEPIX') === '1';

        if (!self::$configured) {
            self::$skipReason = 'Pulados: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e PARCELECART_ENVIRONMENT (ou PARCELECART_BASE_URL).';
            return;
        }
        if ($productionBlocked) {
            self::$skipReason = 'Produção recusada. Para rodar os cenários seguros em produção: PARCELECART_E2E_ALLOW_PRODUCTION=1.';
            return;
        }

        if ($baseUrl !== '') {
            self::$target = ['baseUrl' => $baseUrl];
        } elseif ($environment === 'sandbox' || $environment === 'production') {
            self::$target = ['environment' => $environment];
        } else {
            self::$enabled = false;
            self::$skipReason = "PARCELECART_ENVIRONMENT inválido: use 'sandbox' ou 'production'.";
            return;
        }

        // Datas no fuso de São Paulo, no formato AAAA-MM-DD.
        $now = new \DateTimeImmutable('now', new \DateTimeZone('America/Sao_Paulo'));
        self::$today = $now->format('Y-m-d');
        self::$tomorrow = $now->modify('+1 day')->format('Y-m-d');
        self::$weekAgo = $now->modify('-7 days')->format('Y-m-d');
        self::$year = $now->format('Y');
        self::$month = $now->format('m');
        self::$day = $now->format('d');
        self::$runTag = 'SDK-E2E-PHP-' . $now->format('YmdHis');

        self::$parcelecart = self::newClient(self::$clientSecret);
    }

    public static function tearDownAfterClass(): void
    {
        if (self::$parcelecart === null) {
            return;
        }
        foreach (array_keys(self::$openLinks) as $id) {
            try {
                self::$parcelecart->paymentLinks()->cancel($id);
            } catch (\Throwable $error) {
                fwrite(STDERR, "[cenários] Não consegui cancelar o link {$id}: {$error->getMessage()}\n");
            }
        }
        self::$openLinks = [];
    }

    protected function setUp(): void
    {
        if (!self::$enabled) {
            self::markTestSkipped(self::$skipReason);
        }
    }

    /**
     * @testdox E01 login válido
     */
    public function testE01ValidLogin(): void
    {
        $response = self::client()->auth()->login(['clientId' => self::$clientId, 'clientSecret' => self::$clientSecret]);

        self::assertIsString($response->token);
        self::assertCount(3, explode('.', $response->token));
    }

    /**
     * @testdox E02 login inválido
     */
    public function testE02InvalidLogin(): void
    {
        $wrong = self::newClient('segredo-invalido-cenario-e02');
        try {
            $wrong->sales()->list([
                'startDate' => self::$today,
                'endDate' => self::$today,
                'startTime' => '00:00:00',
                'endTime' => '23:59:59',
            ]);
            self::fail('Era esperado AuthenticationException.');
        } catch (AuthenticationException $error) {
            self::assertSame(401, $error->getStatus());
        }
    }

    /**
     * @testdox E03 simulador de taxas
     */
    public function testE03FeeSimulator(): void
    {
        $fees = self::client()->simulator()->consultPaymentFees(['value' => 10000, 'typeOut' => 'CENTS']);

        self::assertGreaterThanOrEqual(1, count($fees->CREDIT_CARD ?? []));
        self::assertNotNull($fees->DEBIT);
        self::assertNotNull($fees->PIX);
    }

    /**
     * @testdox E04 criar link
     */
    public function testE04CreateLink(): void
    {
        $link = self::client()->paymentLinks()->create([
            'valueLiquid' => 100,
            'expirationDate' => self::$tomorrow,
            'orders' => [['orderIds' => [self::$runTag . '-E04'], 'description' => 'Cenário E04 do SDK']],
            'availableLinkMethods' => [LinkMethod::PIX_QR_CODE, LinkMethod::CARD],
        ]);
        // Registrado antes das conferências: se uma falhar, o link é cancelado no fim mesmo assim.
        if ($link->id !== null && $link->id !== '') {
            self::$openLinks[$link->id] = true;
        }

        self::assertNotEmpty($link->id);
        self::assertMatchesRegularExpression('#^https?://#', (string) $link->paymentUrl);
        self::assertSame(PaymentLinkStatus::PENDENTE, $link->status);
        self::$linkId = $link->id;
    }

    /**
     * @testdox E05 consultar link
     */
    public function testE05GetLink(): void
    {
        $id = self::requireLink();
        $detail = self::client()->paymentLinks()->get($id);

        self::assertSame($id, $detail->id);
        self::assertSame(PaymentLinkStatus::PENDENTE, $detail->status);
        self::assertContains(self::$runTag . '-E04', self::orderIds($detail->orders));
    }

    /**
     * @testdox E06 listar links
     */
    public function testE06ListLinks(): void
    {
        $id = self::requireLink();
        $page = self::client()->paymentLinks()->list([
            'dateType' => DateType::CREATION,
            'startDate' => self::$today,
            'endDate' => self::$today,
            'startTime' => '00:00:00',
            'endTime' => '23:59:59',
            'orderField' => 'createdAt',
            'orderOrientation' => 'DESC',
            'limit' => 50,
        ]);

        self::assertNotNull($page->pageInfo);
        $ids = [];
        foreach ($page->edges ?? [] as $edge) {
            $ids[] = $edge->node !== null ? $edge->node->id : null;
        }
        self::assertContains($id, $ids);
    }

    /**
     * @testdox E07 associar pedido
     */
    public function testE07UpsertOrder(): void
    {
        $id = self::requireLink();
        self::client()->orders()->upsert([
            'idTypeAllocated' => $id,
            'typeAllocated' => TypeAllocated::PAYMENTS,
            'orders' => [['orderIds' => [self::$runTag . '-E07'], 'description' => 'Cenário E07 do SDK']],
        ]);
        $detail = self::client()->paymentLinks()->get($id);

        self::assertContains(self::$runTag . '-E07', self::orderIds($detail->orders));
    }

    /**
     * @testdox E08 cancelar link
     */
    public function testE08CancelLink(): void
    {
        $id = self::requireLink();
        $result = self::client()->paymentLinks()->cancel($id);

        self::assertNotEmpty($result->message);
        unset(self::$openLinks[$id]);
        $detail = self::client()->paymentLinks()->get($id);
        self::assertSame(PaymentLinkStatus::CANCELADO, $detail->status);
    }

    /**
     * @testdox E09 link inexistente
     */
    public function testE09UnknownLink(): void
    {
        try {
            self::client()->paymentLinks()->get('00000000-0000-4000-8000-000000000000');
            self::fail('Era esperado NotFoundException.');
        } catch (NotFoundException $error) {
            self::assertSame(404, $error->getStatus());
        }
    }

    /**
     * @testdox E10 dados inválidos
     */
    public function testE10InvalidData(): void
    {
        /** @var array{valueLiquid: int, expirationDate: string, orders: list<OrderInput>} $invalid sem orders e com data inválida, de propósito */
        $invalid = ['valueLiquid' => 100, 'expirationDate' => 'data-invalida'];
        try {
            self::client()->paymentLinks()->create($invalid);
            self::fail('Era esperado BadRequestException.');
        } catch (BadRequestException $error) {
            self::assertGreaterThanOrEqual(1, count($error->getMessages()));
        }
    }

    /**
     * @testdox E11 Pix QR Code (não roda em produção)
     */
    public function testE11PixQrCode(): void
    {
        if (!self::$outsideProduction) {
            self::markTestSkipped('E11 não roda em produção.');
        }
        $pix = self::client()->charges()->generatePixQrCode([
            'paymentLink' => [
                'expirationDate' => self::$tomorrow,
                'valueLiquid' => 100,
                'orders' => [['orderIds' => [self::$runTag . '-E11']]],
            ],
        ]);
        if ($pix->idPaymentLink !== null && $pix->idPaymentLink !== '') {
            self::$openLinks[$pix->idPaymentLink] = true;
        }

        self::assertNotEmpty($pix->idPaymentLink);
        self::assertNotNull($pix->pixQrCode);
        self::assertNotEmpty($pix->pixQrCode->emv);
    }

    /**
     * @testdox E12 listar vendas
     */
    public function testE12ListSales(): void
    {
        $page = self::client()->sales()->list([
            'startDate' => self::$weekAgo,
            'endDate' => self::$today,
            'startTime' => '00:00:00',
            'endTime' => '23:59:59',
            'limit' => 5,
        ]);

        self::assertNotNull($page->pageInfo);
        $first = ($page->edges ?? [])[0] ?? null;
        self::$saleId = $first !== null && $first->node !== null ? $first->node->id : null;
    }

    /**
     * @testdox E13 consultar venda
     */
    public function testE13GetSale(): void
    {
        if (self::$saleId === null || self::$saleId === '') {
            self::markTestSkipped('E12 não trouxe vendas no período.');
        }
        $sale = self::client()->sales()->get(self::$saleId);

        self::assertSame(self::$saleId, $sale->id);
    }

    /**
     * @testdox E14 recebíveis do mês
     */
    public function testE14MonthlyReceivables(): void
    {
        $days = self::client()->receivables()->getMonthly(self::$year, self::$month);

        self::assertIsArray($days);
    }

    /**
     * @testdox E15 recebíveis do dia
     */
    public function testE15DailyReceivables(): void
    {
        $receivables = self::client()->receivables()->getDaily(self::$year, self::$month, self::$day);

        self::assertInstanceOf(ReceivableDaily::class, $receivables);
    }

    /**
     * @testdox E16 cobrança no cartão (só com PARCELECART_E2E_CARD=1, nunca em produção)
     */
    public function testE16CreditCardCharge(): void
    {
        if (!self::$cardEnabled) {
            self::markTestSkipped('E16 desligado: PARCELECART_E2E_CARD=1 (nunca em produção).');
        }
        $result = self::client()->charges()->payWithCreditCard([
            'customer' => ['name' => 'Cliente Teste SDK', 'email' => 'sdk-e2e@example.com', 'document' => self::env('PARCELECART_E2E_DOCUMENT')],
            'payment' => ['paymentMethod' => 'CREDIT_CARD', 'installment' => 1],
            'cardInfo' => [
                'number' => self::env('PARCELECART_E2E_CARD_NUMBER'),
                'holderName' => self::env('PARCELECART_E2E_CARD_HOLDER') !== '' ? self::env('PARCELECART_E2E_CARD_HOLDER') : 'CLIENTE TESTE',
                'month' => (int) (self::env('PARCELECART_E2E_CARD_MONTH') !== '' ? self::env('PARCELECART_E2E_CARD_MONTH') : '12'),
                'year' => (int) (self::env('PARCELECART_E2E_CARD_YEAR') !== '' ? self::env('PARCELECART_E2E_CARD_YEAR') : (string) ((int) date('Y') + 2)),
                'cvv' => self::env('PARCELECART_E2E_CARD_CVV'),
            ],
            'paymentLink' => ['valueBrute' => 100, 'orders' => [['orderIds' => [self::$runTag . '-E16']]], 'expirationDate' => self::$tomorrow],
        ]);
        // Registrado logo depois da chamada; sai da lista só se foi pago (link pago não se cancela).
        $id = $result->idPaymentLink;
        if ($id !== null && $id !== '') {
            self::$openLinks[$id] = true;
            if ($result->status === CreditCardChargeResultStatus::PAGO) {
                unset(self::$openLinks[$id]);
                self::$paidCardLinkId = $id;
            }
        }

        self::assertNotEmpty($id);
        self::assertContains($result->status, CreditCardChargeResultStatus::values());
    }

    /**
     * @testdox E17 comprovante (só com PARCELECART_E2E_CARD=1, nunca em produção)
     */
    public function testE17Receipt(): void
    {
        if (!self::$cardEnabled) {
            self::markTestSkipped('E17 desligado: PARCELECART_E2E_CARD=1 (nunca em produção).');
        }
        if (self::$paidCardLinkId === null) {
            self::markTestSkipped('E16 não terminou como PAGO.');
        }
        $receipt = self::client()->paymentLinks()->getReceiptPdf(self::$paidCardLinkId);

        self::assertMatchesRegularExpression('#^https?://#', (string) $receipt->urlPdf);
    }

    /**
     * @testdox E18 Bolepix (só com PARCELECART_E2E_BOLEPIX=1, nunca em produção)
     */
    public function testE18Bolepix(): void
    {
        if (!self::$bolepixEnabled) {
            self::markTestSkipped('E18 desligado: PARCELECART_E2E_BOLEPIX=1 (nunca em produção).');
        }
        $result = self::client()->charges()->createBoletoPix([
            'customer' => ['name' => 'Cliente Teste SDK', 'email' => 'sdk-e2e@example.com', 'document' => self::env('PARCELECART_E2E_DOCUMENT')],
            'payment' => [
                'dueDate' => self::$tomorrow,
                'valueLiquid' => 500,
                'orders' => [['orderIds' => [self::$runTag . '-E18']]],
                'showPixOnPDF' => true,
                'showDocument' => true,
                'showImagesBase64' => false,
            ],
        ]);
        $id = $result->paymentLink !== null ? $result->paymentLink->paymentLinkId : null;
        if ($id !== null && $id !== '') {
            self::$openLinks[$id] = true;
        }

        self::assertNotEmpty($id);
    }

    private static function client(): ParceleCart
    {
        if (self::$parcelecart === null) {
            self::fail('Cliente não configurado.');
        }
        return self::$parcelecart;
    }

    private static function newClient(string $secret): ParceleCart
    {
        return new ParceleCart(['clientId' => self::$clientId, 'clientSecret' => $secret] + self::$target);
    }

    private static function requireLink(): string
    {
        if (self::$linkId === null || self::$linkId === '') {
            self::markTestSkipped('E04 não criou o link.');
        }
        return self::$linkId;
    }

    /**
     * @param list<OrderInput>|null $orders
     * @return list<string>
     */
    private static function orderIds(?array $orders): array
    {
        $ids = [];
        foreach ($orders ?? [] as $order) {
            foreach ($order->orderIds ?? [] as $id) {
                $ids[] = $id;
            }
        }
        return $ids;
    }

    private static function env(string $name): string
    {
        $value = getenv($name);
        return is_string($value) ? trim($value) : '';
    }
}

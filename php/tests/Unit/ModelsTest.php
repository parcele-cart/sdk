<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\Unit;

use ParceleCart\Sdk\Model\AuthLoginRequest;
use ParceleCart\Sdk\Model\BolepixResult;
use ParceleCart\Sdk\Model\Brand;
use ParceleCart\Sdk\Model\CardInfo;
use ParceleCart\Sdk\Model\FeeSimulationResult;
use ParceleCart\Sdk\Model\Order;
use ParceleCart\Sdk\Model\PaymentLink;
use ParceleCart\Sdk\Model\PaymentLinkListResponse;
use ParceleCart\Sdk\Model\PaymentLinkStatus;
use ParceleCart\Sdk\Model\QrCode;
use ParceleCart\Sdk\Model\ReceivableMonthly;
use ParceleCart\Sdk\Model\ReceivableMonthlyItem;
use ParceleCart\Sdk\Model\SaleDetail;
use ParceleCart\Sdk\Tests\Support\Fixtures;
use PHPUnit\Framework\TestCase;

/**
 * Tipagem em tempo de execução (a parte estática do U18 é o PHPStan sobre tests/types-check.php).
 */
final class ModelsTest extends TestCase
{
    /**
     * @testdox U18 resposta vira objeto tipado, com objetos aninhados e null onde a API manda null
     */
    public function testU18ResponseIsHydrated(): void
    {
        $link = PaymentLink::fromArray(Fixtures::object('payment-link-create'));

        self::assertSame('8f1c2a4e-0000-4000-8000-000000000001', $link->id);
        self::assertSame(150.75, $link->valueLiquid);
        self::assertSame(PaymentLinkStatus::PENDENTE, $link->status);
        self::assertNull($link->urlRedirect);
        self::assertInstanceOf(QrCode::class, $link->qrCode);
        self::assertSame($link->paymentUrl, $link->qrCode->paymentUrl);

        $page = PaymentLinkListResponse::fromArray(Fixtures::object('payment-link-list'));
        self::assertNotNull($page->pageInfo);
        self::assertFalse($page->pageInfo->hasNextPage);
        self::assertSame('MQ==', ($page->edges ?? [])[0]->cursor ?? null);
    }

    /**
     * @testdox U18 campo desconhecido é ignorado e toArray() omite os nulos
     */
    public function testU18UnknownFieldsIgnoredAndNullsOmitted(): void
    {
        $data = Fixtures::object('payment-link-create');
        $data['campoNovoDaApi'] = 'qualquer coisa';
        $link = PaymentLink::fromArray($data);

        $expected = Fixtures::object('payment-link-create');
        unset($expected['urlRedirect']);
        self::assertSame($expected, $link->toArray());
        self::assertSame(json_encode($expected), json_encode($link));
    }

    /**
     * @testdox U18 enum aceita valor novo da API sem erro e expõe os conhecidos
     */
    public function testU18EnumsAreTolerant(): void
    {
        $link = PaymentLink::fromArray(['status' => 'STATUS_NOVO']);

        self::assertSame('STATUS_NOVO', $link->status);
        self::assertFalse(PaymentLinkStatus::isKnown($link->status));
        self::assertTrue(PaymentLinkStatus::isKnown('PAGO'));
        self::assertContains('ELO DÉBITO', Brand::values());
        self::assertSame('ELO DÉBITO', Brand::ELO_DEBITO);
    }

    /**
     * @testdox U18 número em texto é aceito onde a API documenta número; tipo inesperado vira null
     */
    public function testU18LenientScalars(): void
    {
        $sale = SaleDetail::fromArray(['installment' => '3', 'valueLiquid' => '10.5', 'valueBrute' => 12, 'id' => ['x']]);

        self::assertSame(3, $sale->installment);
        self::assertSame(10.5, $sale->valueLiquid);
        self::assertSame(12, $sale->valueBrute);
        self::assertNull($sale->id);
    }

    /**
     * @testdox U18 allOf é mesclado (Order = OrderInput + id)
     */
    public function testU18AllOfIsMerged(): void
    {
        $order = Order::fromArray(['id' => 'o-1', 'orderIds' => ['P-1'], 'type' => 'loja']);

        self::assertSame(['id' => null, 'orderIds' => ['P-1'], 'type' => 'loja'], ['id' => null] + $order->toArray());
        self::assertSame('o-1', $order->id);
        $result = BolepixResult::fromArray(['paymentLink' => ['orders' => [['id' => 'o-1', 'orderIds' => ['P-1']]]]]);
        self::assertNotNull($result->paymentLink);
        self::assertSame('o-1', ($result->paymentLink->orders ?? [])[0]->id ?? null);
    }

    /**
     * @testdox U18 lista no topo (ReceivableMonthly) vira list<ReceivableMonthlyItem>
     */
    public function testU18TopLevelList(): void
    {
        $items = ReceivableMonthly::fromArray(Fixtures::object('receivable-monthly'));

        self::assertCount(2, $items);
        self::assertContainsOnlyInstancesOf(ReceivableMonthlyItem::class, $items);
        self::assertSame('R$ 1.250,00', $items[0]->value);
        self::assertSame(Fixtures::load('receivable-monthly'), ReceivableMonthly::toArray($items));
    }

    /**
     * @testdox U18 campos com nome igual ao da API (CREDIT_CARD, installment_amount)
     */
    public function testU18FieldNamesAsInApi(): void
    {
        $fees = FeeSimulationResult::fromArray([
            'CREDIT_CARD' => [['installment' => 1, 'installment_amount' => 101.5]],
            'PIX' => ['installment' => 1, 'total_amount' => 100],
        ]);

        self::assertSame(101.5, ($fees->CREDIT_CARD ?? [])[0]->installment_amount ?? null);
        self::assertNotNull($fees->PIX);
        self::assertSame(100, $fees->PIX->total_amount);
        self::assertNull($fees->DEBIT);
    }

    /**
     * @testdox U16 modelos com cartão e segredo escondem os campos em var_dump() e print_r()
     */
    public function testU16SensitiveModelsAreRedacted(): void
    {
        $card = CardInfo::fromArray(['number' => '4111111111111111', 'holderName' => 'FULANO', 'month' => 12, 'year' => 2030, 'cvv' => '9173']);
        $login = AuthLoginRequest::fromArray(['clientId' => 'id-publico', 'clientSecret' => 'segredo-xyz']);

        ob_start();
        var_dump($card, $login);
        $dump = (string) ob_get_clean() . print_r($card, true) . print_r($login, true);

        self::assertStringNotContainsString('4111111111111111', $dump);
        self::assertStringNotContainsString('9173', $dump);
        self::assertStringNotContainsString('FULANO', $dump);
        self::assertStringNotContainsString('segredo-xyz', $dump);
        self::assertStringContainsString('id-publico', $dump);
        self::assertSame('4111111111111111', $card->toArray()['number']);
    }
}

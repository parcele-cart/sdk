<?php

// Teste de tipos (U18): este arquivo não roda, só é analisado pelo PHPStan
// (`vendor/bin/phpstan analyse`, nível máximo). Cada linha precedida do
// comentário phpstan-ignore-next-line é um uso errado que o PHPStan precisa recusar;
// se a tipagem ficar frouxa, a linha deixa de dar erro, o ignore fica sem uso
// e a análise quebra (reportUnmatchedIgnoredErrors). É o equivalente ao
// `@ts-expect-error` do SDK Node.

declare(strict_types=1);

namespace ParceleCart\Sdk\Tests\TypesCheck;

use ParceleCart\Sdk\Model\CreditCardChargeRequest;
use ParceleCart\Sdk\Model\CreditCardChargeResultStatus;
use ParceleCart\Sdk\Model\LinkMethod;
use ParceleCart\Sdk\Model\OrderInput;
use ParceleCart\Sdk\Model\PaymentLink;
use ParceleCart\Sdk\Model\PaymentLinkRequest;
use ParceleCart\Sdk\Model\PaymentLinkStatus;
use ParceleCart\Sdk\Model\ReceivableMonthlyItem;
use ParceleCart\Sdk\Model\TypeAllocated;
use ParceleCart\Sdk\ParceleCart;

/** Usa o valor, para o PHPStan conferir o tipo. */
function takesInt(int $value): void
{
    echo $value;
}

/** Usa o valor, para o PHPStan conferir o tipo. */
function takesString(string $value): void
{
    echo $value;
}

function envio(ParceleCart $parcelecart): void
{
    // Envio certo, em array, passa.
    $parcelecart->paymentLinks()->create([
        'valueLiquid' => 15075,
        'expirationDate' => '2026-12-31',
        'orders' => [['orderIds' => ['PEDIDO-1']]],
        'availableLinkMethods' => [LinkMethod::CARD, 'PIX_QR_CODE'],
    ]);

    // Envio certo, em objeto, passa (e pode misturar: objeto dentro de array).
    $order = new OrderInput();
    $order->orderIds = ['PEDIDO-1'];
    $request = new PaymentLinkRequest();
    $request->valueLiquid = 15075;
    $request->expirationDate = '2026-12-31';
    $request->orders = [$order];
    $request->availableLinkMethods = [LinkMethod::PIX_QR_CODE];
    $parcelecart->paymentLinks()->create($request);
    $parcelecart->paymentLinks()->create(['valueLiquid' => 100, 'expirationDate' => '2026-12-31', 'orders' => [$order]]);

    // Falta `orders`, que é obrigatório.
    // @phpstan-ignore-next-line
    $parcelecart->paymentLinks()->create(['valueLiquid' => 100, 'expirationDate' => '2026-12-31']);

    // Valor em texto: a API espera número (centavos).
    // @phpstan-ignore-next-line
    $parcelecart->paymentLinks()->create(['valueLiquid' => '100', 'expirationDate' => '2026-12-31', 'orders' => []]);

    // Método de pagamento que não existe.
    // @phpstan-ignore-next-line
    $parcelecart->paymentLinks()->create(['valueLiquid' => 100, 'expirationDate' => '2026-12-31', 'orders' => [], 'availableLinkMethods' => ['DINHEIRO']]);

    // No objeto: campo que não existe no contrato.
    // @phpstan-ignore-next-line
    $request->desconto = 10;

    // No objeto: valor em texto.
    // @phpstan-ignore-next-line
    $request->valueLiquid = '100';

    // No objeto: método de pagamento que não existe.
    // @phpstan-ignore-next-line
    $request->availableLinkMethods = ['DINHEIRO'];

    // No objeto: pedidos têm de ser OrderInput (a forma em array é a do parâmetro do método).
    // @phpstan-ignore-next-line
    $request->orders = [['orderIds' => ['PEDIDO-1']]];

    // Modelo errado: PaymentLink é a resposta, não o pedido.
    // @phpstan-ignore-next-line
    $parcelecart->paymentLinks()->create(new PaymentLink());

    // Esta rota só aceita CREDIT_CARD.
    // @phpstan-ignore-next-line
    $parcelecart->charges()->payWithCreditCard([
        'customer' => ['name' => 'Cliente', 'email' => 'cliente@exemplo.com', 'document' => '00000000000'],
        'payment' => ['paymentMethod' => 'PIX', 'installment' => 1],
        'cardInfo' => ['number' => '4111111111111111', 'holderName' => 'CLIENTE', 'month' => 12, 'year' => 2030, 'cvv' => '123'],
        'paymentLink' => ['valueBrute' => 100, 'orders' => [], 'expirationDate' => '2026-12-31'],
    ]);

    // Mês do cartão em texto: a API espera número.
    // @phpstan-ignore-next-line
    $parcelecart->charges()->payWithCreditCard([
        'customer' => ['name' => 'Cliente', 'email' => 'cliente@exemplo.com', 'document' => '00000000000'],
        'payment' => ['paymentMethod' => 'CREDIT_CARD', 'installment' => 1],
        'cardInfo' => ['number' => '4111111111111111', 'holderName' => 'CLIENTE', 'month' => '12', 'year' => 2030, 'cvv' => '123'],
        'paymentLink' => ['valueBrute' => 100, 'orders' => [], 'expirationDate' => '2026-12-31'],
    ]);

    // A listagem exige o período e o tipo de data.
    // @phpstan-ignore-next-line
    $parcelecart->paymentLinks()->list(['startDate' => '2026-09-01']);

    // Status de venda que não existe no filtro.
    // @phpstan-ignore-next-line
    $parcelecart->sales()->list(['startDate' => '2026-09-01', 'endDate' => '2026-09-30', 'startTime' => '00:00:00', 'endTime' => '23:59:59', 'status' => 'APROVADA']);

    // Alvo inválido: só PAYMENTS ou SALES.
    // @phpstan-ignore-next-line
    $parcelecart->orders()->upsert(['idTypeAllocated' => 'link-1', 'typeAllocated' => 'LINK', 'orders' => []]);

    // typeOut é obrigatório.
    // @phpstan-ignore-next-line
    $parcelecart->simulator()->consultPaymentFees(['value' => 10000]);

    // Id é texto.
    // @phpstan-ignore-next-line
    $parcelecart->sales()->get(['id' => 'venda-1']);

    // Ano dos recebíveis: número ou texto, não data.
    // @phpstan-ignore-next-line
    $parcelecart->receivables()->getMonthly(new \DateTimeImmutable(), 9);
}

function resposta(ParceleCart $parcelecart): void
{
    $link = $parcelecart->paymentLinks()->create(['valueLiquid' => 100, 'expirationDate' => '2026-12-31', 'orders' => []]);

    // O status é uma lista fechada de valores.
    if ($link->status === PaymentLinkStatus::PAGO || $link->status === 'CANCELADO') {
        takesString($link->status);
    }

    // Status que não existe na API.
    // @phpstan-ignore-next-line
    if ($link->status === 'APROVADO') {
        return;
    }

    // O id é texto, não número.
    // @phpstan-ignore-next-line
    takesInt($link->id);

    // Campo que não existe na resposta.
    // @phpstan-ignore-next-line
    takesString($link->desconto);

    // Pedidos e tentativas vêm tipados.
    $detail = $parcelecart->paymentLinks()->get('link-1');
    foreach ($detail->orders ?? [] as $order) {
        foreach ($order->orderIds ?? [] as $code) {
            takesString(strtoupper($code));
        }
    }
    foreach ($detail->payments ?? [] as $attempt) {
        takesString((string) $attempt->type);
    }

    // Pedido é objeto, não array.
    // @phpstan-ignore-next-line
    takesString(($detail->orders ?? [])[0]['orderIds']);

    $charge = $parcelecart->charges()->payWithCreditCard(new CreditCardChargeRequest());
    if ($charge->status === CreditCardChargeResultStatus::PAGO) {
        takesString((string) $charge->idPaymentLink);
    }

    // Status de cobrança que não existe.
    // @phpstan-ignore-next-line
    if ($charge->status === 'RECUSADO') {
        return;
    }

    $pix = $parcelecart->charges()->generatePixQrCode(['paymentLink' => ['expirationDate' => '2026-12-31', 'valueLiquid' => 100]]);
    $copiaECola = $pix->pixQrCode !== null ? $pix->pixQrCode->emv : null;
    takesString((string) $copiaECola);

    // Pode vir null: precisa tratar antes de usar como texto.
    // @phpstan-ignore-next-line
    takesString($pix->idPaymentLink);

    $month = $parcelecart->receivables()->getMonthly(2026, 12);
    foreach ($month as $day) {
        takesString($day->day . ': ' . $day->value);
    }
    $first = $month[0] ?? null;
    if ($first instanceof ReceivableMonthlyItem) {
        takesString((string) $first->value);
    }

    // A lista do mês é um array de objetos, não um objeto.
    // @phpstan-ignore-next-line
    takesString($month->day);

    $fees = $parcelecart->simulator()->consultPaymentFees(['value' => 10000, 'typeOut' => 'CENTS']);
    foreach ($fees->CREDIT_CARD ?? [] as $condition) {
        takesInt((int) $condition->installment);
    }

    // upsert não devolve nada.
    // @phpstan-ignore-next-line
    $nothing = $parcelecart->orders()->upsert(['idTypeAllocated' => 'x', 'typeAllocated' => TypeAllocated::SALES]);
}

function opcoes(): void
{
    new ParceleCart(['clientId' => 'a', 'clientSecret' => 'b', 'environment' => 'sandbox']);

    // Ambiente que não existe.
    // @phpstan-ignore-next-line
    new ParceleCart(['clientId' => 'a', 'clientSecret' => 'b', 'environment' => 'prod']);

    // Falta o clientSecret.
    // @phpstan-ignore-next-line
    new ParceleCart(['clientId' => 'a', 'environment' => 'sandbox']);

    // timeout em segundos, como número.
    // @phpstan-ignore-next-line
    new ParceleCart(['clientId' => 'a', 'clientSecret' => 'b', 'environment' => 'sandbox', 'timeout' => '30']);
}

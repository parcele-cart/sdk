<?php

// Exemplo: login e criação de um link de pagamento.
//
// Rodar (a partir de sdk/php, depois de `composer install`):
//   PARCELECART_CLIENT_ID=... PARCELECART_CLIENT_SECRET=... php examples/criar-link.php
//
// Usa o sandbox; para outro endereço, defina PARCELECART_BASE_URL.

declare(strict_types=1);

use ParceleCart\Sdk\Exception\AuthenticationException;
use ParceleCart\Sdk\Exception\BadRequestException;
use ParceleCart\Sdk\Exception\ConnectionException;
use ParceleCart\Sdk\Model\LinkMethod;
use ParceleCart\Sdk\ParceleCart;

// Com Composer: vendor/autoload.php. Sem Composer: o autoload.php do SDK.
require is_file(__DIR__ . '/../vendor/autoload.php') ? __DIR__ . '/../vendor/autoload.php' : __DIR__ . '/../autoload.php';

$clientId = (string) getenv('PARCELECART_CLIENT_ID');
$clientSecret = (string) getenv('PARCELECART_CLIENT_SECRET');
$baseUrl = (string) getenv('PARCELECART_BASE_URL');

$parcelecart = new ParceleCart($baseUrl !== ''
    ? ['clientId' => $clientId, 'clientSecret' => $clientSecret, 'baseUrl' => $baseUrl]
    : ['clientId' => $clientId, 'clientSecret' => $clientSecret, 'environment' => 'sandbox']);

try {
    // 1. Login: opcional. O SDK já faz sozinho na primeira chamada; aqui só para mostrar.
    $login = $parcelecart->auth()->login(['clientId' => $clientId, 'clientSecret' => $clientSecret]);
    echo '1. Login ok. Token começa com: ', substr((string) $login->token, 0, 12), "…\n";

    // 2. Criar o link de pagamento (cobrança).
    $link = $parcelecart->paymentLinks()->create([
        'valueLiquid' => 15075, // R$ 150,75, em centavos
        'expirationDate' => '2026-12-31',
        'orders' => [['orderIds' => ['PEDIDO-123'], 'description' => 'Exemplo do SDK']],
        'availableLinkMethods' => [LinkMethod::PIX_QR_CODE, LinkMethod::CARD],
    ]);

    echo "2. Link criado:\n";
    echo '   id:         ', $link->id, "\n";
    echo '   status:     ', $link->status, "\n";
    echo '   valor (R$): ', $link->valueLiquid, "\n";
    echo '   vence em:   ', $link->expirationDate, "\n";
    echo '   pagar em:   ', $link->paymentUrl, "\n";
} catch (AuthenticationException $error) {
    fwrite(STDERR, 'Credenciais recusadas: ' . implode('; ', $error->getMessages()) . "\n");
    exit(1);
} catch (BadRequestException $error) {
    fwrite(STDERR, 'Dados recusados: ' . implode('; ', $error->getMessages()) . "\n");
    exit(1);
} catch (ConnectionException $error) {
    fwrite(STDERR, $error->getMessage() . "\n");
    exit(1);
}

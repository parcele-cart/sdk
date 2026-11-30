<?php

// "Outro worker do PHP-FPM" para o TokenStoreTest: um processo separado que
// usa o mesmo FileTokenStore. Uso: php token-worker.php <arquivo-do-token>
// Escreve "pronto" assim que vai chamar a API e, no fim, um JSON com o
// número de logins que fez e o erro que recebeu (se houve).

declare(strict_types=1);

require dirname(__DIR__, 2) . '/vendor/autoload.php';

use ParceleCart\Sdk\Exception\ParceleCartException;
use ParceleCart\Sdk\Http\Request;
use ParceleCart\Sdk\Http\Response;
use ParceleCart\Sdk\Http\TransportInterface;
use ParceleCart\Sdk\ParceleCart;
use ParceleCart\Sdk\Tests\Support\Fixtures;
use ParceleCart\Sdk\Token\FileTokenStore;

$path = isset($argv[1]) && is_string($argv[1]) ? $argv[1] : '';

$transport = new class () implements TransportInterface {
    public int $logins = 0;

    public function send(Request $request): Response
    {
        if (substr($request->getUrl(), -strlen('/v1/auth/login')) === '/v1/auth/login') {
            $this->logins++;
            return new Response(200, (string) json_encode(['token' => Fixtures::token('auth-login-renewed')]));
        }
        return new Response(200, (string) json_encode(Fixtures::load('payment-link-cancel')));
    }
};

$parcelecart = new ParceleCart([
    'clientId' => 'cliente-teste',
    'clientSecret' => 'segredo-de-teste-123',
    'baseUrl' => 'https://api.teste.local',
    'transport' => $transport,
    'tokenStore' => new FileTokenStore($path),
]);

fwrite(STDOUT, "pronto\n");
fflush(STDOUT);

$result = ['logins' => 0, 'class' => null, 'status' => null, 'message' => null];
try {
    $parcelecart->paymentLinks()->cancel('b');
} catch (ParceleCartException $error) {
    $result['class'] = get_class($error);
    $result['status'] = $error->getStatus();
    $result['message'] = $error->getMessage();
}
$result['logins'] = $transport->logins;
fwrite(STDOUT, json_encode($result) . "\n");

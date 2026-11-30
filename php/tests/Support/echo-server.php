<?php

// Servidor de eco para o CurlTransportTest: `php -S 127.0.0.1:PORTA echo-server.php`.
// Devolve o que recebeu. `?sleep=ms` atrasa a resposta; `?status=N` muda o status;
// `?redirect=1` responde 302 para /destino; `?slowbody=ms` manda os cabeçalhos e
// parte do corpo, espera e só depois manda o resto.

declare(strict_types=1);

$query = $_GET;
$number = static function (string $name) use ($query): int {
    return isset($query[$name]) && is_string($query[$name]) ? (int) $query[$name] : 0;
};

if ($number('sleep') > 0) {
    usleep($number('sleep') * 1000);
}

if ($number('redirect') === 1) {
    http_response_code(302);
    header('Location: /destino?redirecionado=1');
    header('Content-Type: application/json');
    echo '{"redirect":true}';
    return;
}

if ($number('slowbody') > 0) {
    http_response_code(200);
    header('Content-Type: application/json');
    while (ob_get_level() > 0) {
        ob_end_flush();
    }
    echo '{"parte":';
    flush();
    usleep($number('slowbody') * 1000);
    echo '1}';
    return;
}

http_response_code($number('status') > 0 ? $number('status') : 200);
header('Content-Type: application/json');
echo json_encode([
    'method' => $_SERVER['REQUEST_METHOD'] ?? '',
    'uri' => $_SERVER['REQUEST_URI'] ?? '',
    'headers' => function_exists('getallheaders') ? getallheaders() : [],
    'body' => file_get_contents('php://input'),
]);

<?php

/*
 * Autoload para quem não usa Composer (hospedagem sem acesso ao terminal):
 *
 *     require __DIR__ . '/parcelecart-sdk/autoload.php';
 *
 * Com Composer, use o `vendor/autoload.php` de sempre.
 */

declare(strict_types=1);

spl_autoload_register(static function (string $class): void {
    $prefix = 'ParceleCart\\Sdk\\';
    if (strncmp($class, $prefix, strlen($prefix)) !== 0) {
        return;
    }
    $file = __DIR__ . '/src/' . str_replace('\\', '/', substr($class, strlen($prefix))) . '.php';
    if (is_file($file)) {
        require $file;
    }
});

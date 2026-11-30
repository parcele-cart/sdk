<?php

/*
 * Confere a sintaxe de todos os arquivos PHP do SDK com `php -l` e, quando roda
 * no PHP 8, recusa recursos que não existem no PHP 7.4 (versão mínima do SDK):
 * match, operador ?->, atributos #[...], readonly, enum e retorno `: static`.
 *
 * Uso (a partir de sdk/php): php scripts/lint.php
 *
 * O resto da compatibilidade com o 7.4 (tipos união, mixed, argumentos
 * nomeados, promoção no construtor) é conferido pelo PHPStan com
 * phpVersion: 70400, e a CI roda tudo de verdade no PHP 7.4.
 */

declare(strict_types=1);

namespace ParceleCart\Sdk\Scripts;

/**
 * @return list<string>
 */
function phpFiles(string $root): array
{
    $files = [$root . '/autoload.php'];
    foreach (['src', 'tests', 'scripts', 'examples'] as $directory) {
        $iterator = new \RecursiveIteratorIterator(new \RecursiveDirectoryIterator($root . '/' . $directory, \FilesystemIterator::SKIP_DOTS));
        foreach ($iterator as $file) {
            if ($file instanceof \SplFileInfo && $file->isFile() && $file->getExtension() === 'php') {
                $files[] = $file->getPathname();
            }
        }
    }
    sort($files);
    return $files;
}

/**
 * Recursos do PHP 8 que o tokenizador do PHP 8 reconhece.
 *
 * @return array<int, string>
 */
function php8Tokens(): array
{
    $tokens = [];
    foreach (['T_MATCH' => 'match', 'T_NULLSAFE_OBJECT_OPERATOR' => '?->', 'T_ATTRIBUTE' => '#[...]', 'T_READONLY' => 'readonly', 'T_ENUM' => 'enum'] as $name => $label) {
        if (defined($name)) {
            $tokens[(int) constant($name)] = $label;
        }
    }
    return $tokens;
}

/**
 * @param list<string> $previous Os últimos tokens significativos antes de `static`.
 */
function staticReturnType(array $previous): bool
{
    $last = array_slice($previous, -3);
    return array_slice($last, -2) === [')', ':'] || $last === [')', ':', '?'];
}

function main(): int
{
    $root = dirname(__DIR__);
    $forbidden = php8Tokens();
    $problems = [];
    $files = phpFiles($root);

    foreach ($files as $file) {
        $relative = substr($file, strlen($root) + 1);
        $output = [];
        $code = 0;
        exec(escapeshellarg(PHP_BINARY) . ' -l ' . escapeshellarg($file) . ' 2>&1', $output, $code);
        if ($code !== 0) {
            $problems[] = "{$relative}: " . implode(' ', $output);
            continue;
        }
        $source = (string) file_get_contents($file);
        $previous = [];
        foreach (token_get_all($source) as $token) {
            if (is_array($token) && in_array($token[0], [T_WHITESPACE, T_COMMENT, T_DOC_COMMENT], true)) {
                continue;
            }
            if (is_array($token) && isset($forbidden[$token[0]])) {
                $problems[] = "{$relative}:{$token[2]}: {$forbidden[$token[0]]} não existe no PHP 7.4";
            }
            // Retorno `): static` ou `): ?static` (PHP 8.0).
            if (is_array($token) && $token[0] === T_STATIC && staticReturnType($previous)) {
                $problems[] = "{$relative}:{$token[2]}: tipo de retorno static não existe no PHP 7.4";
            }
            $previous[] = is_array($token) ? $token[1] : $token;
            if (count($previous) > 3) {
                array_shift($previous);
            }
        }
    }

    if ($problems !== []) {
        fwrite(STDERR, "Problemas de sintaxe:\n");
        foreach ($problems as $problem) {
            fwrite(STDERR, "  - {$problem}\n");
        }
        return 1;
    }
    echo 'Sintaxe ok em ' . count($files) . ' arquivos (PHP ' . PHP_VERSION . ").\n";
    return 0;
}

exit(main());

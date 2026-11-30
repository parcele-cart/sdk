<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

/**
 * Arquivos que só o usuário do PHP pode ler. Uso interno do SDK.
 *
 * @internal
 */
final class PrivateFile
{
    private function __construct()
    {
    }

    /**
     * Abre para leitura e escrita, criando se não existir, com permissão 0600
     * **desde a criação**: o arquivo nunca existe, nem por um instante, com a
     * permissão padrão do processo (0644). Um handle aberto por outro usuário
     * nesse instante continuaria lendo tudo o que fosse gravado depois.
     *
     * O umask vale para o processo inteiro; o PHP-FPM e o CLI rodam uma
     * requisição por processo (NTS), então a troca é segura.
     *
     * @return resource
     */
    public static function open(string $path)
    {
        $previous = umask(0077);
        try {
            $handle = @fopen($path, 'c+');
        } finally {
            umask($previous);
        }
        if ($handle === false) {
            throw new \RuntimeException("Não foi possível abrir o arquivo para gravar: {$path}.");
        }
        return $handle;
    }
}

<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Internal;

use ParceleCart\Sdk\ModelInterface;

/**
 * Corpo JSON de uma requisição. Uso interno do SDK.
 *
 * O JSON (que pode ter dados de cartão ou o `clientSecret`) fica fora das
 * propriedades: não aparece em var_dump(), print_r() nem var_export().
 *
 * @internal
 */
final class JsonBody
{
    /** @var \Closure(): string */
    private \Closure $json;

    private function __construct(string $json)
    {
        $this->json = static function () use ($json): string {
            return $json;
        };
    }

    /**
     * Converte o corpo em JSON e **apaga a variável de quem chamou**.
     *
     * Por que apagar: no PHP, a pilha de chamadas de uma exceção guarda os
     * argumentos das funções. Com o parâmetro do método público zerado aqui,
     * um erro lançado depois (400, rede, etc.) não carrega o corpo da
     * requisição, que pode ter o número do cartão ou o segredo.
     *
     * @param mixed $value Modelo, array (pode ter modelos dentro) ou objeto JsonSerializable.
     * @param-out null $value
     * @param class-string<ModelInterface>|null $expected Modelo esperado, para validar o tipo.
     * @param string $method Nome do método público, para a mensagem de erro.
     */
    public static function take(&$value, ?string $expected = null, string $method = ''): self
    {
        $data = $value;
        $value = null;

        if ($expected !== null && !$data instanceof $expected && !is_array($data)) {
            $received = is_object($data) ? get_class($data) : gettype($data);
            $data = null;
            throw new \InvalidArgumentException(sprintf(
                '%s espera %s ou array; recebeu %s.',
                $method !== '' ? $method : 'O método',
                self::shortName($expected),
                $received
            ));
        }

        $error = null;
        $normalized = self::normalize($data, $error);
        $data = null;
        if ($error !== null) {
            $normalized = null;
            throw new \InvalidArgumentException("Valor não suportado no corpo da requisição: {$error}.");
        }

        try {
            $json = json_encode($normalized, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR);
        } catch (\JsonException $exception) {
            $normalized = null;
            // Sem encadear a exceção original: ela guardaria o corpo na pilha.
            throw new \InvalidArgumentException('Não foi possível converter o corpo da requisição para JSON: ' . $exception->getMessage() . '.');
        }
        return new self($json);
    }

    public function getJson(): string
    {
        return ($this->json)();
    }

    /**
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return ['json' => '*** (' . strlen($this->getJson()) . ' bytes)'];
    }

    /**
     * Serializa sem o conteúdo (uma exceção serializada leva os argumentos da pilha).
     *
     * @return array<string, mixed>
     */
    public function __serialize(): array
    {
        return ['json' => '***'];
    }

    /**
     * @param array<mixed> $data
     */
    public function __unserialize(array $data): void
    {
        $this->json = static function (): string {
            return '';
        };
    }

    /**
     * Modelos viram array, nulos em campos nomeados saem. Não lança exceção
     * (a pilha guardaria o corpo): devolve o problema em `$error`.
     *
     * @param mixed $value
     * @return mixed
     */
    private static function normalize($value, ?string &$error)
    {
        if ($value instanceof ModelInterface) {
            return $value->toArray();
        }
        if ($value instanceof \JsonSerializable) {
            return self::normalize($value->jsonSerialize(), $error);
        }
        if ($value instanceof \stdClass) {
            return self::normalize(get_object_vars($value), $error);
        }
        if (is_array($value)) {
            $result = [];
            foreach ($value as $key => $item) {
                if ($item === null && is_string($key)) {
                    continue;
                }
                $result[$key] = self::normalize($item, $error);
            }
            return $result;
        }
        if (is_object($value) || is_resource($value)) {
            $error = is_object($value) ? 'objeto ' . get_class($value) : 'resource';
            return null;
        }
        return $value;
    }

    private static function shortName(string $class): string
    {
        $position = strrpos($class, '\\');
        return $position === false ? $class : substr($class, $position + 1);
    }
}

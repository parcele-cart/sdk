<?php

declare(strict_types=1);

namespace ParceleCart\Sdk\Exception;

/**
 * Base de todos os erros lançados pelo SDK.
 *
 * Nunca carrega o corpo da requisição (que pode ter dados de cartão), o token
 * nem o `clientSecret`: só o que a API devolveu.
 */
class ParceleCartException extends \RuntimeException
{
    private int $status;
    /** @var list<string> */
    private array $messages;
    private ?string $path;
    /** @var mixed */
    private $body;

    /**
     * @param int $status Status HTTP da resposta; 0 quando não houve resposta.
     * @param list<string> $messages Mensagens devolvidas pela API.
     * @param string|null $path Rota informada pela API no envelope de erro.
     * @param mixed $body Corpo da resposta de erro (JSON decodificado, ou o texto cru).
     */
    public function __construct(
        string $message,
        int $status = 0,
        array $messages = [],
        ?string $path = null,
        $body = null,
        ?\Throwable $previous = null
    ) {
        parent::__construct($message, $status, $previous);
        $this->status = $status;
        $this->messages = $messages;
        $this->path = $path;
        $this->body = $body;
    }

    /**
     * Status HTTP da resposta; 0 quando não houve resposta (rede ou tempo esgotado).
     */
    public function getStatus(): int
    {
        return $this->status;
    }

    /**
     * Mensagens devolvidas pela API (campo `message` do envelope de erro).
     *
     * @return list<string>
     */
    public function getMessages(): array
    {
        return $this->messages;
    }

    /**
     * Rota informada pela API no envelope de erro, quando houver.
     */
    public function getPath(): ?string
    {
        return $this->path;
    }

    /**
     * Corpo da resposta de erro: o JSON decodificado (array) ou o texto cru.
     *
     * @return mixed
     */
    public function getBody()
    {
        return $this->body;
    }

    /**
     * O que aparece em var_dump() e print_r(): só os dados da resposta, sem a
     * pilha de chamadas (que poderia trazer os argumentos das funções).
     *
     * @return array<string, mixed>
     */
    public function __debugInfo(): array
    {
        return [
            'message' => $this->getMessage(),
            'status' => $this->status,
            'messages' => $this->messages,
            'path' => $this->path,
            'body' => $this->body,
            'file' => $this->getFile(),
            'line' => $this->getLine(),
        ];
    }
}

package br.com.parcelecart.sdk.exception;

import java.util.List;

/**
 * Requisição inválida (HTTP 400). As mensagens da API explicam o que corrigir.
 */
public class BadRequestException extends ParceleCartException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro a partir da resposta da API.
     *
     * @param messages mensagens da API (pode ser vazia)
     * @param path rota informada pela API no envelope de erro, ou {@code null}
     * @param body corpo da resposta, ou {@code null} se veio vazio
     */
    public BadRequestException(List<String> messages, String path, String body) {
        super(400, messages, path, body);
    }
}

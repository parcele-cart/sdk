package br.com.parcelecart.sdk.exception;

import java.util.List;

/**
 * Recurso não encontrado (HTTP 404).
 */
public class NotFoundException extends ParceleCartException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro a partir da resposta da API.
     *
     * @param messages mensagens da API (pode ser vazia)
     * @param path rota informada pela API no envelope de erro, ou {@code null}
     * @param body corpo da resposta, ou {@code null} se veio vazio
     */
    public NotFoundException(List<String> messages, String path, String body) {
        super(404, messages, path, body);
    }
}

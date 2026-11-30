package br.com.parcelecart.sdk.exception;

import java.util.Collections;
import java.util.List;

/**
 * Falha de autenticação (HTTP 401): credenciais inválidas, ou o token foi recusado mesmo depois de um login novo.
 */
public class AuthenticationException extends ParceleCartException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro a partir da resposta da API.
     *
     * @param messages mensagens da API (pode ser vazia)
     * @param path rota informada pela API no envelope de erro, ou {@code null}
     * @param body corpo da resposta, ou {@code null} se veio vazio
     */
    public AuthenticationException(List<String> messages, String path, String body) {
        super(401, messages, path, body);
    }

    /**
     * Cria o erro com uma mensagem já pronta, para falhas de autenticação que não vêm de um 401
     * (por exemplo, login respondido sem token).
     *
     * @param message mensagem do erro (em pt-BR)
     * @param status status HTTP da resposta
     */
    public AuthenticationException(String message, int status) {
        super(message, status, Collections.emptyList(), null, null, null);
    }
}

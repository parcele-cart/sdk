package br.com.parcelecart.sdk.exception;

import java.util.List;

/**
 * Base de todos os erros do SDK da ParceleCart.
 *
 * <p>Traz o status HTTP ({@code 0} quando não houve resposta), as mensagens da API (campo
 * {@code message} do envelope de erro, que pode ser lista ou texto solto), o {@code path} e o corpo
 * da resposta. A mensagem segue o formato {@code ParceleCart respondeu 400: <mensagens separadas
 * por "; ">}.
 *
 * <p>Nunca contém o corpo da requisição (dados de cartão), o token nem o {@code clientSecret}.
 * Números de cartão que a API eventualmente ecoar aparecem mascarados ({@code ****1111}).
 */
public class ParceleCartException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;
    private final List<String> messages;
    private final String path;
    private final String body;

    /**
     * Cria o erro de uma resposta HTTP, montando a mensagem no formato padrão
     * ({@code ParceleCart respondeu <status>: <mensagens>}).
     *
     * @param status status HTTP da resposta
     * @param messages mensagens da API (pode ser vazia)
     * @param path rota informada pela API no envelope de erro, ou {@code null}
     * @param body corpo da resposta, ou {@code null} se veio vazio
     */
    public ParceleCartException(int status, List<String> messages, String path, String body) {
        this(formatMessage(status, messages), status, messages, path, body, null);
    }

    /**
     * Cria o erro com uma mensagem já pronta.
     *
     * @param message mensagem do erro (em pt-BR)
     * @param status status HTTP, ou {@code 0} quando não houve resposta
     * @param messages mensagens da API (pode ser vazia)
     * @param path rota informada pela API no envelope de erro, ou {@code null}
     * @param body corpo da resposta, ou {@code null}
     * @param cause causa original, ou {@code null}
     */
    public ParceleCartException(String message, int status, List<String> messages, String path, String body,
            Throwable cause) {
        super(CardNumberMask.mask(message), cause);
        this.status = status;
        this.messages = CardNumberMask.mask(messages);
        this.path = path;
        this.body = CardNumberMask.mask(body);
    }

    /**
     * Monta a mensagem padrão: {@code ParceleCart respondeu <status>: <mensagens separadas por "; ">},
     * ou só {@code ParceleCart respondeu <status>} quando a API não mandou mensagem.
     *
     * @param status status HTTP
     * @param messages mensagens da API
     * @return a mensagem formatada
     */
    public static String formatMessage(int status, List<String> messages) {
        String text = "ParceleCart respondeu " + status;
        return messages == null || messages.isEmpty() ? text : text + ": " + String.join("; ", messages);
    }

    /**
     * Status HTTP da resposta.
     *
     * @return o status HTTP, ou {@code 0} quando não houve resposta (rede ou tempo esgotado)
     */
    public int getStatus() {
        return status;
    }

    /**
     * Mensagens devolvidas pela API no campo {@code message}.
     *
     * @return lista imutável, vazia quando a API não mandou mensagem
     */
    public List<String> getMessages() {
        return messages;
    }

    /**
     * Rota informada pela API no envelope de erro ({@code path}), quando houver.
     *
     * @return a rota, ou {@code null} se a API não informou (ou não houve resposta)
     */
    public String getPath() {
        return path;
    }

    /**
     * Corpo bruto da resposta de erro (só da resposta, nunca da requisição), com números de cartão
     * mascarados.
     *
     * @return o corpo da resposta, ou {@code null} se não houve resposta ou ela veio vazia
     */
    public String getBody() {
        return body;
    }
}

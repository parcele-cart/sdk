package br.com.parcelecart.sdk.exception;

import java.util.Collections;

/**
 * Falha de rede ou tempo esgotado: a chamada não recebeu resposta da ParceleCart, então
 * {@link #getStatus()} é {@code 0} e {@link #getPath()} e {@link #getBody()} são {@code null}.
 *
 * <p>Em chamadas {@code POST} (cobranças) o SDK não repete a chamada: a cobrança pode ter sido
 * criada mesmo sem resposta. Consulte o link ou a venda antes de tentar de novo.
 */
public class ConnectionException extends ParceleCartException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro de conexão.
     *
     * @param message descrição do problema (em pt-BR)
     * @param cause causa original (por exemplo, {@link java.net.http.HttpTimeoutException})
     */
    public ConnectionException(String message, Throwable cause) {
        super(message, 0, Collections.emptyList(), null, null, cause);
    }
}

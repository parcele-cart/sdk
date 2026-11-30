package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.AuthLoginRequest;
import br.com.parcelecart.sdk.model.AuthLoginResponse;
import br.com.parcelecart.sdk.model.RefreshTokenRequest;
import br.com.parcelecart.sdk.model.RefreshTokenResponse;
import java.util.Objects;

/**
 * Autenticação. Normalmente não é preciso usar: o cliente faz login sozinho na primeira chamada,
 * guarda o token em memória e renova quando falta menos de 60 s para vencer ou quando a API
 * responde 401. Estes métodos ficam expostos para quem quiser controlar o token.
 *
 * <p>Obtido por {@link ParceleCart#auth()}.
 */
public class AuthResource {

    private final ApiClient api;

    AuthResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Faz um login novo com as credenciais do cliente e passa a usar o token devolvido nas
     * próximas chamadas.
     *
     * @return a resposta do login, com o token
     * @throws br.com.parcelecart.sdk.exception.AuthenticationException se as credenciais forem
     *     recusadas
     */
    public AuthLoginResponse login() {
        return api.tokens().forceLogin();
    }

    /**
     * Chama {@code POST /v1/auth/login} com as credenciais informadas. Não altera o token guardado
     * pelo cliente.
     *
     * @param request {@code clientId} e {@code clientSecret}
     * @return a resposta do login, com o token
     * @throws br.com.parcelecart.sdk.exception.AuthenticationException se as credenciais forem
     *     recusadas
     */
    public AuthLoginResponse login(AuthLoginRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.login(request);
    }

    /**
     * Chama {@code POST /v1/auth/refresh-token} para renovar um token. Não altera o token guardado
     * pelo cliente.
     *
     * @param request o token atual
     * @return o token novo (ou o mesmo, se ainda for válido)
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.postWithoutToken("/v1/auth/refresh-token", request, api.type(RefreshTokenResponse.class));
    }
}

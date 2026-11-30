// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Modelo {@code RefreshTokenRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code RefreshTokenRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class RefreshTokenRequest {

    @JsonProperty("token")
    private String token;

    /**
     * Cria um {@code RefreshTokenRequest} vazio; preencha com os setters.
     */
    public RefreshTokenRequest() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code token}: token de acesso atual.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code token}, ou {@code null} se ausente
     */
    public String getToken() {
        return token;
    }

    /**
     * Define o campo {@code token}: token de acesso atual.
     *
     * <p>Obrigatório na requisição.
     *
     * @param token o novo valor de {@code token}
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Define o campo {@code token} e devolve este objeto, para encadear chamadas.
     *
     * @param token o novo valor de {@code token}
     * @return este objeto
     */
    public RefreshTokenRequest token(String token) {
        this.token = token;
        return this;
    }

    /**
     * Compara campo a campo com outro objeto da mesma classe.
     *
     * @param o o outro objeto
     * @return {@code true} se todos os campos forem iguais
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RefreshTokenRequest other = (RefreshTokenRequest) o;
        return Objects.equals(token, other.token);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(token);
    }

    /**
     * Representação em texto para depuração. Dados sensíveis aparecem como {@code ***}.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "RefreshTokenRequest{"
                + "token=" + (token == null ? "null" : "***")
                + "}";
    }
}

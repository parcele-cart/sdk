// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Notificação por e-mail do link de pagamento.
 *
 * <p>Gerado a partir de {@code EmailNotification} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class EmailNotification {

    @JsonProperty("email")
    private EmailNotificationEmail email;

    /**
     * Cria um {@code EmailNotification} vazio; preencha com os setters.
     */
    public EmailNotification() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code email}.
     *
     * @return o valor de {@code email}, ou {@code null} se ausente
     */
    public EmailNotificationEmail getEmail() {
        return email;
    }

    /**
     * Define o campo {@code email}.
     *
     * @param email o novo valor de {@code email}
     */
    public void setEmail(EmailNotificationEmail email) {
        this.email = email;
    }

    /**
     * Define o campo {@code email} e devolve este objeto, para encadear chamadas.
     *
     * @param email o novo valor de {@code email}
     * @return este objeto
     */
    public EmailNotification email(EmailNotificationEmail email) {
        this.email = email;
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
        EmailNotification other = (EmailNotification) o;
        return Objects.equals(email, other.email);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "EmailNotification{"
                + "email=" + email
                + "}";
    }
}

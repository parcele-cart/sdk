// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Objects;

/**
 * Objeto {@code email} de {@link EmailNotification}.
 *
 * <p>Gerado a partir de {@code EmailNotification.email} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class EmailNotificationEmail {

    @JsonProperty("to")
    private List<String> to;

    @JsonProperty("cc")
    private List<String> cc;

    /**
     * Cria um {@code EmailNotificationEmail} vazio; preencha com os setters.
     */
    public EmailNotificationEmail() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code to}: destinatários.
     *
     * @return o valor de {@code to}, ou {@code null} se ausente
     */
    public List<String> getTo() {
        return to;
    }

    /**
     * Define o campo {@code to}: destinatários.
     *
     * @param to o novo valor de {@code to}
     */
    public void setTo(List<String> to) {
        this.to = to;
    }

    /**
     * Define o campo {@code to} e devolve este objeto, para encadear chamadas.
     *
     * @param to o novo valor de {@code to}
     * @return este objeto
     */
    public EmailNotificationEmail to(List<String> to) {
        this.to = to;
        return this;
    }

    /**
     * Devolve o campo {@code cc}: cópias.
     *
     * @return o valor de {@code cc}, ou {@code null} se ausente
     */
    public List<String> getCc() {
        return cc;
    }

    /**
     * Define o campo {@code cc}: cópias.
     *
     * @param cc o novo valor de {@code cc}
     */
    public void setCc(List<String> cc) {
        this.cc = cc;
    }

    /**
     * Define o campo {@code cc} e devolve este objeto, para encadear chamadas.
     *
     * @param cc o novo valor de {@code cc}
     * @return este objeto
     */
    public EmailNotificationEmail cc(List<String> cc) {
        this.cc = cc;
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
        EmailNotificationEmail other = (EmailNotificationEmail) o;
        return Objects.equals(to, other.to)
                && Objects.equals(cc, other.cc);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(to, cc);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "EmailNotificationEmail{"
                + "to=" + to
                + ", cc=" + cc
                + "}";
    }
}

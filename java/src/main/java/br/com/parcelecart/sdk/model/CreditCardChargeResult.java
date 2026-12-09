// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

/**
 * Modelo {@code CreditCardChargeResult} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code CreditCardChargeResult} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class CreditCardChargeResult {

    /**
     * Status da cobrança.
     *
     * <p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.
     */
    public enum Status implements ApiEnum {
        /**
         * Valor <code>"PENDENTE"</code> na API.
         */
        PENDENTE("PENDENTE"),

        /**
         * Valor <code>"PROCESSANDO"</code> na API.
         */
        PROCESSANDO("PROCESSANDO"),

        /**
         * Valor <code>"PAGO"</code> na API.
         */
        PAGO("PAGO"),

        /**
         * Valor <code>"CANCELADO"</code> na API.
         */
        CANCELADO("CANCELADO"),

        /**
         * Valor <code>"ESTORNADO"</code> na API.
         */
        ESTORNADO("ESTORNADO"),

        /**
         * Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).
         * Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.
         */
        UNKNOWN(null);

        private final String value;

        Status(String value) {
            this.value = value;
        }

        /**
         * Devolve o texto exato usado pela API.
         *
         * @return o valor na API, ou {@code null} para {@link #UNKNOWN}
         */
        @Override
        @JsonValue
        public String getValue() {
            return value;
        }

        /**
         * Converte o texto da API no valor do enum. Texto desconhecido vira {@link #UNKNOWN}, para a
         * resposta continuar legível quando a API ganhar valores novos.
         *
         * @param value texto recebido da API
         * @return o valor correspondente, {@link #UNKNOWN} se o texto não for conhecido, ou {@code null} se
         *     {@code value} for {@code null}
         */
        @JsonCreator
        public static Status fromValue(String value) {
            if (value == null) {
                return null;
            }
            for (Status candidate : values()) {
                if (value.equals(candidate.value)) {
                    return candidate;
                }
            }
            return UNKNOWN;
        }

        /**
         * Devolve o texto usado pela API (ou {@code UNKNOWN} para {@link #UNKNOWN}).
         *
         * @return o texto do valor
         */
        @Override
        public String toString() {
            return value != null ? value : name();
        }
    }

    /**
     * Só quando o pedido trouxe {@code payment.feePayer}: quem pagou a taxa nesta cobrança.
     *
     * <p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.
     */
    public enum FeePayer implements ApiEnum {
        /**
         * Valor <code>"CUSTOMER"</code> na API.
         */
        CUSTOMER("CUSTOMER"),

        /**
         * Valor <code>"ESTABLISHMENT"</code> na API.
         */
        ESTABLISHMENT("ESTABLISHMENT"),

        /**
         * Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).
         * Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.
         */
        UNKNOWN(null);

        private final String value;

        FeePayer(String value) {
            this.value = value;
        }

        /**
         * Devolve o texto exato usado pela API.
         *
         * @return o valor na API, ou {@code null} para {@link #UNKNOWN}
         */
        @Override
        @JsonValue
        public String getValue() {
            return value;
        }

        /**
         * Converte o texto da API no valor do enum. Texto desconhecido vira {@link #UNKNOWN}, para a
         * resposta continuar legível quando a API ganhar valores novos.
         *
         * @param value texto recebido da API
         * @return o valor correspondente, {@link #UNKNOWN} se o texto não for conhecido, ou {@code null} se
         *     {@code value} for {@code null}
         */
        @JsonCreator
        public static FeePayer fromValue(String value) {
            if (value == null) {
                return null;
            }
            for (FeePayer candidate : values()) {
                if (value.equals(candidate.value)) {
                    return candidate;
                }
            }
            return UNKNOWN;
        }

        /**
         * Devolve o texto usado pela API (ou {@code UNKNOWN} para {@link #UNKNOWN}).
         *
         * @return o texto do valor
         */
        @Override
        public String toString() {
            return value != null ? value : name();
        }
    }

    @JsonProperty("idPaymentLink")
    private String idPaymentLink;

    @JsonProperty("status")
    private Status status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("feePayer")
    private FeePayer feePayer;

    /**
     * Cria um {@code CreditCardChargeResult} vazio; preencha com os setters.
     */
    public CreditCardChargeResult() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code idPaymentLink}.
     *
     * @return o valor de {@code idPaymentLink}, ou {@code null} se ausente
     */
    public String getIdPaymentLink() {
        return idPaymentLink;
    }

    /**
     * Define o campo {@code idPaymentLink}.
     *
     * @param idPaymentLink o novo valor de {@code idPaymentLink}
     */
    public void setIdPaymentLink(String idPaymentLink) {
        this.idPaymentLink = idPaymentLink;
    }

    /**
     * Define o campo {@code idPaymentLink} e devolve este objeto, para encadear chamadas.
     *
     * @param idPaymentLink o novo valor de {@code idPaymentLink}
     * @return este objeto
     */
    public CreditCardChargeResult idPaymentLink(String idPaymentLink) {
        this.idPaymentLink = idPaymentLink;
        return this;
    }

    /**
     * Devolve o campo {@code status}: status da cobrança.
     *
     * @return o valor de {@code status}, ou {@code null} se ausente
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Define o campo {@code status}: status da cobrança.
     *
     * @param status o novo valor de {@code status}
     */
    public void setStatus(Status status) {
        this.status = status;
    }

    /**
     * Define o campo {@code status} e devolve este objeto, para encadear chamadas.
     *
     * @param status o novo valor de {@code status}
     * @return este objeto
     */
    public CreditCardChargeResult status(Status status) {
        this.status = status;
        return this;
    }

    /**
     * Devolve o campo {@code message}: mensagem amigável de status.
     *
     * @return o valor de {@code message}, ou {@code null} se ausente
     */
    public String getMessage() {
        return message;
    }

    /**
     * Define o campo {@code message}: mensagem amigável de status.
     *
     * @param message o novo valor de {@code message}
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Define o campo {@code message} e devolve este objeto, para encadear chamadas.
     *
     * @param message o novo valor de {@code message}
     * @return este objeto
     */
    public CreditCardChargeResult message(String message) {
        this.message = message;
        return this;
    }

    /**
     * Devolve o campo {@code feePayer}: só quando o pedido trouxe {@code payment.feePayer}: quem pagou a taxa nesta cobrança.
     *
     * @return o valor de {@code feePayer}, ou {@code null} se ausente
     */
    public FeePayer getFeePayer() {
        return feePayer;
    }

    /**
     * Define o campo {@code feePayer}: só quando o pedido trouxe {@code payment.feePayer}: quem pagou a taxa nesta cobrança.
     *
     * @param feePayer o novo valor de {@code feePayer}
     */
    public void setFeePayer(FeePayer feePayer) {
        this.feePayer = feePayer;
    }

    /**
     * Define o campo {@code feePayer} e devolve este objeto, para encadear chamadas.
     *
     * @param feePayer o novo valor de {@code feePayer}
     * @return este objeto
     */
    public CreditCardChargeResult feePayer(FeePayer feePayer) {
        this.feePayer = feePayer;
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
        CreditCardChargeResult other = (CreditCardChargeResult) o;
        return Objects.equals(idPaymentLink, other.idPaymentLink)
                && Objects.equals(status, other.status)
                && Objects.equals(message, other.message)
                && Objects.equals(feePayer, other.feePayer);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(idPaymentLink, status, message, feePayer);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "CreditCardChargeResult{"
                + "idPaymentLink=" + idPaymentLink
                + ", status=" + status
                + ", message=" + message
                + ", feePayer=" + feePayer
                + "}";
    }
}

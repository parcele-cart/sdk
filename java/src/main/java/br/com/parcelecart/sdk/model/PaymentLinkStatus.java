// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Status do link de pagamento.
 *
 * <p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.
 */
public enum PaymentLinkStatus implements ApiEnum {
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
     * Valor <code>"EXPIRADO"</code> na API.
     */
    EXPIRADO("EXPIRADO"),

    /**
     * Valor <code>"CANCELADO"</code> na API.
     */
    CANCELADO("CANCELADO"),

    /**
     * Valor <code>"ESTORNADA"</code> na API.
     */
    ESTORNADA("ESTORNADA"),

    /**
     * Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).
     * Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.
     */
    UNKNOWN(null);

    private final String value;

    PaymentLinkStatus(String value) {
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
    public static PaymentLinkStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (PaymentLinkStatus candidate : values()) {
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

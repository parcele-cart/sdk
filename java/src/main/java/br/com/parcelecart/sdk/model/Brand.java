// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Bandeira do cartão.
 *
 * <p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.
 */
public enum Brand implements ApiEnum {
    /**
     * Valor <code>"VISA"</code> na API.
     */
    VISA("VISA"),

    /**
     * Valor <code>"MASTERCARD"</code> na API.
     */
    MASTERCARD("MASTERCARD"),

    /**
     * Valor <code>"MAESTRO"</code> na API.
     */
    MAESTRO("MAESTRO"),

    /**
     * Valor <code>"ELO CREDITO"</code> na API.
     */
    ELO_CREDITO("ELO CREDITO"),

    /**
     * Valor <code>"VISA ELECTRON"</code> na API.
     */
    VISA_ELECTRON("VISA ELECTRON"),

    /**
     * Valor <code>"ELO DÉBITO"</code> na API.
     */
    ELO_DEBITO("ELO DÉBITO"),

    /**
     * Valor <code>"AMEX"</code> na API.
     */
    AMEX("AMEX"),

    /**
     * Valor <code>"HIPERCARD"</code> na API.
     */
    HIPERCARD("HIPERCARD"),

    /**
     * Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).
     * Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.
     */
    UNKNOWN(null);

    private final String value;

    Brand(String value) {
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
    public static Brand fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (Brand candidate : values()) {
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

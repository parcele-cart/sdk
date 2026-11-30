// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Data de referência do filtro: {@code DUE_DATE} (vencimento), {@code CREATION} (criação), {@code UPDATE} (última atualização), {@code PAYMENT_DATE} (pagamento).
 *
 * <p>Padrão da API quando omitido: {@code DUE_DATE}.
 *
 * <p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.
 */
public enum DateType implements ApiEnum {
    /**
     * Valor <code>"DUE_DATE"</code> na API.
     */
    DUE_DATE("DUE_DATE"),

    /**
     * Valor <code>"CREATION"</code> na API.
     */
    CREATION("CREATION"),

    /**
     * Valor <code>"UPDATE"</code> na API.
     */
    UPDATE("UPDATE"),

    /**
     * Valor <code>"PAYMENT_DATE"</code> na API.
     */
    PAYMENT_DATE("PAYMENT_DATE"),

    /**
     * Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).
     * Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.
     */
    UNKNOWN(null);

    private final String value;

    DateType(String value) {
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
    public static DateType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (DateType candidate : values()) {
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

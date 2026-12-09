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
 * Modelo {@code FeeSimulationRequest} da API ParceleCart.
 *
 * <p>Gerado a partir de {@code FeeSimulationRequest} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class FeeSimulationRequest {

    /**
     * Opcional. Quem paga a taxa do cartão de crédito na simulação: {@code CUSTOMER} (repassa: {@code total_amount} com a taxa por cima do valor) ou {@code ESTABLISHMENT} (absorve: {@code total_amount} igual ao valor). Sem o campo, a simulação repassa, como sempre (o mesmo que {@code CUSTOMER}).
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

    @JsonProperty("value")
    private Integer value;

    @JsonProperty("typeOut")
    private TypeOut typeOut;

    @JsonProperty("feePayer")
    private FeePayer feePayer;

    /**
     * Cria um {@code FeeSimulationRequest} vazio; preencha com os setters.
     */
    public FeeSimulationRequest() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code value}: valor a simular, em centavos.
     *
     * @return o valor de {@code value}, ou {@code null} se ausente
     */
    public Integer getValue() {
        return value;
    }

    /**
     * Define o campo {@code value}: valor a simular, em centavos.
     *
     * @param value o novo valor de {@code value}
     */
    public void setValue(Integer value) {
        this.value = value;
    }

    /**
     * Define o campo {@code value} e devolve este objeto, para encadear chamadas.
     *
     * @param value o novo valor de {@code value}
     * @return este objeto
     */
    public FeeSimulationRequest value(Integer value) {
        this.value = value;
        return this;
    }

    /**
     * Devolve o campo {@code typeOut}.
     *
     * <p>Obrigatório na requisição.
     *
     * @return o valor de {@code typeOut}, ou {@code null} se ausente
     */
    public TypeOut getTypeOut() {
        return typeOut;
    }

    /**
     * Define o campo {@code typeOut}.
     *
     * <p>Obrigatório na requisição.
     *
     * @param typeOut o novo valor de {@code typeOut}
     */
    public void setTypeOut(TypeOut typeOut) {
        this.typeOut = typeOut;
    }

    /**
     * Define o campo {@code typeOut} e devolve este objeto, para encadear chamadas.
     *
     * @param typeOut o novo valor de {@code typeOut}
     * @return este objeto
     */
    public FeeSimulationRequest typeOut(TypeOut typeOut) {
        this.typeOut = typeOut;
        return this;
    }

    /**
     * Devolve o campo {@code feePayer}: opcional. Quem paga a taxa do cartão de crédito na simulação: {@code CUSTOMER} (repassa: {@code total_amount} com a taxa por cima do valor) ou {@code ESTABLISHMENT} (absorve: {@code total_amount} igual ao valor). Sem o campo, a simulação repassa, como sempre (o mesmo que {@code CUSTOMER}).
     *
     * @return o valor de {@code feePayer}, ou {@code null} se ausente
     */
    public FeePayer getFeePayer() {
        return feePayer;
    }

    /**
     * Define o campo {@code feePayer}: opcional. Quem paga a taxa do cartão de crédito na simulação: {@code CUSTOMER} (repassa: {@code total_amount} com a taxa por cima do valor) ou {@code ESTABLISHMENT} (absorve: {@code total_amount} igual ao valor). Sem o campo, a simulação repassa, como sempre (o mesmo que {@code CUSTOMER}).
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
    public FeeSimulationRequest feePayer(FeePayer feePayer) {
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
        FeeSimulationRequest other = (FeeSimulationRequest) o;
        return Objects.equals(value, other.value)
                && Objects.equals(typeOut, other.typeOut)
                && Objects.equals(feePayer, other.feePayer);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(value, typeOut, feePayer);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "FeeSimulationRequest{"
                + "value=" + value
                + ", typeOut=" + typeOut
                + ", feePayer=" + feePayer
                + "}";
    }
}

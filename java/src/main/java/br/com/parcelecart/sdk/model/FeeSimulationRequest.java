// Gerado por java/scripts/generate-models.mjs a partir de openapi/openapi.json. Não edite à mão.
package br.com.parcelecart.sdk.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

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

    @JsonProperty("value")
    private Integer value;

    @JsonProperty("typeOut")
    private TypeOut typeOut;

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
                && Objects.equals(typeOut, other.typeOut);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(value, typeOut);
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
                + "}";
    }
}

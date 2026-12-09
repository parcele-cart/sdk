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
 * Objeto {@code payment} de {@link CreditCardChargeRequest}.
 *
 * <p>Gerado a partir de {@code CreditCardChargeRequest.payment} em {@code openapi/openapi.json}.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        isGetterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE)
public class CreditCardChargeRequestPayment {

    /**
     * Valores aceitos em {@code CreditCardChargeRequestPayment.paymentMethod}.
     *
     * <p>Padrão da API quando omitido: {@code CREDIT_CARD}.
     *
     * <p>Valores que esta versão do SDK ainda não conhece chegam como {@link #UNKNOWN}.
     */
    public enum PaymentMethod implements ApiEnum {
        /**
         * Valor <code>"CREDIT_CARD"</code> na API.
         */
        CREDIT_CARD("CREDIT_CARD"),

        /**
         * Valor que esta versão do SDK não conhece (a API pode ter criado um valor novo).
         * Só aparece em respostas: o SDK recusa enviá-lo numa requisição, antes de chamar a API.
         */
        UNKNOWN(null);

        private final String value;

        PaymentMethod(String value) {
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
        public static PaymentMethod fromValue(String value) {
            if (value == null) {
                return null;
            }
            for (PaymentMethod candidate : values()) {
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
     * Opcional. Quem paga a taxa do cartão nesta cobrança: {@code CUSTOMER} (repassa: o cartão é cobrado com a taxa por cima e o estabelecimento recebe o valor do serviço) ou {@code ESTABLISHMENT} (absorve: o cartão é cobrado no valor do serviço e o estabelecimento recebe descontada a taxa). Com o campo, {@code paymentLink.valueBrute} é o valor do serviço. Sem o campo, vale o cálculo de sempre: {@code valueBrute} é o valor cobrado no cartão, a cobrança nasce com {@code valueBrute} menos a taxa da parcela e o pagador paga a taxa.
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

    @JsonProperty("paymentMethod")
    private PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;

    @JsonProperty("installment")
    private Integer installment;

    @JsonProperty("feePayer")
    private FeePayer feePayer;

    /**
     * Cria um {@code CreditCardChargeRequestPayment} vazio; preencha com os setters.
     * Já começa com o padrão da documentação em {@code paymentMethod}.
     */
    public CreditCardChargeRequestPayment() {
        // Construtor vazio usado pelo Jackson e por quem monta a requisição.
    }

    /**
     * Devolve o campo {@code paymentMethod}.
     *
     * <p>Obrigatório na requisição. Começa com <code>"CREDIT_CARD"</code>, o padrão da documentação.
     *
     * @return o valor de {@code paymentMethod}, ou {@code null} se ausente
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Define o campo {@code paymentMethod}.
     *
     * <p>Obrigatório na requisição. Começa com <code>"CREDIT_CARD"</code>, o padrão da documentação.
     *
     * @param paymentMethod o novo valor de {@code paymentMethod}
     */
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Define o campo {@code paymentMethod} e devolve este objeto, para encadear chamadas.
     *
     * @param paymentMethod o novo valor de {@code paymentMethod}
     * @return este objeto
     */
    public CreditCardChargeRequestPayment paymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    /**
     * Devolve o campo {@code installment}: número de parcelas.
     *
     * <p>Obrigatório na requisição. Padrão da API quando omitido: <code>18</code> (o SDK não preenche este valor).
     *
     * @return o valor de {@code installment}, ou {@code null} se ausente
     */
    public Integer getInstallment() {
        return installment;
    }

    /**
     * Define o campo {@code installment}: número de parcelas.
     *
     * <p>Obrigatório na requisição. Padrão da API quando omitido: <code>18</code> (o SDK não preenche este valor).
     *
     * @param installment o novo valor de {@code installment}
     */
    public void setInstallment(Integer installment) {
        this.installment = installment;
    }

    /**
     * Define o campo {@code installment} e devolve este objeto, para encadear chamadas.
     *
     * @param installment o novo valor de {@code installment}
     * @return este objeto
     */
    public CreditCardChargeRequestPayment installment(Integer installment) {
        this.installment = installment;
        return this;
    }

    /**
     * Devolve o campo {@code feePayer}: opcional. Quem paga a taxa do cartão nesta cobrança: {@code CUSTOMER} (repassa: o cartão é cobrado com a taxa por cima e o estabelecimento recebe o valor do serviço) ou {@code ESTABLISHMENT} (absorve: o cartão é cobrado no valor do serviço e o estabelecimento recebe descontada a taxa). Com o campo, {@code paymentLink.valueBrute} é o valor do serviço. Sem o campo, vale o cálculo de sempre: {@code valueBrute} é o valor cobrado no cartão, a cobrança nasce com {@code valueBrute} menos a taxa da parcela e o pagador paga a taxa.
     *
     * @return o valor de {@code feePayer}, ou {@code null} se ausente
     */
    public FeePayer getFeePayer() {
        return feePayer;
    }

    /**
     * Define o campo {@code feePayer}: opcional. Quem paga a taxa do cartão nesta cobrança: {@code CUSTOMER} (repassa: o cartão é cobrado com a taxa por cima e o estabelecimento recebe o valor do serviço) ou {@code ESTABLISHMENT} (absorve: o cartão é cobrado no valor do serviço e o estabelecimento recebe descontada a taxa). Com o campo, {@code paymentLink.valueBrute} é o valor do serviço. Sem o campo, vale o cálculo de sempre: {@code valueBrute} é o valor cobrado no cartão, a cobrança nasce com {@code valueBrute} menos a taxa da parcela e o pagador paga a taxa.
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
    public CreditCardChargeRequestPayment feePayer(FeePayer feePayer) {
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
        CreditCardChargeRequestPayment other = (CreditCardChargeRequestPayment) o;
        return Objects.equals(paymentMethod, other.paymentMethod)
                && Objects.equals(installment, other.installment)
                && Objects.equals(feePayer, other.feePayer);
    }

    /**
     * Calcula o hash a partir de todos os campos.
     *
     * @return o hash deste objeto
     */
    @Override
    public int hashCode() {
        return Objects.hash(paymentMethod, installment, feePayer);
    }

    /**
     * Representação em texto para depuração.
     *
     * @return os campos deste objeto em texto
     */
    @Override
    public String toString() {
        return "CreditCardChargeRequestPayment{"
                + "paymentMethod=" + paymentMethod
                + ", installment=" + installment
                + ", feePayer=" + feePayer
                + "}";
    }
}

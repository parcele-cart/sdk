package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.DateType;
import br.com.parcelecart.sdk.model.OrderOrientation;
import br.com.parcelecart.sdk.model.PaymentLinkStatus;
import java.util.Map;

/**
 * Parâmetros de {@link PaymentLinksResource#list(PaymentLinkListParams)}
 * ({@code GET /v1/payment-link/list}). Os nomes são os da documentação; o que não for informado
 * fica fora da URL.
 *
 * <p>A API exige {@code dateType}, {@code startDate}, {@code endDate}, {@code startTime} e
 * {@code endTime}; sem eles, {@link Builder#build()} lança {@link IllegalArgumentException} antes
 * de qualquer chamada. Exemplo:
 *
 * <pre>{@code
 * PaymentLinkListParams params = PaymentLinkListParams.builder()
 *     .dateType(DateType.CREATION)
 *     .startDate("2026-09-01").endDate("2026-09-30")
 *     .startTime("00:00:00").endTime("23:59:59")
 *     .orderField(PaymentLinkListParams.OrderField.CREATED_AT)
 *     .orderOrientation(OrderOrientation.DESC)
 *     .build();
 * }</pre>
 */
public final class PaymentLinkListParams {

    /** Campo de ordenação ({@code orderField}). */
    public enum OrderField {
        /** {@code id}. */
        ID("id"),
        /** {@code valueLiquid}. */
        VALUE_LIQUID("valueLiquid"),
        /** {@code expirationDate}. */
        EXPIRATION_DATE("expirationDate"),
        /** {@code createdAt} (padrão da API). */
        CREATED_AT("createdAt");

        private final String value;

        OrderField(String value) {
            this.value = value;
        }

        /**
         * Texto exato enviado à API.
         *
         * @return o valor na API
         */
        public String getValue() {
            return value;
        }
    }

    private final Map<String, String> query;

    private PaymentLinkListParams(Builder builder) {
        QueryBuilder.require(builder.dateType, "Informe o dateType (DateType.DUE_DATE, CREATION, UPDATE ou PAYMENT_DATE).");
        QueryBuilder.require(builder.startDate, "Informe o startDate, no formato AAAA-MM-DD.");
        QueryBuilder.require(builder.endDate, "Informe o endDate, no formato AAAA-MM-DD.");
        QueryBuilder.require(builder.startTime, "Informe o startTime, no formato HH:mm:ss.");
        QueryBuilder.require(builder.endTime, "Informe o endTime, no formato HH:mm:ss.");
        this.query = new QueryBuilder()
                .add("orderOrientation", builder.orderOrientation,
                        builder.orderOrientation == null ? null : builder.orderOrientation.getValue())
                .add("orderField", builder.orderField == null ? null : builder.orderField.getValue())
                .add("page", builder.page)
                .add("limit", builder.limit)
                .add("dateType", builder.dateType, builder.dateType == null ? null : builder.dateType.getValue())
                .add("startDate", builder.startDate)
                .add("endDate", builder.endDate)
                .add("startTime", builder.startTime)
                .add("endTime", builder.endTime)
                .add("order", builder.order)
                .add("status", builder.status, builder.status == null ? null : builder.status.getValue())
                .build();
    }

    /**
     * Começa a montar os parâmetros.
     *
     * @return um builder vazio
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Parâmetros já codificáveis, na ordem da documentação, sem os vazios. */
    Map<String, String> toQuery() {
        return query;
    }

    /**
     * Texto da consulta, sem codificação (para depuração).
     *
     * @return os parâmetros informados
     */
    @Override
    public String toString() {
        return "PaymentLinkListParams" + query;
    }

    /** Builder de {@link PaymentLinkListParams}. */
    public static final class Builder {
        private OrderOrientation orderOrientation;
        private OrderField orderField;
        private Integer page;
        private Integer limit;
        private DateType dateType;
        private String startDate;
        private String endDate;
        private String startTime;
        private String endTime;
        private String order;
        private PaymentLinkStatus status;

        private Builder() {
        }

        /**
         * Orientação da ordenação ({@code orderOrientation}).
         *
         * @param orderOrientation {@code ASC} ou {@code DESC}
         * @return este builder
         */
        public Builder orderOrientation(OrderOrientation orderOrientation) {
            this.orderOrientation = orderOrientation;
            return this;
        }

        /**
         * Campo de ordenação ({@code orderField}).
         *
         * @param orderField o campo
         * @return este builder
         */
        public Builder orderField(OrderField orderField) {
            this.orderField = orderField;
            return this;
        }

        /**
         * Número da página ({@code page}), a partir de 1.
         *
         * @param page a página
         * @return este builder
         */
        public Builder page(Integer page) {
            this.page = page;
            return this;
        }

        /**
         * Registros por página ({@code limit}).
         *
         * @param limit quantidade por página
         * @return este builder
         */
        public Builder limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        /**
         * Qual data usar no filtro do período ({@code dateType}). Obrigatório na API.
         *
         * @param dateType vencimento, criação, última atualização ou pagamento
         * @return este builder
         */
        public Builder dateType(DateType dateType) {
            this.dateType = dateType;
            return this;
        }

        /**
         * Data inicial ({@code startDate}), no formato {@code AAAA-MM-DD}. Obrigatório na API.
         *
         * @param startDate a data inicial
         * @return este builder
         */
        public Builder startDate(String startDate) {
            this.startDate = startDate;
            return this;
        }

        /**
         * Data final ({@code endDate}), no formato {@code AAAA-MM-DD}. Obrigatório na API.
         *
         * @param endDate a data final
         * @return este builder
         */
        public Builder endDate(String endDate) {
            this.endDate = endDate;
            return this;
        }

        /**
         * Hora inicial ({@code startTime}), no formato {@code HH:mm:ss}. Obrigatório na API.
         *
         * @param startTime a hora inicial
         * @return este builder
         */
        public Builder startTime(String startTime) {
            this.startTime = startTime;
            return this;
        }

        /**
         * Hora final ({@code endTime}), no formato {@code HH:mm:ss}. Obrigatório na API.
         *
         * @param endTime a hora final
         * @return este builder
         */
        public Builder endTime(String endTime) {
            this.endTime = endTime;
            return this;
        }

        /**
         * Filtra por número de pedido ({@code order}, compara com {@code orderIds}).
         *
         * @param order o número do pedido
         * @return este builder
         */
        public Builder order(String order) {
            this.order = order;
            return this;
        }

        /**
         * Filtra por status do link ({@code status}).
         *
         * @param status o status
         * @return este builder
         */
        public Builder status(PaymentLinkStatus status) {
            this.status = status;
            return this;
        }

        /**
         * Cria os parâmetros.
         *
         * @return os parâmetros prontos para {@link PaymentLinksResource#list(PaymentLinkListParams)}
         * @throws IllegalArgumentException se faltar {@code dateType}, {@code startDate},
         *     {@code endDate}, {@code startTime} ou {@code endTime} (obrigatórios na API), ou se algum
         *     enum for {@code UNKNOWN}
         */
        public PaymentLinkListParams build() {
            return new PaymentLinkListParams(this);
        }
    }
}

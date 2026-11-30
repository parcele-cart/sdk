package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.Brand;
import br.com.parcelecart.sdk.model.OrderOrientation;
import br.com.parcelecart.sdk.model.SaleStatus;
import br.com.parcelecart.sdk.model.TypeOfSale;
import java.util.Map;

/**
 * Parâmetros de {@link SalesResource#list(SaleListParams)} ({@code GET /v1/sale/list}). Os nomes são
 * os da documentação; o que não for informado fica fora da URL.
 *
 * <p>A API exige {@code startDate}, {@code endDate}, {@code startTime} e {@code endTime}; sem eles,
 * {@link Builder#build()} lança {@link IllegalArgumentException} antes de qualquer chamada. Exemplo:
 *
 * <pre>{@code
 * SaleListParams params = SaleListParams.builder()
 *     .startDate("2026-09-01").endDate("2026-09-30")
 *     .startTime("00:00:00").endTime("23:59:59")
 *     .status(SaleStatus.CONFIRMADA)
 *     .typeOfPayment(SaleListParams.TypeOfPayment.CREDITO_A_VISTA)
 *     .build();
 * }</pre>
 */
public final class SaleListParams {

    /** Campo de ordenação ({@code orderField}). */
    public enum OrderField {
        /** {@code id}. */
        ID("id"),
        /** {@code dateOfSale}. */
        DATE_OF_SALE("dateOfSale"),
        /** {@code dateOfReceivables}. */
        DATE_OF_RECEIVABLES("dateOfReceivables"),
        /** {@code valueLiquid}. */
        VALUE_LIQUID("valueLiquid"),
        /** {@code valueBrute}. */
        VALUE_BRUTE("valueBrute"),
        /** {@code brand}. */
        BRAND("brand"),
        /** {@code installment}. */
        INSTALLMENT("installment"),
        /** {@code typeOfPayment}. */
        TYPE_OF_PAYMENT("typeOfPayment"),
        /** {@code typeOfSale}. */
        TYPE_OF_SALE("typeOfSale"),
        /** {@code cardNumber}. */
        CARD_NUMBER("cardNumber"),
        /** {@code cardHolder}. */
        CARD_HOLDER("cardHolder"),
        /** {@code status}. */
        STATUS("status");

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

    /** Tipo de pagamento ({@code typeOfPayment}), com o texto exato da API. */
    public enum TypeOfPayment {
        /** {@code Crédito à Vista}. */
        CREDITO_A_VISTA("Crédito à Vista"),
        /** {@code Débito}. */
        DEBITO("Débito"),
        /** {@code Crédito Parcelado}. */
        CREDITO_PARCELADO("Crédito Parcelado"),
        /** {@code Cancelamento}. */
        CANCELAMENTO("Cancelamento"),
        /** {@code PIX}. */
        PIX("PIX");

        private final String value;

        TypeOfPayment(String value) {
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

    private SaleListParams(Builder builder) {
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
                .add("startDate", builder.startDate)
                .add("endDate", builder.endDate)
                .add("startTime", builder.startTime)
                .add("endTime", builder.endTime)
                .add("status", builder.status, builder.status == null ? null : builder.status.getValue())
                .add("order", builder.order)
                .add("typeOfPayment", builder.typeOfPayment == null ? null : builder.typeOfPayment.getValue())
                .add("typeOfSale", builder.typeOfSale,
                        builder.typeOfSale == null ? null : builder.typeOfSale.getValue())
                .add("installment", builder.installment)
                .add("minValueLiquid", builder.minValueLiquid)
                .add("maxValueLiquid", builder.maxValueLiquid)
                .add("minValueBrute", builder.minValueBrute)
                .add("maxValueBrute", builder.maxValueBrute)
                .add("brand", builder.brand, builder.brand == null ? null : builder.brand.getValue())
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

    /** Parâmetros na ordem da documentação, sem os vazios. */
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
        return "SaleListParams" + query;
    }

    /** Builder de {@link SaleListParams}. */
    public static final class Builder {
        private OrderOrientation orderOrientation;
        private OrderField orderField;
        private Integer page;
        private Integer limit;
        private String startDate;
        private String endDate;
        private String startTime;
        private String endTime;
        private SaleStatus status;
        private String order;
        private TypeOfPayment typeOfPayment;
        private TypeOfSale typeOfSale;
        private Integer installment;
        private String minValueLiquid;
        private String maxValueLiquid;
        private String minValueBrute;
        private String maxValueBrute;
        private Brand brand;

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
         * Filtra por status da venda ({@code status}).
         *
         * @param status o status
         * @return este builder
         */
        public Builder status(SaleStatus status) {
            this.status = status;
            return this;
        }

        /**
         * Filtra por número de pedido ({@code order}).
         *
         * @param order o número do pedido
         * @return este builder
         */
        public Builder order(String order) {
            this.order = order;
            return this;
        }

        /**
         * Tipo de pagamento ({@code typeOfPayment}).
         *
         * @param typeOfPayment o tipo, enviado com o texto exato da API (ex.: {@code Crédito à Vista})
         * @return este builder
         */
        public Builder typeOfPayment(TypeOfPayment typeOfPayment) {
            this.typeOfPayment = typeOfPayment;
            return this;
        }

        /**
         * Canal da venda ({@code typeOfSale}).
         *
         * @param typeOfSale {@code POS} ou {@code LINK}
         * @return este builder
         */
        public Builder typeOfSale(TypeOfSale typeOfSale) {
            this.typeOfSale = typeOfSale;
            return this;
        }

        /**
         * Número de parcelas ({@code installment}), de 1 a 12.
         *
         * @param installment as parcelas
         * @return este builder
         */
        public Builder installment(Integer installment) {
            this.installment = installment;
            return this;
        }

        /**
         * Valor líquido mínimo, em centavos ({@code minValueLiquid}).
         *
         * @param minValueLiquid o valor em centavos, como texto (ex.: {@code "1000"})
         * @return este builder
         */
        public Builder minValueLiquid(String minValueLiquid) {
            this.minValueLiquid = minValueLiquid;
            return this;
        }

        /**
         * Valor líquido máximo, em centavos ({@code maxValueLiquid}).
         *
         * @param maxValueLiquid o valor em centavos, como texto
         * @return este builder
         */
        public Builder maxValueLiquid(String maxValueLiquid) {
            this.maxValueLiquid = maxValueLiquid;
            return this;
        }

        /**
         * Valor bruto mínimo, em centavos ({@code minValueBrute}).
         *
         * @param minValueBrute o valor em centavos, como texto
         * @return este builder
         */
        public Builder minValueBrute(String minValueBrute) {
            this.minValueBrute = minValueBrute;
            return this;
        }

        /**
         * Valor bruto máximo, em centavos ({@code maxValueBrute}).
         *
         * @param maxValueBrute o valor em centavos, como texto
         * @return este builder
         */
        public Builder maxValueBrute(String maxValueBrute) {
            this.maxValueBrute = maxValueBrute;
            return this;
        }

        /**
         * Bandeira do cartão ({@code brand}).
         *
         * @param brand a bandeira
         * @return este builder
         */
        public Builder brand(Brand brand) {
            this.brand = brand;
            return this;
        }

        /**
         * Cria os parâmetros.
         *
         * @return os parâmetros prontos para {@link SalesResource#list(SaleListParams)}
         * @throws IllegalArgumentException se faltar {@code startDate}, {@code endDate},
         *     {@code startTime} ou {@code endTime} (obrigatórios na API), ou se algum enum for
         *     {@code UNKNOWN}
         */
        public SaleListParams build() {
            return new SaleListParams(this);
        }
    }
}

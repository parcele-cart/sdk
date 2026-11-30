package br.com.parcelecart.sdk;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;

/**
 * Cliente da API REST da ParceleCart.
 *
 * <p>Crie uma vez e reaproveite em toda a aplicação: o cliente é seguro para uso por várias
 * threads, guarda o token em memória e faz um login só mesmo com chamadas simultâneas.
 *
 * <pre>{@code
 * ParceleCart parcelecart = ParceleCart.builder()
 *     .clientId(System.getenv("PARCELECART_CLIENT_ID"))
 *     .clientSecret(System.getenv("PARCELECART_CLIENT_SECRET"))
 *     .environment(Environment.SANDBOX)
 *     .build();
 *
 * PaymentLink link = parcelecart.paymentLinks().create(request);
 * }</pre>
 *
 * <p>O login ({@code POST /v1/auth/login}) acontece sozinho na primeira chamada. O token é
 * renovado quando falta menos de 60 s para vencer e, se a API responder 401, o cliente faz login
 * de novo e repete a chamada uma única vez.
 */
public final class ParceleCart {

    /** Tempo máximo padrão de cada requisição: 30 s. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    /** Quantidade padrão de retentativas de {@code GET}: 2. */
    public static final int DEFAULT_MAX_RETRIES = 2;

    /** Versão do SDK, enviada no {@code User-Agent} ({@code parcelecart-sdk-java/<versão>}). */
    public static final String VERSION = SdkVersion.VERSION;

    private final String baseUrl;
    private final ApiClient api;
    private final PaymentLinksResource paymentLinks;
    private final ChargesResource charges;
    private final OrdersResource orders;
    private final SalesResource sales;
    private final ReceivablesResource receivables;
    private final SimulatorResource simulator;
    private final AuthResource auth;

    private ParceleCart(Builder builder) {
        this.baseUrl = builder.resolvedBaseUrl();
        this.api = new ApiClient(baseUrl, builder.clientId, builder.clientSecret, builder.timeout,
                builder.maxRetries, builder.sleeper, builder.clock);
        this.paymentLinks = new PaymentLinksResource(api);
        this.charges = new ChargesResource(api);
        this.orders = new OrdersResource(api);
        this.sales = new SalesResource(api);
        this.receivables = new ReceivablesResource(api);
        this.simulator = new SimulatorResource(api);
        this.auth = new AuthResource(api);
    }

    /**
     * Começa a configurar um cliente.
     *
     * @return um builder vazio
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Links de pagamento.
     *
     * @return o recurso {@code paymentLinks}
     */
    public PaymentLinksResource paymentLinks() {
        return paymentLinks;
    }

    /**
     * Cobranças avulsas: boleto ou Bolepix, Pix QR Code e cartão de crédito.
     *
     * @return o recurso {@code charges}
     */
    public ChargesResource charges() {
        return charges;
    }

    /**
     * Pedidos.
     *
     * @return o recurso {@code orders}
     */
    public OrdersResource orders() {
        return orders;
    }

    /**
     * Vendas.
     *
     * @return o recurso {@code sales}
     */
    public SalesResource sales() {
        return sales;
    }

    /**
     * Recebíveis.
     *
     * @return o recurso {@code receivables}
     */
    public ReceivablesResource receivables() {
        return receivables;
    }

    /**
     * Simulador de taxas.
     *
     * @return o recurso {@code simulator}
     */
    public SimulatorResource simulator() {
        return simulator;
    }

    /**
     * Autenticação, para quem quiser controlar o token.
     *
     * @return o recurso {@code auth}
     */
    public AuthResource auth() {
        return auth;
    }

    /**
     * URL base usada pelo cliente.
     *
     * @return a URL base, sem barra no final
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /** Acesso dos testes ao cliente HTTP interno. */
    ApiClient api() {
        return api;
    }

    /**
     * Representação em texto, só com a URL base (nunca credenciais ou token).
     *
     * @return o texto do cliente
     */
    @Override
    public String toString() {
        return "ParceleCart{baseUrl=" + baseUrl + "}";
    }

    /**
     * Configuração do {@link ParceleCart}. {@code clientId} e {@code clientSecret} são
     * obrigatórios, assim como {@code environment} (a não ser que {@code baseUrl} seja informado,
     * porque ele substitui o ambiente); o resto tem padrão.
     */
    public static final class Builder {
        private String clientId;
        private String clientSecret;
        private Environment environment;
        private String baseUrl;
        private Duration timeout = DEFAULT_TIMEOUT;
        private int maxRetries = DEFAULT_MAX_RETRIES;
        private Sleeper sleeper = Sleeper.REAL;
        private Clock clock = Clock.systemUTC();

        private Builder() {
        }

        /**
         * Credencial do integrador. Obrigatório.
         *
         * @param clientId o {@code clientId} gerado no portal
         * @return este builder
         */
        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        /**
         * Segredo do integrador. Obrigatório. Nunca aparece em log, erro ou {@code toString}.
         *
         * @param clientSecret o {@code clientSecret} gerado no portal
         * @return este builder
         */
        public Builder clientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        /**
         * Ambiente da API. Obrigatório, a não ser que {@link #baseUrl(String)} seja informado.
         *
         * @param environment {@link Environment#SANDBOX} ou {@link Environment#PRODUCTION}
         * @return este builder
         */
        public Builder environment(Environment environment) {
            this.environment = environment;
            return this;
        }

        /**
         * URL base que substitui a do {@code environment} (testes, homologação interna).
         * Opcional; quando informada, o {@code environment} deixa de ser obrigatório.
         *
         * @param baseUrl URL {@code http} ou {@code https} completa, por exemplo
         *     {@code http://localhost:8080}
         * @return este builder
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Tempo máximo de cada requisição (conexão e resposta). Padrão: 30 s.
         *
         * @param timeout duração maior que zero
         * @return este builder
         * @throws IllegalArgumentException se for nulo, zero ou negativo
         */
        public Builder timeout(Duration timeout) {
            if (timeout == null || timeout.isZero() || timeout.isNegative()) {
                throw new IllegalArgumentException("timeout deve ser maior que zero.");
            }
            this.timeout = timeout;
            return this;
        }

        /**
         * Quantas vezes repetir um {@code GET} em erro de rede, 429, 502, 503 ou 504. Padrão: 2.
         * {@code POST} nunca é repetido.
         *
         * @param maxRetries zero ou mais
         * @return este builder
         * @throws IllegalArgumentException se for negativo
         */
        public Builder maxRetries(int maxRetries) {
            if (maxRetries < 0) {
                throw new IllegalArgumentException("maxRetries deve ser um inteiro maior ou igual a zero.");
            }
            this.maxRetries = maxRetries;
            return this;
        }

        /** Só para testes: troca a espera entre retentativas. */
        Builder sleeper(Sleeper sleeper) {
            this.sleeper = Objects.requireNonNull(sleeper);
            return this;
        }

        /** Só para testes: troca o relógio usado para a validade do token. */
        Builder clock(Clock clock) {
            this.clock = Objects.requireNonNull(clock);
            return this;
        }

        /**
         * Cria o cliente. Não chama a API: o login acontece na primeira chamada.
         *
         * @return o cliente configurado
         * @throws IllegalStateException se faltar {@code clientId}, {@code clientSecret} ou
         *     {@code environment} (sem {@code baseUrl})
         * @throws IllegalArgumentException se o {@code baseUrl} não for uma URL http ou https
         */
        public ParceleCart build() {
            if (isBlank(clientId)) {
                throw new IllegalStateException("Informe o clientId.");
            }
            if (isBlank(clientSecret)) {
                throw new IllegalStateException("Informe o clientSecret.");
            }
            if (baseUrl == null && environment == null) {
                throw new IllegalStateException(
                        "Informe o environment: Environment.SANDBOX ou Environment.PRODUCTION.");
            }
            resolvedBaseUrl();
            return new ParceleCart(this);
        }

        String resolvedBaseUrl() {
            if (baseUrl == null) {
                return environment.getBaseUrl();
            }
            String trimmed = baseUrl.trim();
            while (trimmed.endsWith("/")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }
            URI uri;
            try {
                uri = URI.create(trimmed);
            } catch (IllegalArgumentException e) {
                // Sem ecoar o valor: a URL poderia ter usuário e senha.
                throw new IllegalArgumentException("baseUrl deve começar com http:// ou https://.");
            }
            String scheme = uri.getScheme();
            boolean httpScheme = "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
            if (!httpScheme || uri.getHost() == null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
                throw new IllegalArgumentException("baseUrl deve começar com http:// ou https://.");
            }
            if (uri.getRawUserInfo() != null) {
                throw new IllegalArgumentException("baseUrl não pode conter usuário ou senha.");
            }
            return trimmed;
        }

        private static boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }
    }
}

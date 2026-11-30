package br.com.parcelecart.sdk.scenarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import br.com.parcelecart.sdk.Environment;
import br.com.parcelecart.sdk.ParceleCart;
import br.com.parcelecart.sdk.PaymentLinkListParams;
import br.com.parcelecart.sdk.SaleListParams;
import br.com.parcelecart.sdk.exception.AuthenticationException;
import br.com.parcelecart.sdk.exception.BadRequestException;
import br.com.parcelecart.sdk.exception.NotFoundException;
import br.com.parcelecart.sdk.exception.ParceleCartException;
import br.com.parcelecart.sdk.model.AuthLoginRequest;
import br.com.parcelecart.sdk.model.AuthLoginResponse;
import br.com.parcelecart.sdk.model.BolepixResult;
import br.com.parcelecart.sdk.model.BoletoPixRequest;
import br.com.parcelecart.sdk.model.BoletoPixRequestPayment;
import br.com.parcelecart.sdk.model.CardInfo;
import br.com.parcelecart.sdk.model.CreditCardChargeRequest;
import br.com.parcelecart.sdk.model.CreditCardChargeRequestPayment;
import br.com.parcelecart.sdk.model.CreditCardChargeRequestPaymentLink;
import br.com.parcelecart.sdk.model.CreditCardChargeResult;
import br.com.parcelecart.sdk.model.Customer;
import br.com.parcelecart.sdk.model.DateType;
import br.com.parcelecart.sdk.model.FeeSimulationRequest;
import br.com.parcelecart.sdk.model.FeeSimulationResult;
import br.com.parcelecart.sdk.model.LinkMethod;
import br.com.parcelecart.sdk.model.MessageResponse;
import br.com.parcelecart.sdk.model.OrderInput;
import br.com.parcelecart.sdk.model.OrderOrientation;
import br.com.parcelecart.sdk.model.OrderUpsertRequest;
import br.com.parcelecart.sdk.model.PaymentLink;
import br.com.parcelecart.sdk.model.PaymentLinkDetail;
import br.com.parcelecart.sdk.model.PaymentLinkListResponse;
import br.com.parcelecart.sdk.model.PaymentLinkListResponseEdge;
import br.com.parcelecart.sdk.model.PaymentLinkRequest;
import br.com.parcelecart.sdk.model.PaymentLinkStatus;
import br.com.parcelecart.sdk.model.PixQrCodeRequest;
import br.com.parcelecart.sdk.model.PixQrCodeRequestPaymentLink;
import br.com.parcelecart.sdk.model.PixQrCodeResult;
import br.com.parcelecart.sdk.model.ReceiptPdf;
import br.com.parcelecart.sdk.model.ReceivableDaily;
import br.com.parcelecart.sdk.model.ReceivableMonthlyItem;
import br.com.parcelecart.sdk.model.SaleDetail;
import br.com.parcelecart.sdk.model.SaleListResponse;
import br.com.parcelecart.sdk.model.TypeAllocated;
import br.com.parcelecart.sdk.model.TypeOut;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Cenários contra a API de verdade (sandbox ou release-v2). Catálogo e regras em
 * {@code scenarios/README.md}; referência em {@code node/scenarios/api.e2e.ts}.
 *
 * <p>Rodar: {@code ./mvnw -Pe2e verify} com as variáveis {@code PARCELECART_*}. Sem elas, todos os
 * cenários aparecem como pulados e nada é chamado.
 */
@DisplayName("Cenários contra a API")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiScenariosIT {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final Pattern HTTP_URL = Pattern.compile("^https?://.*");

    // ------------------------------------------------------------ configuração

    private final String clientId = env("PARCELECART_CLIENT_ID");
    private final String clientSecret = env("PARCELECART_CLIENT_SECRET");
    private final String environmentName = env("PARCELECART_ENVIRONMENT");
    private final String baseUrl = env("PARCELECART_BASE_URL");

    private final boolean configured = !clientId.isEmpty() && !clientSecret.isEmpty()
            && (!baseUrl.isEmpty() || !environmentName.isEmpty());
    private final boolean production = ScenarioSafety.isProduction(environmentName, baseUrl);
    private final boolean productionBlocked = production && !"1".equals(env("PARCELECART_E2E_ALLOW_PRODUCTION"));

    /** Cenários que podem rodar no ambiente escolhido. */
    private final boolean enabled = configured && !productionBlocked;
    /** Cenários que geram cobrança no banco ou no cartão: nunca em produção. */
    private final boolean outsideProduction = enabled && !production;
    private final boolean cardEnabled = outsideProduction && "1".equals(env("PARCELECART_E2E_CARD"));
    private final boolean bolepixEnabled = outsideProduction && "1".equals(env("PARCELECART_E2E_BOLEPIX"));

    // "Hoje" e "amanhã" no fuso de São Paulo, no formato AAAA-MM-DD.
    private final LocalDate todayDate = LocalDate.now(SAO_PAULO);
    private final String today = todayDate.toString();
    private final String tomorrow = todayDate.plusDays(1).toString();
    private final String weekAgo = todayDate.minusDays(7).toString();
    private final String year = String.format("%04d", todayDate.getYear());
    private final String month = String.format("%02d", todayDate.getMonthValue());
    private final String day = String.format("%02d", todayDate.getDayOfMonth());

    /** Prefixo dos pedidos desta rodada, para achar no banco (hora em UTC, como no Node). */
    private final String runTag = "SDK-E2E-JAVA-"
            + ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

    /** Links criados nesta rodada; os que ainda estiverem abertos são cancelados no fim. */
    private final Set<String> openLinks = new LinkedHashSet<>();

    private ParceleCart parcelecart;
    private String linkId;
    private String saleId;
    private String paidCardLinkId;

    @BeforeAll
    void setUp() {
        if (!configured) {
            System.err.println("[cenários] Pulados: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e "
                    + "PARCELECART_ENVIRONMENT (ou PARCELECART_BASE_URL).");
            return;
        }
        if (productionBlocked) {
            System.err.println("[cenários] Produção recusada. Para rodar os cenários seguros em produção: "
                    + "PARCELECART_E2E_ALLOW_PRODUCTION=1.");
            return;
        }
        parcelecart = client(clientSecret);
        System.err.println("[cenários] Rodando contra " + parcelecart.getBaseUrl() + " (pedidos com prefixo " + runTag + ")");
    }

    @AfterAll
    void cancelOpenLinks() {
        for (String id : openLinks) {
            try {
                parcelecart.paymentLinks().cancel(id);
            } catch (ParceleCartException e) {
                System.err.println("[cenários] Não consegui cancelar o link " + id + ": " + e.getMessage());
            }
        }
    }

    // ----------------------------------------------------------------- cenários

    @Test
    @Order(1)
    @DisplayName("E01 login válido")
    void e01ValidLogin() {
        requireEnabled();
        AuthLoginResponse login = parcelecart.auth().login(
                new AuthLoginRequest().clientId(clientId).clientSecret(clientSecret));
        assertNotNull(login.getToken());
        assertEquals(3, login.getToken().split("\\.", -1).length);
    }

    @Test
    @Order(2)
    @DisplayName("E02 login inválido")
    void e02InvalidLogin() {
        requireEnabled();
        ParceleCart wrong = client("segredo-invalido-cenario-e02");
        AuthenticationException error = assertThrows(AuthenticationException.class, () -> wrong.sales().list(
                SaleListParams.builder().startDate(today).endDate(today).startTime("00:00:00").endTime("23:59:59")
                        .build()));
        assertEquals(401, error.getStatus());
    }

    @Test
    @Order(3)
    @DisplayName("E03 simulador de taxas")
    void e03FeeSimulator() {
        requireEnabled();
        FeeSimulationResult fees = parcelecart.simulator().consultPaymentFees(
                new FeeSimulationRequest().value(10000).typeOut(TypeOut.CENTS));
        assertTrue(fees.getCREDIT_CARD() != null && fees.getCREDIT_CARD().size() >= 1);
        assertNotNull(fees.getDEBIT());
        assertNotNull(fees.getPIX());
    }

    @Test
    @Order(4)
    @DisplayName("E04 criar link")
    void e04CreateLink() {
        requireEnabled();
        PaymentLink link = parcelecart.paymentLinks().create(new PaymentLinkRequest()
                .valueLiquid(new BigDecimal("100"))
                .expirationDate(tomorrow)
                .orders(List.of(new OrderInput().orderIds(List.of(runTag + "-E04")).description("Cenário E04 do SDK")))
                .availableLinkMethods(List.of(LinkMethod.PIX_QR_CODE, LinkMethod.CARD)));
        if (link.getId() != null) {
            openLinks.add(link.getId());
        }
        assertFalse(isBlank(link.getId()));
        assertTrue(HTTP_URL.matcher(String.valueOf(link.getPaymentUrl())).matches());
        assertEquals(PaymentLinkStatus.PENDENTE, link.getStatus());
        linkId = link.getId();
    }

    @Test
    @Order(5)
    @DisplayName("E05 consultar link")
    void e05GetLink() {
        requireEnabled();
        requireLink();
        PaymentLinkDetail detail = parcelecart.paymentLinks().get(linkId);
        assertEquals(linkId, detail.getId());
        assertEquals(PaymentLinkStatus.PENDENTE, detail.getStatus());
        assertTrue(orderIds(detail.getOrders()).contains(runTag + "-E04"));
    }

    @Test
    @Order(6)
    @DisplayName("E06 listar links")
    void e06ListLinks() {
        requireEnabled();
        requireLink();
        PaymentLinkListResponse page = parcelecart.paymentLinks().list(PaymentLinkListParams.builder()
                .dateType(DateType.CREATION)
                .startDate(today)
                .endDate(today)
                .startTime("00:00:00")
                .endTime("23:59:59")
                .orderField(PaymentLinkListParams.OrderField.CREATED_AT)
                .orderOrientation(OrderOrientation.DESC)
                .limit(50)
                .build());
        assertNotNull(page.getPageInfo());
        List<String> ids = page.getEdges() == null ? List.of() : page.getEdges().stream()
                .map(PaymentLinkListResponseEdge::getNode).filter(Objects::nonNull)
                .map(node -> node.getId()).collect(Collectors.toList());
        assertTrue(ids.contains(linkId));
    }

    @Test
    @Order(7)
    @DisplayName("E07 associar pedido")
    void e07UpsertOrder() {
        requireEnabled();
        requireLink();
        parcelecart.orders().upsert(new OrderUpsertRequest()
                .idTypeAllocated(linkId)
                .typeAllocated(TypeAllocated.PAYMENTS)
                .orders(List.of(new OrderInput().orderIds(List.of(runTag + "-E07")).description("Cenário E07 do SDK"))));
        PaymentLinkDetail detail = parcelecart.paymentLinks().get(linkId);
        assertTrue(orderIds(detail.getOrders()).contains(runTag + "-E07"));
    }

    @Test
    @Order(8)
    @DisplayName("E08 cancelar link")
    void e08CancelLink() {
        requireEnabled();
        requireLink();
        MessageResponse result = parcelecart.paymentLinks().cancel(linkId);
        assertFalse(isBlank(result.getMessage()));
        openLinks.remove(linkId);
        PaymentLinkDetail detail = parcelecart.paymentLinks().get(linkId);
        assertEquals(PaymentLinkStatus.CANCELADO, detail.getStatus());
    }

    @Test
    @Order(9)
    @DisplayName("E09 link inexistente")
    void e09MissingLink() {
        requireEnabled();
        NotFoundException error = assertThrows(NotFoundException.class,
                () -> parcelecart.paymentLinks().get("00000000-0000-4000-8000-000000000000"));
        assertEquals(404, error.getStatus());
    }

    @Test
    @Order(10)
    @DisplayName("E10 dados inválidos")
    void e10InvalidData() {
        requireEnabled();
        PaymentLinkRequest invalid = new PaymentLinkRequest().valueLiquid(new BigDecimal("100"))
                .expirationDate("data-invalida");
        ParceleCartException error = assertThrows(ParceleCartException.class,
                () -> parcelecart.paymentLinks().create(invalid));
        assertInstanceOf(BadRequestException.class, error);
        assertTrue(error.getMessages().size() >= 1);
    }

    @Test
    @Order(11)
    @DisplayName("E11 Pix QR Code")
    void e11PixQrCode() {
        requireOutsideProduction();
        PixQrCodeResult pix = parcelecart.charges().generatePixQrCode(new PixQrCodeRequest()
                .paymentLink(new PixQrCodeRequestPaymentLink()
                        .expirationDate(tomorrow)
                        .valueLiquid(100)
                        .orders(List.of(new OrderInput().orderIds(List.of(runTag + "-E11"))))));
        if (pix.getIdPaymentLink() != null) {
            openLinks.add(pix.getIdPaymentLink());
        }
        assertFalse(isBlank(pix.getIdPaymentLink()));
        assertNotNull(pix.getPixQrCode());
        assertFalse(isBlank(pix.getPixQrCode().getEmv()));
    }

    @Test
    @Order(12)
    @DisplayName("E12 listar vendas")
    void e12ListSales() {
        requireEnabled();
        SaleListResponse page = parcelecart.sales().list(SaleListParams.builder()
                .startDate(weekAgo)
                .endDate(today)
                .startTime("00:00:00")
                .endTime("23:59:59")
                .limit(5)
                .build());
        assertNotNull(page.getPageInfo());
        if (page.getEdges() != null && !page.getEdges().isEmpty() && page.getEdges().get(0).getNode() != null) {
            saleId = page.getEdges().get(0).getNode().getId();
        }
    }

    @Test
    @Order(13)
    @DisplayName("E13 consultar venda")
    void e13GetSale() {
        requireEnabled();
        assumeTrue(saleId != null, "Pulado: o E12 não trouxe vendas.");
        SaleDetail sale = parcelecart.sales().get(saleId);
        assertEquals(saleId, sale.getId());
    }

    @Test
    @Order(14)
    @DisplayName("E14 recebíveis do mês")
    void e14MonthlyReceivables() {
        requireEnabled();
        List<ReceivableMonthlyItem> days = parcelecart.receivables().getMonthly(year, month);
        assertNotNull(days);
    }

    @Test
    @Order(15)
    @DisplayName("E15 recebíveis do dia")
    void e15DailyReceivables() {
        requireEnabled();
        ReceivableDaily receivables = parcelecart.receivables().getDaily(year, month, day);
        assertNotNull(receivables);
    }

    @Test
    @Order(16)
    @DisplayName("E16 cobrança no cartão")
    void e16CreditCardCharge() {
        assumeTrue(cardEnabled, "Pulado: o E16 só roda fora de produção e com PARCELECART_E2E_CARD=1.");
        CreditCardChargeRequest request = new CreditCardChargeRequest()
                .customer(testCustomer())
                .payment(new CreditCardChargeRequestPayment()
                        .paymentMethod(CreditCardChargeRequestPayment.PaymentMethod.CREDIT_CARD)
                        .installment(1))
                .cardInfo(new CardInfo()
                        .number(env("PARCELECART_E2E_CARD_NUMBER"))
                        .holderName(envOr("PARCELECART_E2E_CARD_HOLDER", "CLIENTE TESTE"))
                        .month(Integer.valueOf(envOr("PARCELECART_E2E_CARD_MONTH", "12")))
                        .year(Integer.valueOf(envOr("PARCELECART_E2E_CARD_YEAR",
                                String.valueOf(LocalDate.now(SAO_PAULO).getYear() + 2))))
                        .cvv(env("PARCELECART_E2E_CARD_CVV")))
                .paymentLink(new CreditCardChargeRequestPaymentLink()
                        .valueBrute(100)
                        .orders(List.of(new OrderInput().orderIds(List.of(runTag + "-E16"))))
                        .expirationDate(tomorrow));
        CreditCardChargeResult result = parcelecart.charges().payWithCreditCard(request);
        assertFalse(isBlank(result.getIdPaymentLink()));
        Collection<CreditCardChargeResult.Status> known = EnumSet.of(CreditCardChargeResult.Status.PENDENTE,
                CreditCardChargeResult.Status.PROCESSANDO, CreditCardChargeResult.Status.PAGO,
                CreditCardChargeResult.Status.CANCELADO, CreditCardChargeResult.Status.ESTORNADO);
        if (result.getStatus() == CreditCardChargeResult.Status.PAGO) {
            paidCardLinkId = result.getIdPaymentLink();
        } else if (result.getIdPaymentLink() != null) {
            openLinks.add(result.getIdPaymentLink());
        }
        assertTrue(known.contains(result.getStatus()), "status inesperado: " + result.getStatus());
    }

    @Test
    @Order(17)
    @DisplayName("E17 comprovante")
    void e17Receipt() {
        assumeTrue(cardEnabled, "Pulado: o E17 só roda fora de produção e com PARCELECART_E2E_CARD=1.");
        assumeTrue(paidCardLinkId != null, "Pulado: o E16 não terminou com a cobrança paga.");
        ReceiptPdf receipt = parcelecart.paymentLinks().getReceiptPdf(paidCardLinkId);
        assertTrue(HTTP_URL.matcher(String.valueOf(receipt.getUrlPdf())).matches());
    }

    @Test
    @Order(18)
    @DisplayName("E18 Bolepix")
    void e18Bolepix() {
        assumeTrue(bolepixEnabled, "Pulado: o E18 só roda fora de produção e com PARCELECART_E2E_BOLEPIX=1.");
        BolepixResult result = parcelecart.charges().createBoletoPix(new BoletoPixRequest()
                .customer(testCustomer())
                .payment(new BoletoPixRequestPayment()
                        .dueDate(tomorrow)
                        .valueLiquid(500)
                        .orders(List.of(new OrderInput().orderIds(List.of(runTag + "-E18"))))
                        .showPixOnPDF(true)
                        .showDocument(true)
                        .showImagesBase64(false)));
        String id = result.getPaymentLink() == null ? null : result.getPaymentLink().getPaymentLinkId();
        if (id != null) {
            openLinks.add(id);
        }
        assertFalse(isBlank(id));
    }

    // ------------------------------------------------------------- utilidades

    private ParceleCart client(String secret) {
        ParceleCart.Builder builder = ParceleCart.builder().clientId(clientId).clientSecret(secret);
        if (!baseUrl.isEmpty()) {
            builder.baseUrl(baseUrl);
        } else if ("sandbox".equals(environmentName)) {
            builder.environment(Environment.SANDBOX);
        } else if ("production".equals(environmentName)) {
            builder.environment(Environment.PRODUCTION);
        } else {
            throw new IllegalStateException("PARCELECART_ENVIRONMENT deve ser 'sandbox' ou 'production'.");
        }
        return builder.build();
    }

    private void requireEnabled() {
        assumeTrue(enabled, configured
                ? "Pulado: produção recusada (PARCELECART_E2E_ALLOW_PRODUCTION=1 libera os cenários seguros)."
                : "Pulado: defina PARCELECART_CLIENT_ID, PARCELECART_CLIENT_SECRET e PARCELECART_ENVIRONMENT.");
    }

    private void requireOutsideProduction() {
        requireEnabled();
        assumeTrue(outsideProduction, "Pulado: este cenário nunca roda em produção.");
    }

    private void requireLink() {
        assumeTrue(linkId != null, "Pulado: o E04 não criou o link.");
    }

    private Customer testCustomer() {
        return new Customer().name("Cliente Teste SDK").email("sdk-e2e@example.com")
                .document(env("PARCELECART_E2E_DOCUMENT"));
    }

    private static List<String> orderIds(List<OrderInput> orders) {
        if (orders == null) {
            return List.of();
        }
        return orders.stream().filter(Objects::nonNull).map(OrderInput::getOrderIds).filter(Objects::nonNull)
                .flatMap(List::stream).collect(Collectors.toList());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String env(String name) {
        String value = System.getenv(name);
        return value == null ? "" : value.trim();
    }

    private static String envOr(String name, String fallback) {
        String value = env(name);
        return value.isEmpty() ? fallback : value;
    }
}

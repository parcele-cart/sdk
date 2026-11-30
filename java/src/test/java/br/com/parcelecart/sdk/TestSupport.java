package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.CardInfo;
import br.com.parcelecart.sdk.model.CreditCardChargeRequest;
import br.com.parcelecart.sdk.model.CreditCardChargeRequestPayment;
import br.com.parcelecart.sdk.model.CreditCardChargeRequestPaymentLink;
import br.com.parcelecart.sdk.model.Customer;
import br.com.parcelecart.sdk.model.OrderInput;
import br.com.parcelecart.sdk.model.PaymentLinkRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Utilidades comuns dos testes. */
final class TestSupport {

    static final String CLIENT_ID = "cliente-teste";
    static final String SECRET = "segredo-de-teste-123";
    static final String CARD_NUMBER = "4111111111111111";
    static final String CVV = "7391";

    static final ObjectMapper MAPPER = new ObjectMapper();

    static final String TOKEN = token("auth-login");
    static final String RENEWED_TOKEN = token("auth-login-renewed");

    private TestSupport() {
    }

    /** Cliente apontando para a API falsa, com esperas registradas em vez de dormir. */
    static ParceleCart.Builder builder(FakeApi api, List<Duration> sleeps) {
        return ParceleCart.builder()
                .clientId(CLIENT_ID)
                .clientSecret(SECRET)
                .environment(Environment.SANDBOX)
                .baseUrl(api.baseUrl())
                .sleeper(sleeps::add);
    }

    static ParceleCart client(FakeApi api) {
        return builder(api, new CopyOnWriteArrayList<>()).build();
    }

    static JsonNode json(String text) {
        try {
            return MAPPER.readTree(text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String token(String fixture) {
        return json(FakeApi.fixtureText(fixture)).get("token").asText();
    }

    static PaymentLinkRequest paymentLinkRequest() {
        return new PaymentLinkRequest()
                .valueLiquid(new BigDecimal("15075"))
                .expirationDate("2026-12-31")
                .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-123")).type("ORDER")));
    }

    static CreditCardChargeRequest cardRequest() {
        return new CreditCardChargeRequest()
                .customer(new Customer().name("Cliente Teste").email("cliente@exemplo.com").document("00000000000"))
                .payment(new CreditCardChargeRequestPayment()
                        .paymentMethod(CreditCardChargeRequestPayment.PaymentMethod.CREDIT_CARD)
                        .installment(1))
                .cardInfo(new CardInfo().number(CARD_NUMBER).holderName("CLIENTE TESTE").month(12).year(2030).cvv(CVV))
                .paymentLink(new CreditCardChargeRequestPaymentLink()
                        .valueBrute(10000)
                        .orders(List.of(new OrderInput().orderIds(List.of("PEDIDO-1"))))
                        .expirationDate("2026-12-31"));
    }
}

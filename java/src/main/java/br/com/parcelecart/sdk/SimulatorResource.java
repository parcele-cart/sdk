package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.FeeSimulationRequest;
import br.com.parcelecart.sdk.model.FeeSimulationResult;
import java.util.Objects;

/**
 * Simulador de taxas.
 *
 * <p>Obtido por {@link ParceleCart#simulator()}.
 */
public class SimulatorResource {

    private final ApiClient api;

    SimulatorResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Simula as taxas de pagamento ({@code POST /v1/simulator/consult-payment-fees}).
     *
     * @param request valor em centavos e formato da resposta ({@code typeOut})
     * @return as condições de crédito (por parcela), débito e Pix
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public FeeSimulationResult consultPaymentFees(FeeSimulationRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.post("/v1/simulator/consult-payment-fees", request, api.type(FeeSimulationResult.class));
    }
}

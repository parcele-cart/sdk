package br.com.parcelecart.sdk;

import br.com.parcelecart.sdk.model.BolepixResult;
import br.com.parcelecart.sdk.model.BoletoPixRequest;
import br.com.parcelecart.sdk.model.CreditCardChargeRequest;
import br.com.parcelecart.sdk.model.CreditCardChargeResult;
import br.com.parcelecart.sdk.model.PixQrCodeRequest;
import br.com.parcelecart.sdk.model.PixQrCodeResult;
import java.util.Objects;

/**
 * Cobranças avulsas: boleto ou Bolepix, Pix QR Code e cartão de crédito.
 *
 * <p>Obtido por {@link ParceleCart#charges()}. Estas chamadas são {@code POST} e nunca são
 * repetidas pelo SDK em falha de rede ou 5xx, para não cobrar duas vezes. O resultado de negócio
 * (cobrança recusada, {@code errors} do Pix) volta no objeto de resposta, não como exceção.
 */
public class ChargesResource {

    private final ApiClient api;

    ChargesResource(ApiClient api) {
        this.api = api;
    }

    /**
     * Gera um boleto bancário ou Bolepix ({@code POST /v1/payment-link/add-payment-boleto-pix}).
     *
     * @param request pagador e dados do boleto (valor em centavos)
     * @return o link, o boleto e o Pix gerados
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public BolepixResult createBoletoPix(BoletoPixRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.post("/v1/payment-link/add-payment-boleto-pix", request, api.type(BolepixResult.class));
    }

    /**
     * Gera um Pix QR Code ({@code POST /v1/payment/pix-qrcode/generate}).
     *
     * @param request valor em centavos, vencimento e pedidos
     * @return o código copia e cola e a imagem do QR Code
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public PixQrCodeResult generatePixQrCode(PixQrCodeRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.post("/v1/payment/pix-qrcode/generate", request, api.type(PixQrCodeResult.class));
    }

    /**
     * Cobra no cartão de crédito ({@code POST /v1/payment/credit-card/pay}).
     *
     * <p><strong>Só chame do seu servidor.</strong> A requisição leva os dados do cartão; nunca
     * use o SDK no navegador ou no app. O SDK não coloca esses dados em erros nem em
     * {@code toString}.
     *
     * @param request pagador, cartão, parcelas e valor bruto em centavos
     * @return o status da cobrança (aprovada ou recusada vem aqui, não como exceção)
     * @throws br.com.parcelecart.sdk.exception.ParceleCartException se a API responder com erro
     */
    public CreditCardChargeResult payWithCreditCard(CreditCardChargeRequest request) {
        Objects.requireNonNull(request, "request é obrigatório");
        return api.post("/v1/payment/credit-card/pay", request, api.type(CreditCardChargeResult.class));
    }
}

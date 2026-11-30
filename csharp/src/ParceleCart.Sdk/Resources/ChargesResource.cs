using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>
    /// Cobranças: cartão de crédito, Pix QR Code e Bolepix.
    /// <para>
    /// O resultado de negócio (aprovado, recusado, <c>Errors</c>) vem no corpo da resposta e é
    /// devolvido, não lançado. Exceção só para resposta HTTP fora de 2xx.
    /// </para>
    /// </summary>
    public sealed class ChargesResource
    {
        private readonly Requester _http;

        internal ChargesResource(Requester http)
        {
            _http = http;
        }

        /// <summary>Gera um Bolepix (boleto com Pix) para um link (<c>POST /v1/payment-link/add-payment-boleto-pix</c>).</summary>
        /// <param name="request">Pagador e dados do boleto (<c>ValueLiquid</c> em centavos, mínimo R$ 5,00).</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O link, o boleto e o Pix gerados.</returns>
        public Task<BolepixResult> CreateBoletoPixAsync(BoletoPixRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<BolepixResult>(RequestSpec.Post("/v1/payment-link/add-payment-boleto-pix", request), cancellationToken);
        }

        /// <summary>
        /// Gera um Bolepix (boleto com Pix) para um link (<c>POST /v1/payment-link/add-payment-boleto-pix</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Pagador e dados do boleto (<c>ValueLiquid</c> em centavos, mínimo R$ 5,00).</param>
        /// <returns>O link, o boleto e o Pix gerados.</returns>
        public BolepixResult CreateBoletoPix(BoletoPixRequest request) => Sync.Run(() => CreateBoletoPixAsync(request));

        /// <summary>Cria o link e gera o Pix QR Code (<c>POST /v1/payment/pix-qrcode/generate</c>).</summary>
        /// <param name="request">Dados do link (<c>ValueLiquid</c> em centavos).</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O id do link e o código copia e cola (<c>PixQrCode.Emv</c>).</returns>
        public Task<PixQrCodeResult> GeneratePixQrCodeAsync(PixQrCodeRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<PixQrCodeResult>(RequestSpec.Post("/v1/payment/pix-qrcode/generate", request), cancellationToken);
        }

        /// <summary>
        /// Cria o link e gera o Pix QR Code (<c>POST /v1/payment/pix-qrcode/generate</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Dados do link (<c>ValueLiquid</c> em centavos).</param>
        /// <returns>O id do link e o código copia e cola (<c>PixQrCode.Emv</c>).</returns>
        public PixQrCodeResult GeneratePixQrCode(PixQrCodeRequest request) => Sync.Run(() => GeneratePixQrCodeAsync(request));

        /// <summary>
        /// Cria o link e cobra no cartão de crédito numa chamada só
        /// (<c>POST /v1/payment/credit-card/pay</c>). <c>ValueBrute</c> em centavos.
        /// <para>
        /// Recebe os dados do cartão: chame só do seu servidor. Esta chamada nunca é repetida
        /// automaticamente, para não cobrar duas vezes. Cartão recusado não é exceção: veja
        /// <c>Status</c> e <c>Message</c> do resultado.
        /// </para>
        /// </summary>
        /// <param name="request">Pagador, cartão, parcelas e link.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O id do link e o status da cobrança.</returns>
        public Task<CreditCardChargeResult> PayWithCreditCardAsync(CreditCardChargeRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<CreditCardChargeResult>(RequestSpec.Post("/v1/payment/credit-card/pay", request), cancellationToken);
        }

        /// <summary>
        /// Cria o link e cobra no cartão de crédito numa chamada só
        /// (<c>POST /v1/payment/credit-card/pay</c>). <c>ValueBrute</c> em centavos.
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// <para>
        /// Recebe os dados do cartão: chame só do seu servidor. Esta chamada nunca é repetida
        /// automaticamente, para não cobrar duas vezes. Cartão recusado não é exceção: veja
        /// <c>Status</c> e <c>Message</c> do resultado.
        /// </para>
        /// </summary>
        /// <param name="request">Pagador, cartão, parcelas e link.</param>
        /// <returns>O id do link e o status da cobrança.</returns>
        public CreditCardChargeResult PayWithCreditCard(CreditCardChargeRequest request) => Sync.Run(() => PayWithCreditCardAsync(request));
    }
}

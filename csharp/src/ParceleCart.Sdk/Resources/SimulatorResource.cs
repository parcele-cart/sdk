using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>Simulador de taxas.</summary>
    public sealed class SimulatorResource
    {
        private readonly Requester _http;

        internal SimulatorResource(Requester http)
        {
            _http = http;
        }

        /// <summary>
        /// Simula as condições de pagamento (crédito por parcela, débito e Pix) para um valor
        /// (<c>POST /v1/simulator/consult-payment-fees</c>).
        /// </summary>
        /// <param name="request">Valor em centavos e formato da resposta (<c>TypeOut</c>, obrigatório).</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>As condições de crédito, débito e Pix.</returns>
        public Task<FeeSimulationResult> ConsultPaymentFeesAsync(FeeSimulationRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<FeeSimulationResult>(RequestSpec.Post("/v1/simulator/consult-payment-fees", request), cancellationToken);
        }

        /// <summary>
        /// Simula as condições de pagamento (crédito por parcela, débito e Pix) para um valor
        /// (<c>POST /v1/simulator/consult-payment-fees</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Valor em centavos e formato da resposta (<c>TypeOut</c>, obrigatório).</param>
        /// <returns>As condições de crédito, débito e Pix.</returns>
        public FeeSimulationResult ConsultPaymentFees(FeeSimulationRequest request) => Sync.Run(() => ConsultPaymentFeesAsync(request));
    }
}

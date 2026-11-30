using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>Pedidos associados a links de pagamento ou vendas.</summary>
    public sealed class OrdersResource
    {
        private readonly Requester _http;

        internal OrdersResource(Requester http)
        {
            _http = http;
        }

        /// <summary>
        /// Adiciona ou atualiza pedidos de um link (<c>PAYMENTS</c>) ou de uma venda (<c>SALES</c>)
        /// (<c>POST /v1/order</c>). A API não devolve corpo.
        /// </summary>
        /// <param name="request">Alvo e pedidos.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Termina quando a API confirmar.</returns>
        public Task UpsertAsync(OrderUpsertRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return UpsertCoreAsync(request, cancellationToken);
        }

        private async Task UpsertCoreAsync(OrderUpsertRequest request, CancellationToken cancellationToken)
        {
            // O corpo da resposta (vazio) é ignorado.
            await _http.SendAsync(RequestSpec.Post("/v1/order", request), cancellationToken).ConfigureAwait(false);
        }

        /// <summary>
        /// Adiciona ou atualiza pedidos de um link (<c>PAYMENTS</c>) ou de uma venda (<c>SALES</c>)
        /// (<c>POST /v1/order</c>). A API não devolve corpo.
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Alvo e pedidos.</param>
        public void Upsert(OrderUpsertRequest request) => Sync.Run(() => UpsertAsync(request));
    }
}

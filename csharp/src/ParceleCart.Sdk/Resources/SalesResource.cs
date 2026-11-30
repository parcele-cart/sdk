using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>Vendas (cartão, Pix e boleto) do estabelecimento.</summary>
    public sealed class SalesResource
    {
        private readonly Requester _http;

        internal SalesResource(Requester http)
        {
            _http = http;
        }

        /// <summary>Lista as vendas de um período (<c>GET /v1/sale/list</c>).</summary>
        /// <param name="parameters">Filtros, com os nomes da documentação.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Uma página de vendas (<c>Edges</c>) e a paginação (<c>PageInfo</c>).</returns>
        public Task<SaleListResponse> ListAsync(ListSalesParams parameters, CancellationToken cancellationToken = default)
        {
            Require.Filters(parameters, nameof(parameters));
            var query = new QueryString();
            parameters.AddTo(query);
            return _http.RequestAsync<SaleListResponse>(RequestSpec.Get("/v1/sale/list", query), cancellationToken);
        }

        /// <summary>
        /// Lista as vendas de um período (<c>GET /v1/sale/list</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="parameters">Filtros, com os nomes da documentação.</param>
        /// <returns>Uma página de vendas (<c>Edges</c>) e a paginação (<c>PageInfo</c>).</returns>
        public SaleListResponse List(ListSalesParams parameters) => Sync.Run(() => ListAsync(parameters));

        /// <summary>Consulta uma venda (<c>GET /v1/sale/{id}</c>).</summary>
        /// <param name="id">Id da venda.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O detalhe da venda.</returns>
        public Task<SaleDetail> GetAsync(string id, CancellationToken cancellationToken = default)
        {
            var segment = PathSegment.Encode(id, "o id da venda", nameof(id));
            return _http.RequestAsync<SaleDetail>(RequestSpec.Get($"/v1/sale/{segment}"), cancellationToken);
        }

        /// <summary>
        /// Consulta uma venda (<c>GET /v1/sale/{id}</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="id">Id da venda.</param>
        /// <returns>O detalhe da venda.</returns>
        public SaleDetail Get(string id) => Sync.Run(() => GetAsync(id));
    }
}

using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>Links de pagamento.</summary>
    public sealed class PaymentLinksResource
    {
        private readonly Requester _http;

        internal PaymentLinksResource(Requester http)
        {
            _http = http;
        }

        /// <summary>Cria um link de pagamento (<c>POST /v1/payment-link</c>). <c>ValueLiquid</c> em centavos.</summary>
        /// <param name="request">Dados do link.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O link criado, com a <c>PaymentUrl</c> para enviar ao cliente.</returns>
        public Task<PaymentLink> CreateAsync(PaymentLinkRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<PaymentLink>(RequestSpec.Post("/v1/payment-link", request), cancellationToken);
        }

        /// <summary>
        /// Cria um link de pagamento (<c>POST /v1/payment-link</c>). <c>ValueLiquid</c> em centavos.
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Dados do link.</param>
        /// <returns>O link criado, com a <c>PaymentUrl</c> para enviar ao cliente.</returns>
        public PaymentLink Create(PaymentLinkRequest request) => Sync.Run(() => CreateAsync(request));

        /// <summary>Lista os links de pagamento de um período (<c>GET /v1/payment-link/list</c>).</summary>
        /// <param name="parameters">Filtros, com os nomes da documentação.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Uma página de links (<c>Edges</c>) e a paginação (<c>PageInfo</c>).</returns>
        public Task<PaymentLinkListResponse> ListAsync(ListPaymentLinksParams parameters, CancellationToken cancellationToken = default)
        {
            Require.Filters(parameters, nameof(parameters));
            var query = new QueryString();
            parameters.AddTo(query);
            return _http.RequestAsync<PaymentLinkListResponse>(RequestSpec.Get("/v1/payment-link/list", query), cancellationToken);
        }

        /// <summary>
        /// Lista os links de pagamento de um período (<c>GET /v1/payment-link/list</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="parameters">Filtros, com os nomes da documentação.</param>
        /// <returns>Uma página de links (<c>Edges</c>) e a paginação (<c>PageInfo</c>).</returns>
        public PaymentLinkListResponse List(ListPaymentLinksParams parameters) => Sync.Run(() => ListAsync(parameters));

        /// <summary>Consulta um link de pagamento, com pedidos e tentativas (<c>GET /v1/payment-link/{idLinkPayment}</c>).</summary>
        /// <param name="idLinkPayment">Id do link de pagamento.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O detalhe do link.</returns>
        public Task<PaymentLinkDetail> GetAsync(string idLinkPayment, CancellationToken cancellationToken = default)
        {
            var id = PathSegment.Encode(idLinkPayment, "o id do link de pagamento", nameof(idLinkPayment));
            return _http.RequestAsync<PaymentLinkDetail>(RequestSpec.Get($"/v1/payment-link/{id}"), cancellationToken);
        }

        /// <summary>
        /// Consulta um link de pagamento, com pedidos e tentativas (<c>GET /v1/payment-link/{idLinkPayment}</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="idLinkPayment">Id do link de pagamento.</param>
        /// <returns>O detalhe do link.</returns>
        public PaymentLinkDetail Get(string idLinkPayment) => Sync.Run(() => GetAsync(idLinkPayment));

        /// <summary>Comprovante do link pago (<c>GET /v1/payment-link/receipt-pdf/{idPaymentLink}</c>).</summary>
        /// <param name="idPaymentLink">Id do link de pagamento.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O comprovante, com a <c>UrlPdf</c> temporária.</returns>
        public Task<ReceiptPdf> GetReceiptPdfAsync(string idPaymentLink, CancellationToken cancellationToken = default)
        {
            var id = PathSegment.Encode(idPaymentLink, "o id do link de pagamento", nameof(idPaymentLink));
            return _http.RequestAsync<ReceiptPdf>(RequestSpec.Get($"/v1/payment-link/receipt-pdf/{id}"), cancellationToken);
        }

        /// <summary>
        /// Comprovante do link pago (<c>GET /v1/payment-link/receipt-pdf/{idPaymentLink}</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="idPaymentLink">Id do link de pagamento.</param>
        /// <returns>O comprovante, com a <c>UrlPdf</c> temporária.</returns>
        public ReceiptPdf GetReceiptPdf(string idPaymentLink) => Sync.Run(() => GetReceiptPdfAsync(idPaymentLink));

        /// <summary>Cancela um link de pagamento pendente (<c>POST /v1/payment-link/cancel/{id}</c>).</summary>
        /// <param name="id">Id do link de pagamento.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>A mensagem de retorno da API.</returns>
        public Task<MessageResponse> CancelAsync(string id, CancellationToken cancellationToken = default)
        {
            var segment = PathSegment.Encode(id, "o id do link de pagamento", nameof(id));
            return _http.RequestAsync<MessageResponse>(RequestSpec.Post($"/v1/payment-link/cancel/{segment}"), cancellationToken);
        }

        /// <summary>
        /// Cancela um link de pagamento pendente (<c>POST /v1/payment-link/cancel/{id}</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="id">Id do link de pagamento.</param>
        /// <returns>A mensagem de retorno da API.</returns>
        public MessageResponse Cancel(string id) => Sync.Run(() => CancelAsync(id));
    }
}

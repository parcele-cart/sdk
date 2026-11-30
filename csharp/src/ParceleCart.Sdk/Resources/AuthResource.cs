using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>
    /// Rotas de autenticação.
    /// <para>
    /// O cliente já faz o login e a renovação sozinho; use estes métodos só se quiser controlar
    /// o token por conta própria.
    /// </para>
    /// </summary>
    public sealed class AuthResource
    {
        private readonly Requester _http;

        internal AuthResource(Requester http)
        {
            _http = http;
        }

        /// <summary>Troca <c>ClientId</c> e <c>ClientSecret</c> por um token JWT (<c>POST /v1/auth/login</c>).</summary>
        /// <param name="request">Credenciais.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O token.</returns>
        public Task<AuthLoginResponse> LoginAsync(AuthLoginRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<AuthLoginResponse>(RequestSpec.Post("/v1/auth/login", request, authenticated: false), cancellationToken);
        }

        /// <summary>
        /// Troca <c>ClientId</c> e <c>ClientSecret</c> por um token JWT (<c>POST /v1/auth/login</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Credenciais.</param>
        /// <returns>O token.</returns>
        public AuthLoginResponse Login(AuthLoginRequest request) => Sync.Run(() => LoginAsync(request));

        /// <summary>Renova um token ainda válido (<c>POST /v1/auth/refresh-token</c>).</summary>
        /// <param name="request">Token atual.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>O token novo (ou o mesmo, se ainda estiver válido).</returns>
        public Task<RefreshTokenResponse> RefreshTokenAsync(RefreshTokenRequest request, CancellationToken cancellationToken = default)
        {
            Require.Body(request, nameof(request));
            return _http.RequestAsync<RefreshTokenResponse>(RequestSpec.Post("/v1/auth/refresh-token", request, authenticated: false), cancellationToken);
        }

        /// <summary>
        /// Renova um token ainda válido (<c>POST /v1/auth/refresh-token</c>).
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="request">Token atual.</param>
        /// <returns>O token novo (ou o mesmo, se ainda estiver válido).</returns>
        public RefreshTokenResponse RefreshToken(RefreshTokenRequest request) => Sync.Run(() => RefreshTokenAsync(request));
    }
}

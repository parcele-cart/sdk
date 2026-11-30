using System.Threading;
using System.Threading.Tasks;
using Newtonsoft.Json;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>
    /// Faz as chamadas autenticadas: pega o token, envia e, se a API responder 401,
    /// faz login de novo e repete uma única vez.
    /// </summary>
    internal sealed class Requester
    {
        private readonly Transport _transport;
        private readonly TokenManager _tokens;

        public Requester(Transport transport, TokenManager tokens)
        {
            _transport = transport;
            _tokens = tokens;
        }

        public async Task<T> RequestAsync<T>(RequestSpec spec, CancellationToken cancellationToken)
        {
            var response = await SendAsync(spec, cancellationToken).ConfigureAwait(false);
            return Parse<T>(response, spec);
        }

        public async Task<ApiResponse> SendAsync(RequestSpec spec, CancellationToken cancellationToken)
        {
            if (!spec.Authenticated) return await _transport.SendAsync(spec, null, cancellationToken).ConfigureAwait(false);

            var token = await _tokens.GetTokenAsync(cancellationToken).ConfigureAwait(false);
            try
            {
                return await _transport.SendAsync(spec, token, cancellationToken).ConfigureAwait(false);
            }
            catch (AuthenticationException)
            {
                // Token recusado: descarta, faz login de novo e repete uma única vez.
                // Se o login ou a repetição voltarem 401, o erro sobe (sem laço).
                _tokens.Invalidate(token);
                var renewed = await _tokens.GetTokenAsync(cancellationToken).ConfigureAwait(false);
                return await _transport.SendAsync(spec, renewed, cancellationToken).ConfigureAwait(false);
            }
        }

        /// <summary>
        /// Interpreta o corpo 2xx: vazio vira <c>null</c>; corpo que não é JSON (ou JSON em outro
        /// formato) vira <see cref="ParceleCartException"/>. Nas rotas de autenticação o corpo não
        /// vai para o erro, porque pode conter o token.
        /// </summary>
        internal static T Parse<T>(ApiResponse response, RequestSpec spec)
        {
            if (string.IsNullOrWhiteSpace(response.Body)) return default(T);
            try
            {
                return Json.Deserialize<T>(response.Body);
            }
            catch (JsonException ex)
            {
                var isJson = Transport.TryParse(response.Body) != null;
                var field = ex is JsonSerializationException s && !string.IsNullOrEmpty(s.Path) ? s.Path
                    : ex is JsonReaderException r && !string.IsNullOrEmpty(r.Path) ? r.Path
                    : null;
                var message = isJson
                    ? $"ParceleCart respondeu {response.Status} com um JSON em formato inesperado" + (field != null ? $" (campo '{field}')" : string.Empty)
                    : $"ParceleCart respondeu {response.Status} com um corpo que não é JSON";
                if (spec.Authenticated) throw new ParceleCartException(message, response.Status, null, null, response.Body, ex);
                throw new ParceleCartException(message, response.Status);
            }
        }
    }
}

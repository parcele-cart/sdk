using System;
using System.Net.Http;
using System.Threading;
using System.Threading.Tasks;

namespace ParceleCart.Sdk
{
    /// <summary>Ambiente da API.</summary>
    public enum ParceleCartEnvironment
    {
        /// <summary>Testes: <c>https://api-sandbox.parcelecart.com.br</c>.</summary>
        Sandbox = 1,

        /// <summary>Produção: <c>https://api.parcelecart.com.br</c>.</summary>
        Production = 2,
    }

    /// <summary>Opções do <see cref="ParceleCartClient"/>.</summary>
    public class ParceleCartOptions
    {
        /// <summary>Credencial do integrador. Obrigatório.</summary>
        public string ClientId { get; set; }

        /// <summary>
        /// Segredo do integrador. Obrigatório. Fica só em memória; nunca vai para log, erro
        /// ou <c>ToString()</c>.
        /// </summary>
        public string ClientSecret { get; set; }

        /// <summary>
        /// <see cref="ParceleCartEnvironment.Sandbox"/> ou <see cref="ParceleCartEnvironment.Production"/>.
        /// Obrigatório, a não ser que <see cref="BaseUrl"/> seja informado.
        /// </summary>
        public ParceleCartEnvironment? Environment { get; set; }

        /// <summary>Endereço da API, no lugar do <see cref="Environment"/> (testes, homologação interna).</summary>
        public string BaseUrl { get; set; }

        /// <summary>Tempo máximo de cada requisição. Padrão: 30 segundos.</summary>
        public TimeSpan Timeout { get; set; } = TimeSpan.FromSeconds(30);

        /// <summary>
        /// Quantas vezes repetir uma consulta (<c>GET</c>) em falha de rede, 429, 502, 503 ou 504.
        /// Padrão: 2. Criação e cobrança (<c>POST</c>) nunca são repetidas.
        /// </summary>
        public int MaxRetries { get; set; } = 2;

        /// <summary>
        /// <see cref="System.Net.Http.HttpClient"/> da aplicação (opcional). O SDK não o descarta
        /// e usa só o endereço completo de cada chamada (o <c>BaseAddress</c> é ignorado).
        /// Não informe junto com <see cref="HttpMessageHandler"/>.
        /// <para>
        /// Desligue o redirecionamento no handler dele (<c>AllowAutoRedirect = false</c>): um 307
        /// reenviaria o corpo, com os dados do cartão, para outro endereço.
        /// </para>
        /// </summary>
        public HttpClient HttpClient { get; set; }

        /// <summary>
        /// <see cref="System.Net.Http.HttpMessageHandler"/> usado pelo cliente (opcional; útil em
        /// testes e proxies). O SDK não o descarta. Não informe junto com <see cref="HttpClient"/>.
        /// <para>
        /// Desligue o redirecionamento (<c>AllowAutoRedirect = false</c>): um 307 reenviaria o
        /// corpo, com os dados do cartão, para outro endereço. O handler padrão do SDK já vem assim.
        /// </para>
        /// </summary>
        public HttpMessageHandler HttpMessageHandler { get; set; }

        /// <summary>Espera entre retentativas. Interna: trocada nos testes para não esperar de verdade.</summary>
        internal Func<TimeSpan, CancellationToken, Task> RetryDelay { get; set; }

        /// <summary>Texto seguro para log: o segredo aparece como <c>***</c>.</summary>
        public override string ToString()
        {
            var target = BaseUrl ?? Environment?.ToString() ?? "(sem ambiente)";
            return $"ParceleCartOptions {{ ClientId = {ClientId}, ClientSecret = ***, Destino = {target} }}";
        }
    }
}

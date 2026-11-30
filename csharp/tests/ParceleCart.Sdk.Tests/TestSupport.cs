using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Net;
using System.Net.Http;
using System.Text;
using System.Threading;
using System.Threading.Tasks;
using Newtonsoft.Json;
using Newtonsoft.Json.Linq;

namespace ParceleCart.Sdk.Tests
{
    /// <summary>Uma chamada recebida pelo handler falso.</summary>
    internal sealed class RecordedCall
    {
        public string Method { get; set; }
        public string Url { get; set; }
        public Uri Uri { get; set; }
        public Dictionary<string, string> Headers { get; } = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
        public string Body { get; set; }
        public JToken Json => Body == null ? null : JToken.Parse(Body);
        public string PathAndQuery => Uri.PathAndQuery;

        public string Header(string name) => Headers.TryGetValue(name, out var value) ? value : null;
    }

    internal delegate Task<HttpResponseMessage> Responder(RecordedCall call, CancellationToken cancellationToken);

    /// <summary>
    /// <see cref="HttpMessageHandler"/> falso: responde na ordem da lista e guarda cada chamada.
    /// Nenhum teste sem rede sai da máquina.
    /// </summary>
    internal sealed class FakeHandler : HttpMessageHandler
    {
        private readonly Queue<Responder> _responders;
        private readonly List<RecordedCall> _calls = new List<RecordedCall>();

        public FakeHandler(params Responder[] responders)
        {
            _responders = new Queue<Responder>(responders);
        }

        public IReadOnlyList<RecordedCall> Calls
        {
            get { lock (_calls) return _calls.ToList(); }
        }

        public int LoginCount => Calls.Count(c => c.Uri.AbsolutePath.EndsWith("/v1/auth/login", StringComparison.Ordinal));

        public bool Disposed { get; private set; }

        protected override async Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken cancellationToken)
        {
            var call = new RecordedCall
            {
                Method = request.Method.Method,
                Uri = request.RequestUri,
                Url = request.RequestUri.AbsoluteUri,
            };
            foreach (var header in request.Headers) call.Headers[header.Key] = string.Join(", ", header.Value);
            if (request.Content != null)
            {
                foreach (var header in request.Content.Headers) call.Headers[header.Key] = string.Join(", ", header.Value);
                call.Body = await request.Content.ReadAsStringAsync().ConfigureAwait(false);
            }

            Responder responder;
            lock (_calls)
            {
                _calls.Add(call);
                if (_responders.Count == 0) throw new InvalidOperationException($"chamada inesperada: {call.Method} {call.Url}");
                responder = _responders.Dequeue();
            }
            return await responder(call, cancellationToken).ConfigureAwait(false);
        }

        protected override void Dispose(bool disposing)
        {
            Disposed = true;
            base.Dispose(disposing);
        }
    }

    internal static class Respond
    {
        /// <summary>Resposta com corpo JSON (texto pronto ou objeto serializado).</summary>
        public static Responder Json(int status, object body = null) => (call, ct) =>
        {
            var text = body == null ? string.Empty : body as string ?? JsonConvert.SerializeObject(body);
            var response = new HttpResponseMessage((HttpStatusCode)status)
            {
                Content = new StringContent(text, Encoding.UTF8, "application/json"),
            };
            return Task.FromResult(response);
        };

        /// <summary>Resposta com texto puro (por exemplo, uma página HTML de erro).</summary>
        public static Responder Text(int status, string text) => (call, ct) =>
            Task.FromResult(new HttpResponseMessage((HttpStatusCode)status) { Content = new StringContent(text, Encoding.UTF8, "text/html") });

        /// <summary>Resposta de uma fixture compartilhada (<c>sdk/fixtures</c>).</summary>
        public static Responder Fixture(int status, string name) => Json(status, Fixtures.Text(name));

        /// <summary>Falha de rede.</summary>
        public static Responder NetworkFailure(string message = "falha de rede") => (call, ct) =>
            throw new HttpRequestException(message);

        /// <summary>Nunca responde: só termina quando a requisição é cancelada (tempo esgotado).</summary>
        public static Responder Hang() => async (call, ct) =>
        {
            await Task.Delay(Timeout.Infinite, ct).ConfigureAwait(false);
            throw new InvalidOperationException("não deveria chegar aqui");
        };

        /// <summary>Espera a liberação antes de responder (para testar chamadas simultâneas).</summary>
        public static Responder Gated(Task gate, Responder inner) => async (call, ct) =>
        {
            await gate.ConfigureAwait(false);
            return await inner(call, ct).ConfigureAwait(false);
        };
    }

    internal static class Fixtures
    {
        public static string Text(string name) =>
            File.ReadAllText(Path.Combine(AppContext.BaseDirectory, "fixtures", name + ".json"), Encoding.UTF8);

        public static JToken Json(string name) => JToken.Parse(Text(name));

        public static string LoginToken => (string)Json("auth-login")["token"];

        public static string RenewedToken => (string)Json("auth-login-renewed")["token"];
    }

    internal static class TestJwt
    {
        /// <summary>JWT falso com <c>exp</c> em segundos (a assinatura não é conferida pelo SDK).</summary>
        public static string Create(string subject, long expSeconds)
        {
            string Part(object value) => Convert.ToBase64String(Encoding.UTF8.GetBytes(JsonConvert.SerializeObject(value)))
                .TrimEnd('=').Replace('+', '-').Replace('/', '_');
            return $"{Part(new { alg = "HS256", typ = "JWT" })}.{Part(new { sub = subject, exp = expSeconds })}.assinatura-falsa";
        }
    }

    internal static class TestClient
    {
        public const string Base = "https://api.teste.local";
        public const string Secret = "segredo-de-teste-123";

        /// <summary>Esperas pedidas entre retentativas (o teste não espera de verdade).</summary>
        public sealed class Delays
        {
            private readonly List<TimeSpan> _items = new List<TimeSpan>();

            public IReadOnlyList<TimeSpan> Items
            {
                get { lock (_items) return _items.ToList(); }
            }

            public Task Record(TimeSpan delay, CancellationToken cancellationToken)
            {
                lock (_items) _items.Add(delay);
                return Task.CompletedTask;
            }
        }

        public static ParceleCartClient Create(FakeHandler handler, Action<ParceleCartOptions> configure = null, Delays delays = null)
        {
            var options = new ParceleCartOptions
            {
                ClientId = "cliente-teste",
                ClientSecret = Secret,
                BaseUrl = Base,
                HttpMessageHandler = handler,
                RetryDelay = (delays ?? new Delays()).Record,
            };
            configure?.Invoke(options);
            return new ParceleCartClient(options);
        }

        public static CreditCardChargeRequest CardRequest() => new CreditCardChargeRequest
        {
            Customer = new Customer { Name = "Cliente Teste", Email = "cliente@exemplo.com", Document = "00000000000" },
            Payment = new CreditCardChargeRequestPayment { Installment = 1 },
            CardInfo = new CardInfo { Number = "4111111111111111", HolderName = "CLIENTE TESTE", Month = 12, Year = 2030, Cvv = "7319" },
            PaymentLink = new CreditCardChargeRequestPaymentLink
            {
                ValueBrute = 10000,
                Orders = new[] { new OrderInput { OrderIds = new[] { "PEDIDO-1" } } },
                ExpirationDate = "2026-12-31",
            },
        };
    }
}

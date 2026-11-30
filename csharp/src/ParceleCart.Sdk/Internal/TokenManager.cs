using System;
using System.Text;
using System.Threading;
using System.Threading.Tasks;
using Newtonsoft.Json.Linq;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>
    /// Guarda o token em memória e faz o login quando precisa.
    /// <para>
    /// Chamadas simultâneas esperam o mesmo login (um login por vez); se ele falhar, todas
    /// recebem o mesmo erro, sem um login por chamada. O token não é exposto por nenhuma
    /// propriedade pública nem pelo <c>ToString()</c>.
    /// </para>
    /// </summary>
    internal sealed class TokenManager
    {
        /// <summary>Validade usada quando o token não traz <c>exp</c> legível (240 minutos, como na documentação).</summary>
        internal static readonly TimeSpan DefaultLifetime = TimeSpan.FromMinutes(240);

        /// <summary>Renova antes de vencer, para a chamada não chegar com o token no limite.</summary>
        internal static readonly TimeSpan RenewMargin = TimeSpan.FromSeconds(60);

        private sealed class State
        {
            public State(string token, DateTimeOffset expiresAt)
            {
                Token = token;
                ExpiresAt = expiresAt;
            }

            public string Token { get; }

            public DateTimeOffset ExpiresAt { get; }
        }

        private readonly Func<CancellationToken, Task<string>> _login;
        private readonly Func<DateTimeOffset> _now;
        private readonly object _sync = new object();
        private State _state;
        private Task<string> _pending;

        public TokenManager(Func<CancellationToken, Task<string>> login, Func<DateTimeOffset> now = null)
        {
            _login = login;
            _now = now ?? (() => DateTimeOffset.UtcNow);
        }

        private bool IsFresh(State state) => state != null && _now() < state.ExpiresAt - RenewMargin;

        /// <summary>Devolve um token válido, fazendo login se não houver ou se estiver perto de vencer.</summary>
        public Task<string> GetTokenAsync(CancellationToken cancellationToken)
        {
            Task<string> pending;
            lock (_sync)
            {
                if (IsFresh(_state)) return Task.FromResult(_state.Token);
                pending = _pending ?? StartLogin();
            }
            return pending.WithCancellation(cancellationToken);
        }

        /// <summary>Descarta o token recusado pela API (só se ainda for o atual).</summary>
        public void Invalidate(string token)
        {
            lock (_sync)
            {
                if (_state != null && _state.Token == token) _state = null;
            }
        }

        // Chamado com o lock: o login é compartilhado e não é cancelado por quem chamou primeiro
        // (ele tem o próprio tempo máximo); cada chamador desiste sozinho pelo seu CancellationToken.
        private Task<string> StartLogin()
        {
            var task = LoginAsync();
            _pending = task;
            task.ContinueWith(
                finished =>
                {
                    _ = finished.Exception; // observa o erro, mesmo se ninguém mais esperar
                    lock (_sync)
                    {
                        if (ReferenceEquals(_pending, finished)) _pending = null;
                    }
                },
                CancellationToken.None,
                TaskContinuationOptions.ExecuteSynchronously,
                TaskScheduler.Default);
            return task;
        }

        private async Task<string> LoginAsync()
        {
            var token = await _login(CancellationToken.None).ConfigureAwait(false);
            var expiresAt = Jwt.ReadExpiry(token) ?? _now() + DefaultLifetime;
            lock (_sync) _state = new State(token, expiresAt);
            return token;
        }

        /// <summary>Texto seguro para log: nunca mostra o token.</summary>
        public override string ToString() => "TokenManager";
    }

    /// <summary>Leitura do <c>exp</c> do JWT (sem validar a assinatura).</summary>
    internal static class Jwt
    {
        public static DateTimeOffset? ReadExpiry(string token)
        {
            if (string.IsNullOrEmpty(token)) return null;
            var parts = token.Split('.');
            if (parts.Length < 2 || parts[1].Length == 0) return null;
            try
            {
                var base64 = parts[1].Replace('-', '+').Replace('_', '/');
                base64 += new string('=', (4 - base64.Length % 4) % 4);
                var json = Encoding.UTF8.GetString(Convert.FromBase64String(base64));
                var claims = Internal.Transport.TryParse(json) as JObject;
                var exp = claims?["exp"];
                if (exp == null || (exp.Type != JTokenType.Integer && exp.Type != JTokenType.Float)) return null;
                var seconds = (long)Math.Floor((double)exp);
                return DateTimeOffset.FromUnixTimeSeconds(seconds);
            }
            catch (Exception ex) when (ex is FormatException || ex is ArgumentException || ex is OverflowException)
            {
                return null;
            }
        }
    }
}

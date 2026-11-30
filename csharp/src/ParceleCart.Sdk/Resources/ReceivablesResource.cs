using System;
using System.Collections.Generic;
using System.Globalization;
using System.Threading;
using System.Threading.Tasks;
using ParceleCart.Sdk.Internal;

namespace ParceleCart.Sdk
{
    /// <summary>Recebíveis (valores a receber) por dia ou por mês.</summary>
    public sealed class ReceivablesResource
    {
        private readonly Requester _http;

        internal ReceivablesResource(Requester http)
        {
            _http = http;
        }

        /// <summary>
        /// Recebíveis de um dia (<c>GET /v1/receivable/date/{year}/{month}/{day}</c>).
        /// Mês e dia ganham dois dígitos: <c>GetDailyAsync(2026, 9, 2)</c> consulta <c>2026/09/02</c>.
        /// </summary>
        /// <param name="year">Ano (ex.: 2026).</param>
        /// <param name="month">Mês, de 1 a 12.</param>
        /// <param name="day">Dia, de 1 a 31.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Recebíveis de cartão por bandeira e o total de Pix.</returns>
        public Task<ReceivableDaily> GetDailyAsync(int year, int month, int day, CancellationToken cancellationToken = default)
        {
            return GetDailyAsync(Year(year), TwoDigits(month, 12, nameof(month), "O mês"), TwoDigits(day, 31, nameof(day), "O dia"), cancellationToken);
        }

        /// <summary>
        /// Recebíveis de um dia (<c>GET /v1/receivable/date/{year}/{month}/{day}</c>).
        /// Texto passa como veio (ex.: <c>"2026", "09", "02"</c>).
        /// </summary>
        /// <param name="year">Ano.</param>
        /// <param name="month">Mês.</param>
        /// <param name="day">Dia.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Recebíveis de cartão por bandeira e o total de Pix.</returns>
        public Task<ReceivableDaily> GetDailyAsync(string year, string month, string day, CancellationToken cancellationToken = default)
        {
            var y = PathSegment.Encode(year, "o ano", nameof(year));
            var m = PathSegment.Encode(month, "o mês", nameof(month));
            var d = PathSegment.Encode(day, "o dia", nameof(day));
            return _http.RequestAsync<ReceivableDaily>(RequestSpec.Get($"/v1/receivable/date/{y}/{m}/{d}"), cancellationToken);
        }

        /// <summary>
        /// Recebíveis de um dia (<c>GET /v1/receivable/date/{year}/{month}/{day}</c>).
        /// Mês e dia ganham dois dígitos: <c>GetDaily(2026, 9, 2)</c> consulta <c>2026/09/02</c>.
        /// Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="year">Ano (ex.: 2026).</param>
        /// <param name="month">Mês, de 1 a 12.</param>
        /// <param name="day">Dia, de 1 a 31.</param>
        /// <returns>Recebíveis de cartão por bandeira e o total de Pix.</returns>
        public ReceivableDaily GetDaily(int year, int month, int day) => Sync.Run(() => GetDailyAsync(year, month, day));

        /// <summary>
        /// Recebíveis de um dia (<c>GET /v1/receivable/date/{year}/{month}/{day}</c>).
        /// Texto passa como veio. Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="year">Ano.</param>
        /// <param name="month">Mês.</param>
        /// <param name="day">Dia.</param>
        /// <returns>Recebíveis de cartão por bandeira e o total de Pix.</returns>
        public ReceivableDaily GetDaily(string year, string month, string day) => Sync.Run(() => GetDailyAsync(year, month, day));

        /// <summary>
        /// Recebíveis do mês, um item por dia (<c>GET /v1/receivable/{year}/{month}</c>).
        /// O mês ganha dois dígitos: <c>GetMonthlyAsync(2026, 9)</c> consulta <c>2026/09</c>.
        /// </summary>
        /// <param name="year">Ano (ex.: 2026).</param>
        /// <param name="month">Mês, de 1 a 12.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Um item por dia do mês.</returns>
        public Task<IList<ReceivableMonthlyItem>> GetMonthlyAsync(int year, int month, CancellationToken cancellationToken = default)
        {
            return GetMonthlyAsync(Year(year), TwoDigits(month, 12, nameof(month), "O mês"), cancellationToken);
        }

        /// <summary>
        /// Recebíveis do mês, um item por dia (<c>GET /v1/receivable/{year}/{month}</c>).
        /// Texto passa como veio (ex.: <c>"2026", "09"</c>).
        /// </summary>
        /// <param name="year">Ano.</param>
        /// <param name="month">Mês.</param>
        /// <param name="cancellationToken">Cancela a espera.</param>
        /// <returns>Um item por dia do mês.</returns>
        public Task<IList<ReceivableMonthlyItem>> GetMonthlyAsync(string year, string month, CancellationToken cancellationToken = default)
        {
            var y = PathSegment.Encode(year, "o ano", nameof(year));
            var m = PathSegment.Encode(month, "o mês", nameof(month));
            return _http.RequestAsync<IList<ReceivableMonthlyItem>>(RequestSpec.Get($"/v1/receivable/{y}/{m}"), cancellationToken);
        }

        /// <summary>
        /// Recebíveis do mês, um item por dia (<c>GET /v1/receivable/{year}/{month}</c>).
        /// O mês ganha dois dígitos. Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="year">Ano (ex.: 2026).</param>
        /// <param name="month">Mês, de 1 a 12.</param>
        /// <returns>Um item por dia do mês.</returns>
        public IList<ReceivableMonthlyItem> GetMonthly(int year, int month) => Sync.Run(() => GetMonthlyAsync(year, month));

        /// <summary>
        /// Recebíveis do mês, um item por dia (<c>GET /v1/receivable/{year}/{month}</c>).
        /// Texto passa como veio. Versão síncrona (código legado, WinForms, VB.NET).
        /// </summary>
        /// <param name="year">Ano.</param>
        /// <param name="month">Mês.</param>
        /// <returns>Um item por dia do mês.</returns>
        public IList<ReceivableMonthlyItem> GetMonthly(string year, string month) => Sync.Run(() => GetMonthlyAsync(year, month));

        private static string Year(int year)
        {
            if (year < 1 || year > 9999) throw new ArgumentOutOfRangeException(nameof(year), year, "O ano deve estar entre 1 e 9999.");
            return year.ToString(CultureInfo.InvariantCulture);
        }

        /// <summary>Número vira texto com dois dígitos (9 → "09").</summary>
        private static string TwoDigits(int value, int max, string paramName, string label)
        {
            if (value < 1 || value > max) throw new ArgumentOutOfRangeException(paramName, value, $"{label} deve estar entre 1 e {max}.");
            return value.ToString("00", CultureInfo.InvariantCulture);
        }
    }
}

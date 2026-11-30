using System;
using System.Collections.Generic;

namespace ParceleCart.Sdk
{
    /// <summary>
    /// Base de todos os erros lançados pelo SDK.
    /// <para>
    /// Nunca carrega o corpo da requisição (que pode ter dados de cartão), o token ou o
    /// <c>ClientSecret</c>: só o que a API devolveu.
    /// </para>
    /// </summary>
    public class ParceleCartException : Exception
    {
        private static readonly IReadOnlyList<string> NoMessages = new string[0];

        /// <summary>Cria o erro.</summary>
        /// <param name="message">Mensagem em pt-BR.</param>
        /// <param name="status">Status HTTP; 0 quando não houve resposta.</param>
        /// <param name="messages">Mensagens devolvidas pela API.</param>
        /// <param name="apiPath">Rota informada pela API no envelope de erro.</param>
        /// <param name="responseBody">Corpo bruto da resposta de erro.</param>
        /// <param name="innerException">Erro original (por exemplo, a falha de rede).</param>
        public ParceleCartException(
            string message,
            int status,
            IReadOnlyList<string> messages = null,
            string apiPath = null,
            string responseBody = null,
            Exception innerException = null)
            : base(message, innerException)
        {
            Status = status;
            Messages = messages ?? NoMessages;
            ApiPath = apiPath;
            ResponseBody = responseBody;
        }

        /// <summary>Status HTTP da resposta; 0 quando não houve resposta (rede ou tempo esgotado).</summary>
        public int Status { get; }

        /// <summary>Mensagens devolvidas pela API (campo <c>message</c> do envelope de erro).</summary>
        public IReadOnlyList<string> Messages { get; }

        /// <summary>Rota informada pela API no envelope de erro (campo <c>path</c>), quando houver.</summary>
        public string ApiPath { get; }

        /// <summary>Corpo bruto da resposta de erro, quando houver.</summary>
        public string ResponseBody { get; }
    }

    /// <summary>A API recusou os dados enviados (HTTP 400). Veja <see cref="ParceleCartException.Messages"/>.</summary>
    public class BadRequestException : ParceleCartException
    {
        /// <inheritdoc cref="ParceleCartException(string, int, IReadOnlyList{string}, string, string, Exception)"/>
        public BadRequestException(
            string message,
            int status,
            IReadOnlyList<string> messages = null,
            string apiPath = null,
            string responseBody = null,
            Exception innerException = null)
            : base(message, status, messages, apiPath, responseBody, innerException)
        {
        }
    }

    /// <summary>Credenciais inválidas ou token recusado (HTTP 401).</summary>
    public class AuthenticationException : ParceleCartException
    {
        /// <inheritdoc cref="ParceleCartException(string, int, IReadOnlyList{string}, string, string, Exception)"/>
        public AuthenticationException(
            string message,
            int status,
            IReadOnlyList<string> messages = null,
            string apiPath = null,
            string responseBody = null,
            Exception innerException = null)
            : base(message, status, messages, apiPath, responseBody, innerException)
        {
        }
    }

    /// <summary>O recurso pedido não existe (HTTP 404).</summary>
    public class NotFoundException : ParceleCartException
    {
        /// <inheritdoc cref="ParceleCartException(string, int, IReadOnlyList{string}, string, string, Exception)"/>
        public NotFoundException(
            string message,
            int status,
            IReadOnlyList<string> messages = null,
            string apiPath = null,
            string responseBody = null,
            Exception innerException = null)
            : base(message, status, messages, apiPath, responseBody, innerException)
        {
        }
    }

    /// <summary>
    /// Não houve resposta da API: falha de rede, TLS ou tempo esgotado
    /// (<see cref="ParceleCartException.Status"/> = 0).
    /// </summary>
    public class ConnectionException : ParceleCartException
    {
        /// <summary>Cria o erro de conexão.</summary>
        /// <param name="message">Mensagem em pt-BR.</param>
        /// <param name="innerException">Falha original de rede ou de tempo esgotado.</param>
        public ConnectionException(string message, Exception innerException = null)
            : base(message, 0, null, null, null, innerException)
        {
        }
    }
}

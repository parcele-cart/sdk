using System;
using System.Collections.Generic;
using System.Globalization;
using System.Text;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>Monta parâmetros de consulta com os nomes da documentação; vazio não entra.</summary>
    internal sealed class QueryString
    {
        private readonly List<KeyValuePair<string, string>> _items = new List<KeyValuePair<string, string>>();

        public void Add(string name, object value)
        {
            switch (value)
            {
                case null:
                    return;
                case string text:
                    if (text.Length == 0) return;
                    _items.Add(new KeyValuePair<string, string>(name, text));
                    return;
                case Enum enumValue:
                    _items.Add(new KeyValuePair<string, string>(name, ApiEnum.ToText(enumValue, name)));
                    return;
                case bool flag:
                    _items.Add(new KeyValuePair<string, string>(name, flag ? "true" : "false"));
                    return;
                case IFormattable number:
                    _items.Add(new KeyValuePair<string, string>(name, number.ToString(null, CultureInfo.InvariantCulture)));
                    return;
                default:
                    _items.Add(new KeyValuePair<string, string>(name, value.ToString()));
                    return;
            }
        }

        public IReadOnlyList<KeyValuePair<string, string>> Items => _items;

        public override string ToString()
        {
            if (_items.Count == 0) return string.Empty;
            var builder = new StringBuilder();
            foreach (var item in _items)
            {
                builder.Append(builder.Length == 0 ? '?' : '&');
                builder.Append(Uri.EscapeDataString(item.Key)).Append('=').Append(Uri.EscapeDataString(item.Value));
            }
            return builder.ToString();
        }
    }

    /// <summary>Parâmetros de caminho: sempre codificados e nunca vazios.</summary>
    internal static class PathSegment
    {
        /// <summary>Codifica para URL; texto vazio é recusado antes de chamar a API.</summary>
        /// <param name="value">Valor informado.</param>
        /// <param name="description">Como o parâmetro aparece na mensagem ("o id da venda").</param>
        /// <param name="paramName">Nome do argumento do método.</param>
        public static string Encode(string value, string description, string paramName)
        {
            var text = value?.Trim();
            if (string.IsNullOrEmpty(text)) throw new ArgumentException($"Informe {description}.", paramName);
            // "." e ".." não são codificados e a URL os resolve como pasta: Cancel("..") viraria
            // POST /v1/payment-link/ (a rota de criação).
            if (text == "." || text == "..")
            {
                throw new ArgumentException($"Informe {description}: \"{text}\" não é um valor válido.", paramName);
            }
            return Uri.EscapeDataString(text);
        }
    }
}

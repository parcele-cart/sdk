using System;
using Newtonsoft.Json;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>
    /// Conversor JSON dos enums do SDK.
    /// <para>
    /// Leitura tolerante: texto que esta versão não conhece vira <c>Unknown</c> em vez de
    /// quebrar a resposta inteira (a API pode ganhar status, bandeiras etc. novos).
    /// Escrita estrita: <c>Unknown</c> não tem texto na API e gera erro antes da chamada.
    /// </para>
    /// <para>
    /// Fica no próprio enum (<c>[JsonConverter]</c>), então vale também quando a aplicação
    /// serializa os modelos com as configurações dela (por exemplo, para log).
    /// </para>
    /// </summary>
    internal sealed class ApiEnumConverter : JsonConverter
    {
        public override bool CanConvert(Type objectType)
        {
            var type = Nullable.GetUnderlyingType(objectType) ?? objectType;
            return type.IsEnum && type.Namespace == typeof(ApiEnumConverter).Namespace.Replace(".Internal", string.Empty);
        }

        public override object ReadJson(JsonReader reader, Type objectType, object existingValue, JsonSerializer serializer)
        {
            var underlying = Nullable.GetUnderlyingType(objectType);
            var enumType = underlying ?? objectType;

            switch (reader.TokenType)
            {
                case JsonToken.Null:
                case JsonToken.Undefined:
                    return underlying != null ? null : ApiEnum.FromText(enumType, null);
                case JsonToken.String:
                    return ApiEnum.FromText(enumType, (string)reader.Value);
                default:
                    // Número, objeto ou lista no lugar do texto: não derruba a resposta.
                    reader.Skip();
                    return ApiEnum.FromText(enumType, null);
            }
        }

        public override void WriteJson(JsonWriter writer, object value, JsonSerializer serializer)
        {
            if (value == null)
            {
                writer.WriteNull();
                return;
            }
            var field = string.IsNullOrEmpty(writer.Path) ? null : writer.Path;
            writer.WriteValue(ApiEnum.ToText((Enum)value, field));
        }
    }
}

using System;
using System.Globalization;
using System.IO;
using Newtonsoft.Json;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>
    /// Configuração JSON própria do SDK.
    /// <para>
    /// Usa <see cref="JsonSerializer.Create(JsonSerializerSettings)"/>, que ignora o
    /// <c>JsonConvert.DefaultSettings</c> da aplicação: configurações globais de quem integra
    /// (camelCase, datas, cultura) não mudam o que vai para a API.
    /// </para>
    /// </summary>
    internal static class Json
    {
        private static readonly JsonSerializerSettings Settings = new JsonSerializerSettings
        {
            // Campo desconhecido na resposta é ignorado: a API pode crescer sem quebrar o SDK.
            MissingMemberHandling = MissingMemberHandling.Ignore,
            // Campo não preenchido (null) não vai no corpo.
            NullValueHandling = NullValueHandling.Ignore,
            // Datas e horas ficam como texto, exatamente como a API mandou.
            DateParseHandling = DateParseHandling.None,
            FloatParseHandling = FloatParseHandling.Decimal,
            Culture = CultureInfo.InvariantCulture,
            Formatting = Formatting.None,
            Converters = { new ApiEnumConverter(), new DecimalConverter() },
        };

        internal static readonly JsonSerializer Serializer = JsonSerializer.Create(Settings);

        public static string Serialize(object value)
        {
            using (var writer = new StringWriter(CultureInfo.InvariantCulture))
            {
                using (var json = new JsonTextWriter(writer) { Formatting = Formatting.None, Culture = CultureInfo.InvariantCulture })
                {
                    Serializer.Serialize(json, value);
                }
                return writer.ToString();
            }
        }

        public static T Deserialize<T>(string text)
        {
            using (var reader = new StringReader(text))
            using (var json = new JsonTextReader(reader)
            {
                DateParseHandling = DateParseHandling.None,
                FloatParseHandling = FloatParseHandling.Decimal,
                Culture = CultureInfo.InvariantCulture,
            })
            {
                var result = Serializer.Deserialize<T>(json);
                // Texto sobrando depois do JSON (ex.: "{}lixo") também é corpo inválido.
                while (json.Read())
                {
                    if (json.TokenType != JsonToken.Comment) throw new JsonReaderException("Conteúdo depois do fim do JSON.");
                }
                return result;
            }
        }
    }

    /// <summary>
    /// Escreve <see cref="decimal"/> sem zeros sobrando (<c>15075</c>, não <c>15075.0</c>),
    /// sempre com ponto, qualquer que seja a cultura do Windows (pt-BR usa vírgula).
    /// </summary>
    internal sealed class DecimalConverter : JsonConverter
    {
        public override bool CanConvert(Type objectType) => objectType == typeof(decimal) || objectType == typeof(decimal?);

        public override bool CanRead => false;

        public override object ReadJson(JsonReader reader, Type objectType, object existingValue, JsonSerializer serializer)
        {
            throw new NotSupportedException();
        }

        public override void WriteJson(JsonWriter writer, object value, JsonSerializer serializer)
        {
            if (value == null)
            {
                writer.WriteNull();
                return;
            }
            var number = (decimal)value;
            writer.WriteRawValue(number.ToString("0.############################", CultureInfo.InvariantCulture));
        }
    }
}

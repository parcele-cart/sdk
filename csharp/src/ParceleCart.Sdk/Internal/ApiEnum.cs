using System;
using System.Collections.Concurrent;
using System.Collections.Generic;
using System.Reflection;
using System.Runtime.Serialization;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>
    /// Tradução entre os enums do SDK e o texto exato da API (<c>[EnumMember(Value = ...)]</c>).
    /// </summary>
    internal static class ApiEnum
    {
        private sealed class Map
        {
            public readonly Dictionary<string, object> ByText = new Dictionary<string, object>(StringComparer.Ordinal);
            public readonly Dictionary<string, object> ByTextIgnoreCase = new Dictionary<string, object>(StringComparer.OrdinalIgnoreCase);
            public readonly Dictionary<object, string> ByValue = new Dictionary<object, string>();
            public object Unknown;
        }

        private static readonly ConcurrentDictionary<Type, Map> Maps = new ConcurrentDictionary<Type, Map>();

        private static Map For(Type enumType)
        {
            return Maps.GetOrAdd(enumType, type =>
            {
                var map = new Map();
                foreach (var field in type.GetFields(BindingFlags.Public | BindingFlags.Static))
                {
                    var value = field.GetValue(null);
                    var member = field.GetCustomAttribute<EnumMemberAttribute>();
                    if (member == null || member.Value == null)
                    {
                        if (field.Name == "Unknown") map.Unknown = value;
                        continue;
                    }
                    map.ByText[member.Value] = value;
                    if (!map.ByTextIgnoreCase.ContainsKey(member.Value)) map.ByTextIgnoreCase[member.Value] = value;
                    map.ByValue[value] = member.Value;
                }
                if (map.Unknown == null) map.Unknown = Enum.ToObject(type, 0);
                return map;
            });
        }

        /// <summary>Texto enviado à API. Recusa <c>Unknown</c> e números fora do enum.</summary>
        public static string ToText(Enum value, string field)
        {
            var map = For(value.GetType());
            if (map.ByValue.TryGetValue(value, out var text)) return text;
            var name = field ?? value.GetType().Name;
            throw new ArgumentException(
                $"Informe {name}: {value.GetType().Name}.{value} não pode ser enviado à API. Escolha um dos valores da documentação.",
                field ?? "value");
        }

        /// <summary>Valor do enum para o texto da API; texto desconhecido vira <c>Unknown</c>.</summary>
        public static object FromText(Type enumType, string text)
        {
            var map = For(enumType);
            if (text != null)
            {
                if (map.ByText.TryGetValue(text, out var exact)) return exact;
                if (map.ByTextIgnoreCase.TryGetValue(text, out var relaxed)) return relaxed;
            }
            return map.Unknown;
        }
    }
}

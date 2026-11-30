using System;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>Conferências feitas antes de chamar a API.</summary>
    internal static class Require
    {
        public static void Body(object body, string paramName)
        {
            if (body == null) throw new ArgumentNullException(paramName, "Informe os dados da requisição.");
        }

        public static void Filters(object filters, string paramName)
        {
            if (filters == null) throw new ArgumentNullException(paramName, "Informe os filtros da consulta.");
        }
    }
}

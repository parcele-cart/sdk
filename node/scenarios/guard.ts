/**
 * Produção pelo nome do host: pega também `:443`, maiúsculas e ponto final.
 * URL que não dá para ler conta como produção: na dúvida, nada roda.
 */
export function isProductionUrl(url: string | undefined): boolean {
  if (!url) return false;
  try {
    return new URL(url.trim()).hostname.toLowerCase().replace(/\.+$/, '') === 'api.parcelecart.com.br';
  } catch {
    return true;
  }
}

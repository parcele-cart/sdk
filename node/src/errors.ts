/** Detalhes comuns a todos os erros do SDK. */
export interface ParceleCartErrorDetails {
  /** Status HTTP da resposta; 0 quando não houve resposta (rede ou tempo esgotado). */
  status: number;
  /** Mensagens devolvidas pela API (campo `message` do envelope de erro). */
  messages: string[];
  /** Rota informada pela API no envelope de erro, quando houver. */
  path?: string;
  /** Corpo da resposta de erro, já interpretado como JSON quando possível. */
  body?: unknown;
  /** Erro original (por exemplo, a falha de rede). */
  cause?: unknown;
}

/**
 * Base de todos os erros lançados pelo SDK.
 *
 * Nunca carrega o corpo da requisição (que pode ter dados de cartão), o token
 * ou o `clientSecret`: só o que a API devolveu.
 */
export class ParceleCartError extends Error {
  /** Status HTTP da resposta; 0 quando não houve resposta. */
  readonly status: number;
  /** Mensagens devolvidas pela API. */
  readonly messages: string[];
  /** Rota informada pela API, quando houver. */
  readonly path?: string;
  /** Corpo da resposta de erro. */
  readonly body?: unknown;

  constructor(message: string, details: ParceleCartErrorDetails) {
    super(message, details.cause === undefined ? undefined : { cause: details.cause });
    this.name = new.target.name;
    this.status = details.status;
    this.messages = details.messages;
    this.path = details.path;
    this.body = details.body;
  }
}

/** A API recusou os dados enviados (HTTP 400). Veja `messages`. */
export class BadRequestError extends ParceleCartError {}

/** Credenciais inválidas ou token recusado (HTTP 401). */
export class AuthenticationError extends ParceleCartError {}

/** O recurso pedido não existe (HTTP 404). */
export class NotFoundError extends ParceleCartError {}

/** Não houve resposta da API: falha de rede ou tempo esgotado (`status` = 0). */
export class ConnectionError extends ParceleCartError {}

/** Extrai as mensagens do envelope de erro da API (`message` em lista ou texto). */
export function extractMessages(body: unknown): string[] {
  if (body && typeof body === 'object') {
    const message = (body as { message?: unknown }).message;
    if (Array.isArray(message)) return message.map(String);
    if (typeof message === 'string' && message.length > 0) return [message];
    const error = (body as { error?: unknown }).error;
    if (typeof error === 'string' && error.length > 0) return [error];
  }
  if (typeof body === 'string' && body.trim().length > 0) return [body.trim().slice(0, 500)];
  return [];
}

/** Monta o erro certo para uma resposta HTTP fora de 2xx. */
export function errorFromResponse(status: number, body: unknown): ParceleCartError {
  const messages = extractMessages(body);
  const path =
    body && typeof body === 'object' && typeof (body as { path?: unknown }).path === 'string'
      ? (body as { path: string }).path
      : undefined;
  const text = `ParceleCart respondeu ${status}` + (messages.length > 0 ? `: ${messages.join('; ')}` : '');
  const details = { status, messages, path, body };

  if (status === 400) return new BadRequestError(text, details);
  if (status === 401) return new AuthenticationError(text, details);
  if (status === 404) return new NotFoundError(text, details);
  return new ParceleCartError(text, details);
}

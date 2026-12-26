// Espelha backend/openapi/src/common/errors.tsp: o código vem no header
// `X-Error-Code`, o motivo em `X-Error-Reason` e, no 422, o corpo é um mapa
// campo -> mensagem.

export type ApiErrorCode =
  | "BAD_REQUEST"
  | "INVALID_CREDENTIALS"
  | "FORBIDDEN"
  | "NOT_FOUND"
  | "CONFLICT"
  | "DATA_VALIDATION_RULES"
  | "INTERNAL_SERVER_ERROR"
  | "UNEXPECTED_ERROR"

export class ApiError extends Error {
  readonly status: number
  /** Ausente quando o servidor não envia `X-Error-Code` (ex.: 401 sem credencial). */
  readonly code: ApiErrorCode | null
  readonly reason: string | null
  /** Erros por campo, presentes apenas no 422 (`DATA_VALIDATION_RULES`). */
  readonly details: Record<string, string>

  constructor(
    status: number,
    code: ApiErrorCode | null,
    reason: string | null,
    details: Record<string, string> = {}
  ) {
    super(reason ?? code ?? `HTTP ${status}`)
    this.name = "ApiError"
    this.status = status
    this.code = code
    this.reason = reason
    this.details = details
  }

  static async fromResponse(response: Response): Promise<ApiError> {
    const code = response.headers.get("X-Error-Code") as ApiErrorCode | null
    const reason = response.headers.get("X-Error-Reason")
    let details: Record<string, string> = {}
    if (response.status === 422) {
      try {
        details = (await response.json()) as Record<string, string>
      } catch {
        // corpo ausente ou inválido: mantém vazio
      }
    }
    return new ApiError(response.status, code, reason, details)
  }
}

/** Falha de rede ou de CORS: a requisição não chegou a ter resposta. */
export class NetworkError extends Error {
  constructor(cause: unknown) {
    super("Não foi possível conectar ao servidor", { cause })
    this.name = "NetworkError"
  }
}

export function isApiError(
  error: unknown,
  code?: ApiErrorCode
): error is ApiError {
  return (
    error instanceof ApiError && (code === undefined || error.code === code)
  )
}

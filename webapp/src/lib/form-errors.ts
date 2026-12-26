import type { FieldValues, Path, UseFormSetError } from "react-hook-form"

import { ApiError, NetworkError, type ApiErrorCode } from "@/lib/api"

const DEFAULT_MESSAGES: Partial<Record<ApiErrorCode, string>> = {
  BAD_REQUEST: "Não foi possível processar a requisição.",
  DATA_VALIDATION_RULES: "Verifique os campos destacados.",
  INTERNAL_SERVER_ERROR: "Erro interno no servidor. Tente novamente.",
  UNEXPECTED_ERROR: "Erro inesperado. Tente novamente.",
}

/**
 * Mensagem amigável para um erro da API. `overrides` personaliza por código
 * (ex.: NOT_FOUND no login vira "E-mail ou senha incorretos").
 */
export function getErrorMessage(
  error: unknown,
  overrides: Partial<Record<ApiErrorCode, string>> = {}
): string {
  if (error instanceof NetworkError)
    return "Não foi possível conectar ao servidor. Verifique sua conexão."
  if (error instanceof ApiError && error.code) {
    return (
      overrides[error.code] ??
      DEFAULT_MESSAGES[error.code] ??
      error.reason ??
      "Erro inesperado. Tente novamente."
    )
  }
  return "Erro inesperado. Tente novamente."
}

/**
 * Aplica os erros por campo do 422 (`details`) no formulário. Retorna true se
 * ao menos um campo conhecido recebeu erro.
 */
export function applyFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  fields: readonly Path<T>[]
): boolean {
  if (!(error instanceof ApiError) || error.status !== 422) return false
  let applied = false
  for (const [field, message] of Object.entries(error.details)) {
    if ((fields as readonly string[]).includes(field)) {
      setError(field as Path<T>, { type: "server", message })
      applied = true
    }
  }
  return applied
}

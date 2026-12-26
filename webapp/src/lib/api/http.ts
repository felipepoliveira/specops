import { ApiError, NetworkError } from "./errors"
import { getSession, getTokenExpiration, setSession } from "./token-storage"
import type { AuthenticationViewModel } from "./types"

/**
 * Origem da API. Vazio = mesma origem (em dev o Vite faz proxy de /api para o
 * backend; ver vite.config.ts). Em produção cross-origin, o backend precisará
 * de CORS e de `Access-Control-Expose-Headers: X-Error-Code, X-Error-Reason`.
 */
const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "").replace(
  /\/$/,
  ""
)

/** Renova o token de autenticação quando faltar menos que isto para expirar. */
const EXPIRATION_MARGIN_MS = 30_000

type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE"

export interface RequestOptions {
  method?: HttpMethod
  body?: unknown
  query?: Record<string, string | number | boolean | null | undefined>
  /** Envia o token de autenticação e renova a sessão se necessário. Padrão: true. */
  auth?: boolean
  signal?: AbortSignal
}

export async function request<T>(
  path: string,
  options: RequestOptions = {}
): Promise<T> {
  const { auth = true } = options

  if (!auth) return parse<T>(await send(path, options, null))

  let session = getSession()
  if (session && isExpiring(session.authentication.token)) {
    session = await refreshSession(session.authentication.token).catch(() =>
      getSession()
    )
  }

  const token = session?.authentication.token ?? null
  let response = await send(path, options, token)

  // Só renova quando o 401 vem do Spring Security (token ausente/expirado, sem
  // X-Error-Code). Um 401 com código (ex.: INVALID_CREDENTIALS de um token de
  // convite inválido) é recusa de regra de negócio: renovar não resolve.
  if (
    response.status === 401 &&
    token &&
    !response.headers.has("X-Error-Code")
  ) {
    try {
      const renewed = await refreshSession(token)
      response = await send(path, options, renewed.authentication.token)
    } catch (error) {
      if (error instanceof NetworkError) throw error
      // refresh recusado: a sessão foi encerrada; devolve o 401 original
    }
  }

  return parse<T>(response)
}

async function send(
  path: string,
  { method = "GET", body, query, signal }: RequestOptions,
  token: string | null
): Promise<Response> {
  const headers: Record<string, string> = { Accept: "application/json" }
  if (body !== undefined) headers["Content-Type"] = "application/json"
  if (token) headers.Authorization = `Bearer ${token}`

  try {
    return await fetch(buildUrl(path, query), {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      signal,
    })
  } catch (error) {
    if (error instanceof DOMException && error.name === "AbortError")
      throw error
    throw new NetworkError(error)
  }
}

function buildUrl(path: string, query: RequestOptions["query"]): string {
  const url = `${API_BASE_URL}${path}`
  if (!query) return url
  const params = new URLSearchParams()
  for (const [key, value] of Object.entries(query)) {
    if (value !== null && value !== undefined) params.set(key, String(value))
  }
  const qs = params.toString()
  return qs ? `${url}?${qs}` : url
}

async function parse<T>(response: Response): Promise<T> {
  if (!response.ok) throw await ApiError.fromResponse(response)
  const text = await response.text()
  return (text ? JSON.parse(text) : {}) as T
}

function isExpiring(token: string): boolean {
  const exp = getTokenExpiration(token)
  return exp !== null && exp - Date.now() < EXPIRATION_MARGIN_MS
}

// ---------------------------------------------------------------------------
// Renovação de sessão (ETF BF496692)
//
// O refresh token é rotativo e reutilizar um já trocado REVOGA a sessão. Por
// isso a renovação é única: uma promise compartilhada dentro da aba e um Web
// Lock entre abas. Quem pega o lock confere se outra aba já renovou antes de
// chamar o backend.
// ---------------------------------------------------------------------------

let inflightRefresh: Promise<AuthenticationViewModel> | null = null

/**
 * Renova os tokens da sessão atual. `staleToken` é o token de autenticação que
 * o chamador considera vencido: se o armazenado já for outro, outra requisição
 * (ou aba) renovou e ele é devolvido sem chamar o backend.
 *
 * Rejeita com ApiError 401 (e encerra a sessão local) se o backend recusar o
 * refresh token; com NetworkError, a sessão local é mantida.
 */
export function refreshSession(
  staleToken?: string
): Promise<AuthenticationViewModel> {
  inflightRefresh ??= withRefreshLock(() => doRefresh(staleToken)).finally(
    () => {
      inflightRefresh = null
    }
  )
  return inflightRefresh
}

async function doRefresh(
  staleToken?: string
): Promise<AuthenticationViewModel> {
  const current = getSession()
  if (!current) throw new ApiError(401, null, "Sem sessão ativa")

  const currentToken = current.authentication.token
  if (
    staleToken !== undefined &&
    currentToken !== staleToken &&
    !isExpiring(currentToken)
  ) {
    return current
  }

  const response = await fetchRefresh(current.refresh.token)
  if (!response.ok) {
    const error = await ApiError.fromResponse(response)
    // Só descarta a sessão se ainda for a mesma que tentamos renovar.
    if (
      error.status === 401 &&
      getSession()?.refresh.token === current.refresh.token
    ) {
      setSession(null)
    }
    throw error
  }

  const renewed = (await response.json()) as AuthenticationViewModel
  setSession(renewed)
  return renewed
}

async function fetchRefresh(refreshToken: string): Promise<Response> {
  try {
    return await fetch(buildUrl("/api/auth/refresh", undefined), {
      method: "POST",
      headers: {
        Accept: "application/json",
        Authorization: `Bearer ${refreshToken}`,
      },
    })
  } catch (error) {
    throw new NetworkError(error)
  }
}

function withRefreshLock<T>(fn: () => Promise<T>): Promise<T> {
  if (typeof navigator !== "undefined" && navigator.locks) {
    return navigator.locks.request("specops.auth.refresh", fn)
  }
  return fn()
}

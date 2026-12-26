import type { AuthenticationViewModel } from "./types"

// Os tokens ficam no localStorage para que todas as abas compartilhem a mesma
// sessão: como o refresh token é rotativo (reutilizar um já trocado revoga a
// sessão), cada aba precisa enxergar o token mais recente gravado pelas outras.
//
// O backend não emite cookie HttpOnly hoje; se passar a emitir, o refresh
// token deve sair daqui.

const STORAGE_KEY = "specops.session"

type Listener = (session: AuthenticationViewModel | null) => void
const listeners = new Set<Listener>()

// Cache do último valor lido: getSession() devolve o mesmo objeto enquanto o
// conteúdo não mudar, requisito do useSyncExternalStore.
let cachedRaw: string | null = null
let cachedSession: AuthenticationViewModel | null = null

export function getSession(): AuthenticationViewModel | null {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (raw === cachedRaw) return cachedSession
  cachedRaw = raw
  let parsed: unknown = null
  try {
    parsed = raw ? JSON.parse(raw) : null
  } catch {
    // JSON corrompido: tratado abaixo como sessão inválida
  }
  if (raw && !isSession(parsed)) {
    // Valor corrompido ou de um formato antigo: descarta em vez de quebrar a UI.
    localStorage.removeItem(STORAGE_KEY)
    cachedRaw = null
    cachedSession = null
    return null
  }
  cachedSession = parsed as AuthenticationViewModel | null
  return cachedSession
}

/** Confere os campos de AuthenticationViewModel que o webapp lê. */
function isSession(value: unknown): value is AuthenticationViewModel {
  const v = value as Partial<AuthenticationViewModel> | null
  return (
    typeof v?.authentication?.token === "string" &&
    typeof v.authentication.payload?.userId === "string" &&
    typeof v.refresh?.token === "string"
  )
}

export function setSession(session: AuthenticationViewModel | null) {
  if (session && !isSession(session)) {
    throw new Error("Resposta de autenticação inválida")
  }
  if (session) localStorage.setItem(STORAGE_KEY, JSON.stringify(session))
  else localStorage.removeItem(STORAGE_KEY)
  notify(getSession())
}

/** Notificado quando a sessão muda, nesta aba ou em outra. */
export function subscribeSession(listener: Listener): () => void {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

function notify(session: AuthenticationViewModel | null) {
  for (const listener of listeners) listener(session)
}

window.addEventListener("storage", (event) => {
  if (event.key === STORAGE_KEY || event.key === null) notify(getSession())
})

/** Expiração (ms epoch) lida do claim `exp` do JWT, ou null se ilegível. */
export function getTokenExpiration(token: string): number | null {
  try {
    const part = token.split(".")[1]
    const json = atob(part.replace(/-/g, "+").replace(/_/g, "/"))
    const exp = (JSON.parse(json) as { exp?: unknown }).exp
    return typeof exp === "number" ? exp * 1000 : null
  } catch {
    return null
  }
}

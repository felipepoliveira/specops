import type { ReactNode } from "react"
import { Navigate, useLocation } from "react-router"

import { useSession } from "@/hooks/use-session"

/** Redireciona para /login (voltando a esta rota depois) se não houver sessão. */
export function RequireAuth({ children }: { children: ReactNode }) {
  const session = useSession()
  const location = useLocation()

  if (!session) {
    const redirect = location.pathname + location.search
    return (
      <Navigate
        to={`/login?redirect=${encodeURIComponent(redirect)}`}
        replace
      />
    )
  }
  return children
}

/** Aceita apenas caminhos internos, evitando open redirect. */
export function safeRedirect(value: string | null, fallback = "/"): string {
  if (!value || !value.startsWith("/") || value.startsWith("//")) {
    return fallback
  }
  return value
}

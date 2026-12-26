import { useSyncExternalStore } from "react"

import { getSession, subscribeSession } from "@/lib/api"

/**
 * Sessão atual (tokens), ou null se não autenticado. Reage a login, logout,
 * renovação de token e mudanças feitas em outras abas.
 */
export function useSession() {
  return useSyncExternalStore(subscribeSession, getSession)
}

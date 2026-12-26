import { z } from "zod"

import { request, refreshSession } from "./http"
import { getSession, setSession } from "./token-storage"
import {
  UserAgentType,
  type AuthenticateWithEmailAndPasswordDTO,
  type AuthenticationViewModel,
} from "./types"
import { userAccountSchemas } from "./user-accounts"

// Endpoints de /api/auth (backend/openapi/src/features/auth).

/** Esquemas zod de autenticação. */
export const authSchemas = {
  /** Credenciais de login. `userAgent` é preenchido pelo próprio cliente. */
  authenticateWithEmailAndPassword: z.object({
    email: userAccountSchemas.email,
    // no login a senha não passa pelas regras de senha segura
    password: z.string().min(1, "Informe a senha"),
  }) satisfies z.ZodType<AuthenticateWithEmailAndPasswordDTO>,
}

/**
 * ETF 6358B316 — Login de Usuário Padrão com e-mail e senha.
 *
 * Grava a sessão retornada. E-mail inexistente e senha incorreta retornam o
 * mesmo erro `NOT_FOUND` (404).
 *
 * Erros: 400 BAD_REQUEST, 404 NOT_FOUND, 422 DATA_VALIDATION_RULES, 500.
 */
export async function loginWithEmailAndPassword(
  dto: Omit<AuthenticateWithEmailAndPasswordDTO, "userAgent"> &
    Partial<Pick<AuthenticateWithEmailAndPasswordDTO, "userAgent">>
): Promise<AuthenticationViewModel> {
  const session = await request<AuthenticationViewModel>(
    "/api/auth/tokens/create-with-email-and-password",
    {
      method: "POST",
      auth: false,
      body: { userAgent: currentUserAgent(), ...dto },
    }
  )
  setSession(session)
  return session
}

/**
 * ETF BF496692 — Renova os tokens com o refresh token armazenado.
 *
 * Normalmente não precisa ser chamado: `request` renova sozinho. Útil para
 * validar a sessão ao abrir o app. Rejeita com 401 (e limpa a sessão local) se
 * o refresh token for recusado.
 */
export function refresh(): Promise<AuthenticationViewModel> {
  return refreshSession()
}

/**
 * Encerra a sessão local. A revogação no servidor (`DELETE /api/auth/logout`)
 * ainda não está documentada no OpenAPI.
 */
export function logout(): void {
  setSession(null)
}

export { getSession }

function currentUserAgent() {
  return {
    type: UserAgentType.WEB_BROWSER,
    name: navigator.userAgent.slice(0, 255),
  }
}

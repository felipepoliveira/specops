import { z } from "zod"

import { request } from "./http"
import {
  SupportedLanguage,
  type CreateUserAccountWithConfirmationTokenDTO,
  type EmptyResponse,
  type SendEmailConfirmationMailDTO,
  type SendPasswordResetMailDTO,
  type UpdatePasswordDTO,
  type UserAccountViewModel,
} from "./types"

// Endpoints de /api/user-accounts (backend/openapi/src/features/useraccount).

const BASE = "/api/user-accounts"

// ---------------------------------------------------------------------------
// Esquemas de validação. Regras espelhadas do backend: ao mudar lá, ajuste aqui.
// ---------------------------------------------------------------------------

/**
 * ETF 8E1F8C6C (PasswordSafetyProvider.isSafe): letra minúscula, maiúscula,
 * dígito e símbolo. Não há tamanho mínimo no backend. Exposto para a UI
 * mostrar o checklist dos requisitos.
 */
export const PASSWORD_RULES = [
  { label: "Uma letra minúscula", test: (v: string) => /\p{Ll}/u.test(v) },
  { label: "Uma letra maiúscula", test: (v: string) => /\p{Lu}/u.test(v) },
  { label: "Um número", test: (v: string) => /\p{Nd}/u.test(v) },
  { label: "Um símbolo", test: (v: string) => /[^\p{L}\p{Nd}]/u.test(v) },
] as const

const email = z
  .string()
  .trim()
  .min(1, "Informe o e-mail")
  .pipe(z.email("E-mail inválido"))

/** Entre 1 e 80 caracteres. */
const name = z
  .string()
  .trim()
  .min(1, "Informe o nome")
  .max(80, "Máximo de 80 caracteres")

/** Senha nova: precisa atender a PASSWORD_RULES. */
const password = z
  .string()
  .min(1, "Informe a senha")
  .refine(
    (value) => PASSWORD_RULES.every((rule) => rule.test(value)),
    "A senha não atende aos requisitos"
  )

const preferredLanguage = z.enum(SupportedLanguage)

/** Esquemas zod da entidade Usuário Padrão: campos e DTOs dos endpoints. */
export const userAccountSchemas = {
  // campos
  email,
  name,
  password,
  preferredLanguage,

  // DTOs
  createWithConfirmationToken: z.object({
    name,
    password,
    preferredLanguage,
    token: z.string().min(1, "Token ausente"),
  }) satisfies z.ZodType<CreateUserAccountWithConfirmationTokenDTO>,

  sendEmailConfirmationMail: z.object({
    email,
    language: z.enum(SupportedLanguage),
  }) satisfies z.ZodType<SendEmailConfirmationMailDTO>,

  sendPasswordResetMail: z.object({
    email,
    language: z.enum(SupportedLanguage),
  }) satisfies z.ZodType<SendPasswordResetMailDTO>,

  updatePassword: z
    .object({
      currentPassword: z.string().min(1, "Informe a senha atual"),
      newPassword: password,
    })
    .refine((v) => v.newPassword !== v.currentPassword, {
      path: ["newPassword"],
      message: "A nova senha deve ser diferente da atual",
    }) satisfies z.ZodType<UpdatePasswordDTO>,
}

/**
 * ETF F8358859 — Envia o e-mail de confirmação de posse do endereço, primeiro
 * passo para criar a conta.
 *
 * Erros: 400, 409 CONFLICT (e-mail já usado), 422, 500.
 */
export function sendEmailConfirmationMail(
  dto: SendEmailConfirmationMailDTO
): Promise<EmptyResponse> {
  return request(`${BASE}/public/send-email-confirmation-mail`, {
    method: "POST",
    auth: false,
    body: dto,
  })
}

/**
 * ETF 0A59BC1A — Cria a conta de Usuário Padrão usando o token do e-mail de
 * confirmação. O e-mail da conta vem do token. Não faz login.
 *
 * Erros: 400, 401 INVALID_CREDENTIALS (token inválido/expirado),
 * 409 CONFLICT (e-mail já usado), 422, 500.
 */
export function createUserAccountWithConfirmationToken(
  dto: CreateUserAccountWithConfirmationTokenDTO
): Promise<UserAccountViewModel> {
  return request(`${BASE}/public/create-with-email-confirmation-token`, {
    method: "POST",
    auth: false,
    body: dto,
  })
}

/**
 * ETF 0EA0C547 — Envia o e-mail de troca de senha. Retorna sucesso mesmo se o
 * e-mail não tiver conta (nada é enviado nesse caso).
 *
 * Erros: 400, 422, 500.
 */
export function sendPasswordResetMail(
  dto: SendPasswordResetMailDTO
): Promise<EmptyResponse> {
  return request(`${BASE}/public/send-password-reset-mail`, {
    method: "POST",
    auth: false,
    body: dto,
  })
}

/**
 * ETF 22254D5B — Troca a senha do usuário autenticado.
 *
 * Erros: 400, 401 (sem sessão), 403 FORBIDDEN (senha atual incorreta),
 * 404, 422, 500.
 */
export function updatePassword(
  dto: UpdatePasswordDTO
): Promise<UserAccountViewModel> {
  return request(`${BASE}/me/password`, { method: "PUT", body: dto })
}

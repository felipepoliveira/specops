// Tipos espelhados de backend/openapi/src (TypeSpec). Mantenha em sincronia com o OpenAPI.

export type Uuid = string

/** Idiomas suportados. */
export const SupportedLanguage = {
  PT_BR: "PT_BR",
} as const
export type SupportedLanguage =
  (typeof SupportedLanguage)[keyof typeof SupportedLanguage]

/** Dados públicos de uma conta de Usuário Padrão. */
export interface UserAccountViewModel {
  uuid: Uuid
  email: string
  name: string
  preferredLanguage: SupportedLanguage
}

// ---------------------------------------------------------------------------
// Autenticação (/api/auth)
// ---------------------------------------------------------------------------

/** Tipos de agente de usuário. */
export const UserAgentType = {
  UNKNOWN: "UNKNOWN",
  WEB_BROWSER: "WEB_BROWSER",
} as const
export type UserAgentType = (typeof UserAgentType)[keyof typeof UserAgentType]

export interface UserAgentDTO {
  type?: UserAgentType | null
  /** Máximo de 255 caracteres. */
  name?: string | null
}

export interface AuthenticateWithEmailAndPasswordDTO {
  email: string
  password: string
  userAgent?: UserAgentDTO | null
}

export interface AuthenticationTokenPayload {
  roles: string[]
  sessionId: Uuid
  userId: Uuid
}

export interface AuthenticationTokenAndPayload {
  token: string
  payload: AuthenticationTokenPayload
}

export interface RefreshTokenPayload {
  authenticationCode: string
  originalClientIpAddress: string
  roles: string[]
  sessionId: Uuid
  userId: Uuid
}

export interface RefreshTokenAndPayload {
  token: string
  payload: RefreshTokenPayload
}

/** Tokens emitidos para a sessão. Autenticação: 15 min; refresh: 7 dias. */
export interface AuthenticationViewModel {
  authentication: AuthenticationTokenAndPayload
  refresh: RefreshTokenAndPayload
}

// ---------------------------------------------------------------------------
// Usuário Padrão (/api/user-accounts)
// ---------------------------------------------------------------------------

export interface CreateUserAccountWithConfirmationTokenDTO {
  /** 1 a 80 caracteres. */
  name: string
  /** Deve conter letra minúscula, letra maiúscula, dígito e símbolo. */
  password: string
  preferredLanguage: SupportedLanguage
  /** Token recebido no e-mail de confirmação (válido por 15 min). */
  token: string
}

export interface SendEmailConfirmationMailDTO {
  email: string
  language: SupportedLanguage
}

export interface SendPasswordResetMailDTO {
  email: string
  language: SupportedLanguage
}

export interface UpdatePasswordDTO {
  currentPassword: string
  /** Mesmas regras de senha; não pode ser igual à atual. */
  newPassword: string
}

/** Corpo de operações que retornam `{}`. */
export type EmptyResponse = Record<string, never>

// ---------------------------------------------------------------------------
// Comuns: paginação, ordenação e datas
// ---------------------------------------------------------------------------

/** Data/hora ISO 8601 em UTC (ex.: "2026-12-22T14:30:00Z"), serializada de `Instant`. */
export type UtcDateTime = string

/** Direção de ordenação. */
export const OrderDirection = {
  ASC: "ASC",
  DESC: "DESC",
} as const
export type OrderDirection =
  (typeof OrderDirection)[keyof typeof OrderDirection]

/** Paginação das listagens. */
export type PaginationParams = {
  /** Página desejada, iniciando em 1. Padrão: 1. */
  page?: number
  /** Itens por página. Padrão: 10. Valores acima de 30 são reduzidos para 30. */
  limit?: number
}

/** Metadados de paginação, retornados pelos endpoints `/pagination`. */
export interface PaginationCount {
  itemsPerPage: number
  totalItems: number
  totalPages: number
}

// ---------------------------------------------------------------------------
// Organização (/api/organizations, /api/my/organizations)
// ---------------------------------------------------------------------------

export interface CreateOrganizationDTO {
  /** 3 a 80 caracteres, sem espaços no início ou no fim. */
  name: string
}

export interface OrganizationViewModel {
  createdAt: UtcDateTime
  name: string
  owner: UserAccountViewModel
  uuid: Uuid
}

/** Relação entre o solicitante e a organização. */
export const UserOrganizationRole = {
  MEMBER: "MEMBER",
  OWNER: "OWNER",
} as const
export type UserOrganizationRole =
  (typeof UserOrganizationRole)[keyof typeof UserOrganizationRole]

export const OrganizationOrderField = {
  NAME: "NAME",
} as const
export type OrganizationOrderField =
  (typeof OrganizationOrderField)[keyof typeof OrganizationOrderField]

export type MyOrganizationsSearchParams = PaginationParams & {
  /** Relação do solicitante com as organizações listadas. */
  role: UserOrganizationRole
  /** Termo de busca aplicado ao nome. */
  query?: string
  orderField?: OrganizationOrderField
  orderDirection?: OrderDirection
}

// ---------------------------------------------------------------------------
// Membro de Organização (/api/organizations/{uuid}/members, /api/organization-members)
// ---------------------------------------------------------------------------

export interface CreateOrganizationMemberByInviteTokenDTO {
  /** Token enviado para o e-mail do convidado. */
  token: string
}

export interface OrganizationMemberViewModel {
  createdAt: UtcDateTime
  /** E-mail da conta do membro. */
  email: string
  /** Nome da conta do membro. */
  name: string
  /** Identificador do membro (diferente do uuid da conta de usuário). */
  uuid: Uuid
}

export const OrganizationMemberOrderField = {
  EMAIL: "EMAIL",
  NAME: "NAME",
} as const
export type OrganizationMemberOrderField =
  (typeof OrganizationMemberOrderField)[keyof typeof OrganizationMemberOrderField]

export type OrganizationMembersSearchParams = PaginationParams & {
  /** Membros cujo e-mail ou nome comece com o termo. */
  query?: string
  /** Padrão: NAME. */
  orderField?: OrganizationMemberOrderField
  /** Padrão: ASC. */
  orderDirection?: OrderDirection
}

// ---------------------------------------------------------------------------
// Convite de Membro de Organização
// (/api/organizations/{id}/member-invites, /api/organization-member-invites)
// ---------------------------------------------------------------------------

/** Permissões de Membro de Organização. */
export const OrganizationMemberRole = {
  /** Leitura e escrita de membros e convites da organização */
  ORGANIZATION_MEMBERS_WRITE: "ORGANIZATION_MEMBERS_WRITE",
  /** Leitura de projetos */
  PROJECTS_READ: "PROJECTS_READ",
  /** Leitura e escrita de projetos */
  PROJECTS_WRITE: "PROJECTS_WRITE",
} as const
export type OrganizationMemberRole =
  (typeof OrganizationMemberRole)[keyof typeof OrganizationMemberRole]

export interface CreateOrganizationMemberInviteDTO {
  /** E-mail do convidado (máx. 255). */
  email: string
  /** Permissões ao ingressar. Pode ser vazia. */
  roles: OrganizationMemberRole[]
}

export interface OrganizationMemberInviteViewModel {
  createdAt: UtcDateTime
  /** E-mail do convidado. */
  email: string
  /** 7 dias após a criação. */
  expiresAt: UtcDateTime
  roles: OrganizationMemberRole[]
  uuid: Uuid
}

export const OrganizationMemberInviteOrderField = {
  EMAIL: "EMAIL",
  EXPIRES_AT: "EXPIRES_AT",
} as const
export type OrganizationMemberInviteOrderField =
  (typeof OrganizationMemberInviteOrderField)[keyof typeof OrganizationMemberInviteOrderField]

export type OrganizationMemberInvitesSearchParams = PaginationParams & {
  /** Convites cujo e-mail comece com o termo. */
  query?: string
  /** Padrão: EXPIRES_AT. */
  orderField?: OrganizationMemberInviteOrderField
  /** Padrão: DESC. */
  orderDirection?: OrderDirection
}

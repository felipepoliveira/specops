import { z } from "zod"

import { request } from "./http"
import {
  OrganizationMemberRole,
  type CreateOrganizationMemberInviteDTO,
  type OrganizationMemberInvitesSearchParams,
  type OrganizationMemberInviteViewModel,
  type PaginationCount,
  type Uuid,
} from "./types"

// Endpoints da entidade Convite de Membro de Organização
// (backend/openapi/src/features/organizationmemberinvite):
//   OrganizationBasedMemberInviteController -> /api/organizations/{organizationId}/member-invites
//   OrganizationMemberInviteController      -> /api/organization-member-invites
//
// Todos exigem ser dono da organização ou membro com a permissão
// ORGANIZATION_MEMBERS_WRITE (senão 403 FORBIDDEN).
// O convidado aceita o convite pelo link do e-mail
// ({web-app-url}/organization-invite?id=&token=) com
// organizationMembersApi.createOrganizationMemberByInviteToken.

// ---------------------------------------------------------------------------
// Esquemas de validação. Regras espelhadas do backend: ao mudar lá, ajuste aqui.
// ---------------------------------------------------------------------------

/** Rótulos das permissões para exibição na UI. */
export const ORGANIZATION_MEMBER_ROLE_LABELS: Record<
  OrganizationMemberRole,
  string
> = {
  ORGANIZATION_MEMBERS_WRITE: "Gerenciar membros e convites",
  PROJECTS_READ: "Ver projetos",
  PROJECTS_WRITE: "Editar projetos",
}

/** E-mail do convidado: até 255 caracteres. */
const email = z
  .string()
  .trim()
  .min(1, "Informe o e-mail")
  .max(255, "Máximo de 255 caracteres")
  .pipe(z.email("E-mail inválido"))

/** Permissões do convidado. Pode ser vazia. */
const roles = z.array(z.enum(OrganizationMemberRole))

/** Esquemas zod da entidade Convite de Membro de Organização. */
export const organizationMemberInviteSchemas = {
  // campos
  email,
  roles,

  // DTOs
  create: z.object({
    email,
    roles,
  }) satisfies z.ZodType<CreateOrganizationMemberInviteDTO>,
}

// ---------------------------------------------------------------------------
// Endpoints
// ---------------------------------------------------------------------------

const invitesOf = (organizationId: Uuid) =>
  `/api/organizations/${encodeURIComponent(organizationId)}/member-invites`

const inviteById = (uuid: Uuid) =>
  `/api/organization-member-invites/${encodeURIComponent(uuid)}`

/**
 * ETF C1AD27E6 — Cria um convite e o envia por e-mail. Expira em 7 dias.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 409 CONFLICT (e-mail já convidado, dono ou
 * membro da organização), 404 NOT_FOUND, 422 DATA_VALIDATION_RULES, 500.
 */
export function createOrganizationMemberInvite(
  organizationId: Uuid,
  dto: CreateOrganizationMemberInviteDTO
): Promise<OrganizationMemberInviteViewModel> {
  return request(invitesOf(organizationId), { method: "POST", body: dto })
}

/**
 * ETF C1195FB5 — Lista os convites de uma organização. Padrão: ordenado por
 * EXPIRES_AT, DESC.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function searchOrganizationMemberInvites(
  organizationId: Uuid,
  params: OrganizationMemberInvitesSearchParams = {},
  signal?: AbortSignal
): Promise<OrganizationMemberInviteViewModel[]> {
  return request(invitesOf(organizationId), { query: params, signal })
}

/**
 * ETF C1195FB5 — Metadados de paginação da listagem de convites.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function getOrganizationMemberInvitesPagination(
  organizationId: Uuid,
  params: OrganizationMemberInvitesSearchParams = {},
  signal?: AbortSignal
): Promise<PaginationCount> {
  return request(`${invitesOf(organizationId)}/pagination`, {
    query: params,
    signal,
  })
}

/**
 * ETF C1195FB5 — Dados de um convite.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function fetchOrganizationMemberInvite(
  uuid: Uuid,
  signal?: AbortSignal
): Promise<OrganizationMemberInviteViewModel> {
  return request(inviteById(uuid), { signal })
}

/**
 * ETF 8290984E — Exclui um convite e retorna o convite excluído.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function deleteOrganizationMemberInvite(
  uuid: Uuid
): Promise<OrganizationMemberInviteViewModel> {
  return request(inviteById(uuid), { method: "DELETE" })
}

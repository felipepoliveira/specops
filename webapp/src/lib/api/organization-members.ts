import { z } from "zod"

import { request } from "./http"
import type {
  CreateOrganizationMemberByInviteTokenDTO,
  OrganizationMembersSearchParams,
  OrganizationMemberViewModel,
  PaginationCount,
  Uuid,
} from "./types"

// Endpoints da entidade Membro de Organização
// (backend/openapi/src/features/organizationmember):
//   OrganizationBasedMembersController -> /api/organizations/{organizationUuid}/members
//   OrganizationMemberController       -> /api/organization-members
//
// Listar e remover membros exigem ser dono da organização ou membro com a
// permissão ORGANIZATION_MEMBERS_WRITE (senão 403 FORBIDDEN).

// ---------------------------------------------------------------------------
// Esquemas de validação
// ---------------------------------------------------------------------------

/** Esquemas zod da entidade Membro de Organização: DTOs dos endpoints. */
export const organizationMemberSchemas = {
  createByInviteToken: z.object({
    token: z.string().min(1, "Token ausente"),
  }) satisfies z.ZodType<CreateOrganizationMemberByInviteTokenDTO>,
}

// ---------------------------------------------------------------------------
// Endpoints
// ---------------------------------------------------------------------------

const membersOf = (organizationUuid: Uuid) =>
  `/api/organizations/${encodeURIComponent(organizationUuid)}/members`

/**
 * ETF EAA7FDE0 — Lista os membros de uma organização. Padrão: ordenado por
 * NAME, ASC.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function searchOrganizationMembers(
  organizationUuid: Uuid,
  params: OrganizationMembersSearchParams = {},
  signal?: AbortSignal
): Promise<OrganizationMemberViewModel[]> {
  return request(membersOf(organizationUuid), { query: params, signal })
}

/**
 * ETF EAA7FDE0 — Metadados de paginação da listagem de membros.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function getOrganizationMembersPagination(
  organizationUuid: Uuid,
  params: OrganizationMembersSearchParams = {},
  signal?: AbortSignal
): Promise<PaginationCount> {
  return request(`${membersOf(organizationUuid)}/pagination`, {
    query: params,
    signal,
  })
}

/**
 * ETF F6AB3509 — Remove um membro da organização e retorna o membro removido.
 * `uuid` é o do membro, não o da conta de usuário. O ator não pode remover a
 * si mesmo.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 404 NOT_FOUND, 500.
 */
export function deleteOrganizationMember(
  uuid: Uuid
): Promise<OrganizationMemberViewModel> {
  return request(`/api/organization-members/${encodeURIComponent(uuid)}`, {
    method: "DELETE",
  })
}

/**
 * ETF B8BA4312 — Ingressa na organização usando o token do convite enviado por
 * e-mail. O e-mail da conta do ator deve ser o do convite; o convite é
 * excluído após o ingresso.
 *
 * Erros (OrganizationMemberService):
 * - 401 sem código: ator não autenticado
 * - 401 INVALID_CREDENTIALS: token malformado/expirado ou convite excluído
 * - 403 FORBIDDEN: e-mail da conta diferente do e-mail do convite
 * - 409 CONFLICT: ator já é dono ou membro da organização
 * - 404 NOT_FOUND: conta do ator não encontrada
 * - 400, 422 DATA_VALIDATION_RULES, 500
 */
export function createOrganizationMemberByInviteToken(
  dto: CreateOrganizationMemberByInviteTokenDTO
): Promise<OrganizationMemberViewModel> {
  return request("/api/organization-members/by-invite-token", {
    method: "POST",
    body: dto,
  })
}

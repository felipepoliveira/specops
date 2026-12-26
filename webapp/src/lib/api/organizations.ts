import { z } from "zod"

import { request } from "./http"
import type {
  CreateOrganizationDTO,
  MyOrganizationsSearchParams,
  OrganizationViewModel,
  PaginationCount,
} from "./types"

// Endpoints da entidade Organização (backend/openapi/src/features/organization):
//   OrganizationController     -> /api/organizations
//   MyOrganizationsController  -> /api/my/organizations

// ---------------------------------------------------------------------------
// Esquemas de validação. Regras espelhadas do backend: ao mudar lá, ajuste aqui.
// ---------------------------------------------------------------------------

/** 3 a 80 caracteres, sem espaços no início ou no fim (aparados antes de validar). */
const name = z
  .string()
  .trim()
  .min(3, "Mínimo de 3 caracteres")
  .max(80, "Máximo de 80 caracteres")
  .regex(/^\S(?:.*\S)?$/, "Não pode começar ou terminar com espaços")

/** Esquemas zod da entidade Organização: campos e DTOs dos endpoints. */
export const organizationSchemas = {
  // campos
  name,

  // DTOs
  create: z.object({ name }) satisfies z.ZodType<CreateOrganizationDTO>,
}

// ---------------------------------------------------------------------------
// Endpoints
// ---------------------------------------------------------------------------

/**
 * ETF 95634EE1 — Cria uma organização tendo o ator como dono.
 *
 * Erros: 400, 401, 403 FORBIDDEN, 409 CONFLICT, 404 NOT_FOUND,
 * 422 DATA_VALIDATION_RULES, 500.
 */
export function createOrganization(
  dto: CreateOrganizationDTO
): Promise<OrganizationViewModel> {
  return request("/api/organizations", { method: "POST", body: dto })
}

/**
 * ETF 6B76B398 — Lista as organizações em que o ator é dono (`OWNER`) ou
 * membro (`MEMBER`). Use `getMyOrganizationsPagination` com os mesmos filtros
 * para obter o total de páginas.
 *
 * Erros: 400, 401, 404 NOT_FOUND, 500.
 */
export function searchMyOrganizations(
  params: MyOrganizationsSearchParams,
  signal?: AbortSignal
): Promise<OrganizationViewModel[]> {
  return request("/api/my/organizations", { query: params, signal })
}

/**
 * ETF 6B76B398 — Metadados de paginação da listagem de organizações do ator.
 *
 * Erros: 400, 401, 404 NOT_FOUND, 500.
 */
export function getMyOrganizationsPagination(
  params: MyOrganizationsSearchParams,
  signal?: AbortSignal
): Promise<PaginationCount> {
  return request("/api/my/organizations/pagination", { query: params, signal })
}

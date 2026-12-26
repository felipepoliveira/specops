import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query"

import {
  organizationMemberInvitesApi,
  type CreateOrganizationMemberInviteDTO,
  type OrganizationMemberInvitesSearchParams,
  type Uuid,
} from "@/lib/api"

// Estado do servidor da entidade Convite de Membro de Organização.

export const organizationMemberInviteKeys = {
  all: ["organization-member-invites"] as const,
  lists: (organizationId: Uuid) =>
    [...organizationMemberInviteKeys.all, "list", organizationId] as const,
  list: (organizationId: Uuid, params: OrganizationMemberInvitesSearchParams) =>
    [...organizationMemberInviteKeys.lists(organizationId), params] as const,
  detail: (uuid: Uuid) =>
    [...organizationMemberInviteKeys.all, "detail", uuid] as const,
}

/** ETF C1195FB5 — Página de convites da organização + metadados de paginação. */
export function useOrganizationMemberInvites(
  organizationId: Uuid,
  params: OrganizationMemberInvitesSearchParams
) {
  return useQuery({
    queryKey: organizationMemberInviteKeys.list(organizationId, params),
    queryFn: async ({ signal }) => {
      const [items, pagination] = await Promise.all([
        organizationMemberInvitesApi.searchOrganizationMemberInvites(
          organizationId,
          params,
          signal
        ),
        organizationMemberInvitesApi.getOrganizationMemberInvitesPagination(
          organizationId,
          params,
          signal
        ),
      ])
      return { items, pagination }
    },
    placeholderData: keepPreviousData,
  })
}

/**
 * ETF C1195FB5 — Um convite. Passe `enabled: false` durante a exclusão para a
 * consulta não ser refeita (e falhar com 404) quando o cache for limpo.
 */
export function useOrganizationMemberInvite(uuid: Uuid, enabled = true) {
  return useQuery({
    queryKey: organizationMemberInviteKeys.detail(uuid),
    enabled,
    queryFn: ({ signal }) =>
      organizationMemberInvitesApi.fetchOrganizationMemberInvite(uuid, signal),
  })
}

/** ETF C1AD27E6 — Cria convite e recarrega a listagem da organização. */
export function useCreateOrganizationMemberInvite(organizationId: Uuid) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (dto: CreateOrganizationMemberInviteDTO) =>
      organizationMemberInvitesApi.createOrganizationMemberInvite(
        organizationId,
        dto
      ),
    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: organizationMemberInviteKeys.lists(organizationId),
      }),
  })
}

/** ETF 8290984E — Exclui convite, recarrega a listagem e tira o detalhe do cache. */
export function useDeleteOrganizationMemberInvite(organizationId: Uuid) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (uuid: Uuid) =>
      organizationMemberInvitesApi.deleteOrganizationMemberInvite(uuid),
    onSuccess: (_, uuid) => {
      queryClient.removeQueries({
        queryKey: organizationMemberInviteKeys.detail(uuid),
      })
      return queryClient.invalidateQueries({
        queryKey: organizationMemberInviteKeys.lists(organizationId),
      })
    },
  })
}

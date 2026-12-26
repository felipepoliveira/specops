import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query"

import {
  organizationMembersApi,
  type OrganizationMembersSearchParams,
  type Uuid,
} from "@/lib/api"

// Estado do servidor da entidade Membro de Organização (TanStack Query).

export const organizationMemberKeys = {
  all: ["organization-members"] as const,
  lists: (organizationUuid: Uuid) =>
    [...organizationMemberKeys.all, organizationUuid] as const,
  list: (organizationUuid: Uuid, params: OrganizationMembersSearchParams) =>
    [...organizationMemberKeys.lists(organizationUuid), params] as const,
}

/** ETF EAA7FDE0 — Página de membros da organização + metadados de paginação. */
export function useOrganizationMembers(
  organizationUuid: Uuid,
  params: OrganizationMembersSearchParams
) {
  return useQuery({
    queryKey: organizationMemberKeys.list(organizationUuid, params),
    queryFn: async ({ signal }) => {
      const [items, pagination] = await Promise.all([
        organizationMembersApi.searchOrganizationMembers(
          organizationUuid,
          params,
          signal
        ),
        organizationMembersApi.getOrganizationMembersPagination(
          organizationUuid,
          params,
          signal
        ),
      ])
      return { items, pagination }
    },
    placeholderData: keepPreviousData,
  })
}

/** ETF F6AB3509 — Remove membro e recarrega a listagem da organização. */
export function useDeleteOrganizationMember(organizationUuid: Uuid) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (memberUuid: Uuid) =>
      organizationMembersApi.deleteOrganizationMember(memberUuid),
    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: organizationMemberKeys.lists(organizationUuid),
      }),
  })
}

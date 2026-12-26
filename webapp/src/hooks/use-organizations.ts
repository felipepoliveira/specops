import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query"

import {
  organizationsApi,
  UserOrganizationRole,
  type CreateOrganizationDTO,
  type MyOrganizationsSearchParams,
  type OrganizationViewModel,
  type Uuid,
} from "@/lib/api"

// Estado do servidor da entidade Organização (TanStack Query).

export const organizationKeys = {
  all: ["organizations"] as const,
  myLists: () => [...organizationKeys.all, "my"] as const,
  myList: (params: MyOrganizationsSearchParams) =>
    [...organizationKeys.myLists(), params] as const,
  myCounts: () => [...organizationKeys.all, "my-counts"] as const,
}

/** ETF 6B76B398 — Página de organizações do ator + metadados de paginação. */
export function useMyOrganizations(params: MyOrganizationsSearchParams) {
  return useQuery({
    queryKey: organizationKeys.myList(params),
    queryFn: async ({ signal }) => {
      const [items, pagination] = await Promise.all([
        organizationsApi.searchMyOrganizations(params, signal),
        organizationsApi.getMyOrganizationsPagination(params, signal),
      ])
      return { items, pagination }
    },
    placeholderData: keepPreviousData,
  })
}

/**
 * ETF 6B76B398 — Paginação das organizações do ator como dono e como membro,
 * sem filtros. Usado para decidir entre lista única e abas.
 */
export function useMyOrganizationsCounts() {
  return useQuery({
    queryKey: organizationKeys.myCounts(),
    queryFn: async ({ signal }) => {
      const [owner, member] = await Promise.all([
        organizationsApi.getMyOrganizationsPagination(
          { role: UserOrganizationRole.OWNER },
          signal
        ),
        organizationsApi.getMyOrganizationsPagination(
          { role: UserOrganizationRole.MEMBER },
          signal
        ),
      ])
      return { owner, member }
    },
  })
}

/** ETF 95634EE1 — Cria organização e recarrega as listagens. */
export function useCreateOrganization() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: (dto: CreateOrganizationDTO) =>
      organizationsApi.createOrganization(dto),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: organizationKeys.all }),
  })
}

/**
 * Organização já presente no cache das listagens. O backend não tem endpoint
 * para buscar uma organização pelo uuid: acessando a página direto pela URL,
 * o resultado é undefined.
 */
export function useCachedOrganization(
  uuid: Uuid
): OrganizationViewModel | undefined {
  const queryClient = useQueryClient()
  const lists = queryClient.getQueriesData<{
    items: OrganizationViewModel[]
  }>({ queryKey: organizationKeys.myLists() })
  for (const [, data] of lists) {
    const found = data?.items.find((org) => org.uuid === uuid)
    if (found) return found
  }
  return undefined
}

import { QueryClient } from "@tanstack/react-query"

import { ApiError, subscribeSession } from "@/lib/api"

/**
 * Cache do estado vindo do servidor (TanStack Query). Os hooks de cada
 * entidade ficam em src/hooks/use-<entidade>.ts.
 */
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      // Erros 4xx são respostas definitivas (permissão, não encontrado...):
      // repetir não muda o resultado.
      retry: (failureCount, error) =>
        !(error instanceof ApiError && error.status < 500) && failureCount < 2,
      refetchOnWindowFocus: false,
    },
  },
})

// Ao sair (ou perder a sessão), descarta os dados do usuário anterior.
subscribeSession((session) => {
  if (!session) queryClient.clear()
})

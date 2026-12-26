import { useCallback, useMemo } from "react"
import { useSearchParams } from "react-router"

import type { OrderDirection } from "@/lib/api"

/**
 * Estado de uma listagem (página, busca e ordenação) guardado na query string
 * da URL: sobrevive ao recarregar, ao voltar e pode ser compartilhado.
 *
 * Mudar busca ou ordenação volta para a página 1.
 */
export function useListParams<F extends string>(defaults: {
  orderField: F
  orderDirection: OrderDirection
  allowedFields: readonly F[]
}) {
  const [searchParams, setSearchParams] = useSearchParams()

  const params = useMemo(() => {
    const page = Number(searchParams.get("page"))
    const field = searchParams.get("orderField") as F | null
    const direction = searchParams.get("orderDirection")
    return {
      page: Number.isInteger(page) && page > 0 ? page : 1,
      query: searchParams.get("query") ?? "",
      orderField:
        field && defaults.allowedFields.includes(field)
          ? field
          : defaults.orderField,
      orderDirection: (direction === "ASC" || direction === "DESC"
        ? direction
        : defaults.orderDirection) as OrderDirection,
    }
  }, [
    searchParams,
    defaults.allowedFields,
    defaults.orderField,
    defaults.orderDirection,
  ])

  const update = useCallback(
    (changes: Partial<typeof params>) => {
      setSearchParams(
        (current) => {
          const next = new URLSearchParams(current)
          for (const [key, value] of Object.entries(changes)) {
            if (value === "" || value === undefined) next.delete(key)
            else next.set(key, String(value))
          }
          if (!("page" in changes)) next.delete("page")
          return next
        },
        { replace: true }
      )
    },
    [setSearchParams]
  )

  /** Clicar na coluna já ordenada inverte a direção; outra coluna começa em ASC. */
  const toggleOrder = useCallback(
    (field: F) => {
      update({
        orderField: field,
        orderDirection:
          params.orderField === field && params.orderDirection === "ASC"
            ? "DESC"
            : "ASC",
      })
    },
    [params.orderField, params.orderDirection, update]
  )

  return { params, update, toggleOrder }
}

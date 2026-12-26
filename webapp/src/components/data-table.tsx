import {
  ArrowDownIcon,
  ArrowUpIcon,
  ChevronsUpDownIcon,
  SearchIcon,
} from "lucide-react"
import { useEffect, useState, type ReactNode } from "react"

import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert"
import { Input } from "@/components/ui/input"
import {
  Pagination,
  PaginationContent,
  PaginationEllipsis,
  PaginationItem,
  PaginationLink,
  PaginationNext,
  PaginationPrevious,
} from "@/components/ui/pagination"
import { Skeleton } from "@/components/ui/skeleton"
import { TableCell, TableHead, TableRow } from "@/components/ui/table"
import { useDebouncedValue } from "@/hooks/use-debounced-value"
import { isApiError, type OrderDirection } from "@/lib/api"
import { getErrorMessage } from "@/lib/form-errors"

// Peças comuns das telas de listagem: busca, cabeçalho ordenável, paginação e
// estados de carregamento, vazio e erro.

/** Campo de busca com debounce: chama onSearch 300 ms depois da última tecla. */
export function SearchInput({
  value,
  onSearch,
  placeholder,
}: {
  value: string
  onSearch: (value: string) => void
  placeholder: string
}) {
  const [text, setText] = useState(value)
  const debounced = useDebouncedValue(text)

  useEffect(() => {
    if (debounced.trim() !== value) onSearch(debounced.trim())
  }, [debounced, value, onSearch])

  return (
    <div className="relative w-full max-w-xs">
      <SearchIcon className="pointer-events-none absolute top-1/2 left-0 size-4 -translate-y-1/2 text-muted-foreground" />
      <Input
        type="search"
        value={text}
        onChange={(e) => setText(e.target.value)}
        placeholder={placeholder}
        aria-label={placeholder}
        className="pl-6"
      />
    </div>
  )
}

/** Cabeçalho de coluna que ordena a listagem ao ser clicado. */
export function SortableHead<F extends string>({
  field,
  orderField,
  orderDirection,
  onSort,
  children,
}: {
  field: F
  orderField: F
  orderDirection: OrderDirection
  onSort: (field: F) => void
  children: ReactNode
}) {
  const active = field === orderField
  const Icon = !active
    ? ChevronsUpDownIcon
    : orderDirection === "ASC"
      ? ArrowUpIcon
      : ArrowDownIcon
  return (
    <TableHead
      aria-sort={
        active
          ? orderDirection === "ASC"
            ? "ascending"
            : "descending"
          : "none"
      }
    >
      <button
        type="button"
        onClick={() => onSort(field)}
        className="inline-flex items-center gap-1 hover:text-foreground"
      >
        {children}
        <Icon className={active ? "size-3.5" : "size-3.5 opacity-40"} />
      </button>
    </TableHead>
  )
}

/** Paginação numerada. Não renderiza nada com uma página só. */
export function ListPagination({
  page,
  totalPages,
  onPageChange,
}: {
  page: number
  totalPages: number
  onPageChange: (page: number) => void
}) {
  if (totalPages <= 1) return null

  const go = (target: number) => (e: React.MouseEvent) => {
    e.preventDefault()
    if (target >= 1 && target <= totalPages && target !== page)
      onPageChange(target)
  }

  return (
    <Pagination>
      <PaginationContent>
        <PaginationItem>
          <PaginationPrevious
            href="#"
            text="Anterior"
            onClick={go(page - 1)}
            aria-disabled={page === 1}
            className={page === 1 ? "pointer-events-none opacity-50" : ""}
          />
        </PaginationItem>
        {pageWindow(page, totalPages).map((item, index) => (
          <PaginationItem key={index}>
            {item === "…" ? (
              <PaginationEllipsis />
            ) : (
              <PaginationLink
                href="#"
                isActive={item === page}
                onClick={go(item)}
              >
                {item}
              </PaginationLink>
            )}
          </PaginationItem>
        ))}
        <PaginationItem>
          <PaginationNext
            href="#"
            text="Próxima"
            onClick={go(page + 1)}
            aria-disabled={page === totalPages}
            className={
              page === totalPages ? "pointer-events-none opacity-50" : ""
            }
          />
        </PaginationItem>
      </PaginationContent>
    </Pagination>
  )
}

/** Primeira, última e vizinhas da atual, com "…" nos saltos. */
function pageWindow(page: number, total: number): (number | "…")[] {
  const pages = new Set([1, total, page - 1, page, page + 1])
  const sorted = [...pages]
    .filter((p) => p >= 1 && p <= total)
    .sort((a, b) => a - b)
  const result: (number | "…")[] = []
  sorted.forEach((p, i) => {
    if (i > 0 && p - sorted[i - 1] > 1) result.push("…")
    result.push(p)
  })
  return result
}

/** Linhas de esqueleto enquanto a primeira página carrega. */
export function TableSkeletonRows({
  columns,
  rows = 5,
}: {
  columns: number
  rows?: number
}) {
  return Array.from({ length: rows }, (_, row) => (
    <TableRow key={row}>
      {Array.from({ length: columns }, (_, col) => (
        <TableCell key={col}>
          <Skeleton className="h-4 w-full max-w-40" />
        </TableCell>
      ))}
    </TableRow>
  ))
}

/** Linha única com mensagem para listagem vazia. */
export function TableEmptyRow({
  columns,
  children,
}: {
  columns: number
  children: ReactNode
}) {
  return (
    <TableRow>
      <TableCell
        colSpan={columns}
        className="py-10 text-center text-muted-foreground"
      >
        {children}
      </TableCell>
    </TableRow>
  )
}

/** Erro de carregamento. 403 vira mensagem de permissão. */
export function QueryErrorAlert({ error }: { error: unknown }) {
  if (isApiError(error, "FORBIDDEN")) {
    return (
      <Alert variant="destructive">
        <AlertTitle>Sem permissão</AlertTitle>
        <AlertDescription>
          É preciso ser dono da organização ou ter a permissão “Gerenciar
          membros e convites”.
        </AlertDescription>
      </Alert>
    )
  }
  return (
    <Alert variant="destructive">
      <AlertTitle>Não foi possível carregar</AlertTitle>
      <AlertDescription>
        {getErrorMessage(error, {
          NOT_FOUND: "Registro não encontrado ou você não tem acesso a ele.",
        })}
      </AlertDescription>
    </Alert>
  )
}

import { MoreHorizontalIcon, UserMinusIcon } from "lucide-react"
import { useEffect, useState } from "react"
import { useParams } from "react-router"
import { toast } from "sonner"

import { ConfirmDialog } from "@/components/confirm-dialog"
import {
  ListPagination,
  QueryErrorAlert,
  SearchInput,
  SortableHead,
  TableEmptyRow,
  TableSkeletonRows,
} from "@/components/data-table"
import { Button } from "@/components/ui/button"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"
import { useListParams } from "@/hooks/use-list-params"
import {
  useDeleteOrganizationMember,
  useOrganizationMembers,
} from "@/hooks/use-organization-members"
import type {
  OrganizationMemberOrderField,
  OrganizationMemberViewModel,
} from "@/lib/api"
import { formatDate } from "@/lib/format"
import { getErrorMessage } from "@/lib/form-errors"

// ETF EAA7FDE0 — Listar membros da organização.
// ETF F6AB3509 — Remover membro da organização.
// Ambas exigem ser dono ou ter ORGANIZATION_MEMBERS_WRITE.

const ORDER_FIELDS: readonly OrganizationMemberOrderField[] = ["NAME", "EMAIL"]
const LIST_DEFAULTS = {
  orderField: "NAME" as OrganizationMemberOrderField,
  orderDirection: "ASC" as const,
  allowedFields: ORDER_FIELDS,
}
const COLUMNS = 4

export default function OrganizationMembersPage() {
  const { organizationUuid = "" } = useParams()
  const { params, update, toggleOrder } = useListParams(LIST_DEFAULTS)
  const [toRemove, setToRemove] = useState<OrganizationMemberViewModel | null>(
    null
  )

  const { data, error, isPending, isFetching } = useOrganizationMembers(
    organizationUuid,
    { ...params, query: params.query || undefined }
  )
  const deleteMember = useDeleteOrganizationMember(organizationUuid)

  // Página ficou vazia (ex.: removeu o último da página): volta uma página.
  useEffect(() => {
    if (data && data.items.length === 0 && params.page > 1 && !isFetching) {
      update({ page: Math.max(1, data.pagination.totalPages) })
    }
  }, [data, params.page, isFetching, update])

  async function confirmRemove() {
    if (!toRemove) return
    try {
      await deleteMember.mutateAsync(toRemove.uuid)
      toast.success(`${toRemove.name} foi removido da organização.`)
      setToRemove(null)
    } catch (e) {
      toast.error(
        getErrorMessage(e, {
          FORBIDDEN:
            "Não é possível remover a si mesmo, ou você não tem permissão para remover membros.",
          NOT_FOUND: "Este membro já não faz parte da organização.",
        })
      )
      setToRemove(null)
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <SearchInput
        value={params.query}
        onSearch={(query) => update({ query })}
        placeholder="Buscar por nome ou e-mail"
      />

      {error ? (
        <QueryErrorAlert error={error} />
      ) : (
        <Table>
          <TableHeader>
            <TableRow>
              <SortableHead
                field="NAME"
                orderField={params.orderField}
                orderDirection={params.orderDirection}
                onSort={toggleOrder}
              >
                Nome
              </SortableHead>
              <SortableHead
                field="EMAIL"
                orderField={params.orderField}
                orderDirection={params.orderDirection}
                onSort={toggleOrder}
              >
                E-mail
              </SortableHead>
              <TableHead>Membro desde</TableHead>
              <TableHead className="w-12">
                <span className="sr-only">Ações</span>
              </TableHead>
            </TableRow>
          </TableHeader>
          <TableBody className={isFetching ? "opacity-60" : undefined}>
            {isPending ? (
              <TableSkeletonRows columns={COLUMNS} />
            ) : data.items.length === 0 ? (
              <TableEmptyRow columns={COLUMNS}>
                {params.query
                  ? "Nenhum membro encontrado para a busca."
                  : "A organização ainda não tem membros. Convide pessoas na aba Convites."}
              </TableEmptyRow>
            ) : (
              data.items.map((member) => (
                <TableRow key={member.uuid}>
                  <TableCell className="font-medium">{member.name}</TableCell>
                  <TableCell>{member.email}</TableCell>
                  <TableCell>{formatDate(member.createdAt)}</TableCell>
                  <TableCell>
                    <DropdownMenu>
                      <DropdownMenuTrigger
                        render={
                          <Button
                            variant="ghost"
                            size="icon-sm"
                            aria-label={`Ações para ${member.name}`}
                          />
                        }
                      >
                        <MoreHorizontalIcon />
                      </DropdownMenuTrigger>
                      <DropdownMenuContent align="end">
                        <DropdownMenuItem
                          variant="destructive"
                          onClick={() => setToRemove(member)}
                        >
                          <UserMinusIcon />
                          Remover
                        </DropdownMenuItem>
                      </DropdownMenuContent>
                    </DropdownMenu>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      )}

      {data && (
        <ListPagination
          page={params.page}
          totalPages={data.pagination.totalPages}
          onPageChange={(page) => update({ page })}
        />
      )}

      <ConfirmDialog
        open={!!toRemove}
        onOpenChange={(open) => !open && setToRemove(null)}
        title="Remover membro?"
        description={
          <>
            <strong>{toRemove?.name}</strong> ({toRemove?.email}) perderá o
            acesso à organização. Para voltar, precisará de um novo convite.
          </>
        }
        confirmLabel="Remover"
        pendingLabel="Removendo..."
        pending={deleteMember.isPending}
        onConfirm={confirmRemove}
      />
    </div>
  )
}

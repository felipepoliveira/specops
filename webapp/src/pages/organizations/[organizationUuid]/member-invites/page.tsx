import { zodResolver } from "@hookform/resolvers/zod"
import {
  EyeIcon,
  MoreHorizontalIcon,
  TrashIcon,
  UserPlusIcon,
} from "lucide-react"
import { useEffect, useState } from "react"
import { Controller, useForm } from "react-hook-form"
import { Link, useParams } from "react-router"
import { toast } from "sonner"
import type { z } from "zod"

import { ConfirmDialog } from "@/components/confirm-dialog"
import {
  ListPagination,
  QueryErrorAlert,
  SearchInput,
  SortableHead,
  TableEmptyRow,
  TableSkeletonRows,
} from "@/components/data-table"
import { OrganizationMemberRoleBadges } from "@/components/organization-member-roles"
import { Alert, AlertDescription } from "@/components/ui/alert"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import { Checkbox } from "@/components/ui/checkbox"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
  FieldLegend,
  FieldSet,
} from "@/components/ui/field"
import { Input } from "@/components/ui/input"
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
  useCreateOrganizationMemberInvite,
  useDeleteOrganizationMemberInvite,
  useOrganizationMemberInvites,
} from "@/hooks/use-organization-member-invites"
import {
  isApiError,
  ORGANIZATION_MEMBER_ROLE_LABELS,
  OrganizationMemberRole,
  organizationMemberInviteSchemas,
  type OrganizationMemberInviteOrderField,
  type OrganizationMemberInviteViewModel,
} from "@/lib/api"
import { formatDate, formatDateTime, isPast } from "@/lib/format"
import { applyFieldErrors, getErrorMessage } from "@/lib/form-errors"

// ETF C1195FB5 — Listar convites da organização.
// ETF C1AD27E6 — Criar convite.
// ETF 8290984E — Excluir convite.
// Todas exigem ser dono ou ter ORGANIZATION_MEMBERS_WRITE.

const ORDER_FIELDS: readonly OrganizationMemberInviteOrderField[] = [
  "EMAIL",
  "EXPIRES_AT",
]
const LIST_DEFAULTS = {
  orderField: "EXPIRES_AT" as OrganizationMemberInviteOrderField,
  orderDirection: "DESC" as const,
  allowedFields: ORDER_FIELDS,
}
const COLUMNS = 5

export default function OrganizationMemberInvitesPage() {
  const { organizationUuid = "" } = useParams()
  const { params, update, toggleOrder } = useListParams(LIST_DEFAULTS)
  const [toDelete, setToDelete] =
    useState<OrganizationMemberInviteViewModel | null>(null)

  const { data, error, isPending, isFetching } = useOrganizationMemberInvites(
    organizationUuid,
    { ...params, query: params.query || undefined }
  )
  const deleteInvite = useDeleteOrganizationMemberInvite(organizationUuid)

  // Página ficou vazia (ex.: excluiu o último da página): volta uma página.
  useEffect(() => {
    if (data && data.items.length === 0 && params.page > 1 && !isFetching) {
      update({ page: Math.max(1, data.pagination.totalPages) })
    }
  }, [data, params.page, isFetching, update])

  async function confirmDelete() {
    if (!toDelete) return
    try {
      await deleteInvite.mutateAsync(toDelete.uuid)
      toast.success(`Convite para ${toDelete.email} excluído.`)
    } catch (e) {
      toast.error(
        getErrorMessage(e, {
          FORBIDDEN: "Você não tem permissão para excluir convites.",
          NOT_FOUND: "Este convite já foi excluído ou aceito.",
        })
      )
    } finally {
      setToDelete(null)
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <SearchInput
          value={params.query}
          onSearch={(query) => update({ query })}
          placeholder="Buscar por e-mail"
        />
        <CreateInviteDialog organizationUuid={organizationUuid} />
      </div>

      {error ? (
        <QueryErrorAlert error={error} />
      ) : (
        <Table>
          <TableHeader>
            <TableRow>
              <SortableHead
                field="EMAIL"
                orderField={params.orderField}
                orderDirection={params.orderDirection}
                onSort={toggleOrder}
              >
                E-mail
              </SortableHead>
              <TableHead>Permissões</TableHead>
              <SortableHead
                field="EXPIRES_AT"
                orderField={params.orderField}
                orderDirection={params.orderDirection}
                onSort={toggleOrder}
              >
                Expira em
              </SortableHead>
              <TableHead>Enviado em</TableHead>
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
                  ? "Nenhum convite encontrado para a busca."
                  : "Nenhum convite pendente."}
              </TableEmptyRow>
            ) : (
              data.items.map((invite) => (
                <TableRow key={invite.uuid}>
                  <TableCell className="font-medium">
                    <Link to={invite.uuid} className="hover:underline">
                      {invite.email}
                    </Link>
                  </TableCell>
                  <TableCell>
                    <OrganizationMemberRoleBadges roles={invite.roles} />
                  </TableCell>
                  <TableCell>
                    <div className="flex items-center gap-2">
                      {formatDateTime(invite.expiresAt)}
                      {isPast(invite.expiresAt) && (
                        <Badge variant="destructive">Expirado</Badge>
                      )}
                    </div>
                  </TableCell>
                  <TableCell>{formatDate(invite.createdAt)}</TableCell>
                  <TableCell>
                    <DropdownMenu>
                      <DropdownMenuTrigger
                        render={
                          <Button
                            variant="ghost"
                            size="icon-sm"
                            aria-label={`Ações para o convite de ${invite.email}`}
                          />
                        }
                      >
                        <MoreHorizontalIcon />
                      </DropdownMenuTrigger>
                      <DropdownMenuContent align="end">
                        <DropdownMenuItem render={<Link to={invite.uuid} />}>
                          <EyeIcon />
                          Ver detalhes
                        </DropdownMenuItem>
                        <DropdownMenuItem
                          variant="destructive"
                          onClick={() => setToDelete(invite)}
                        >
                          <TrashIcon />
                          Excluir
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
        open={!!toDelete}
        onOpenChange={(open) => !open && setToDelete(null)}
        title="Excluir convite?"
        description={
          <>
            O link enviado para <strong>{toDelete?.email}</strong> deixará de
            funcionar.
          </>
        }
        confirmLabel="Excluir"
        pendingLabel="Excluindo..."
        pending={deleteInvite.isPending}
        onConfirm={confirmDelete}
      />
    </div>
  )
}

// ---------------------------------------------------------------------------
// Criar convite
// ---------------------------------------------------------------------------

const createSchema = organizationMemberInviteSchemas.create
type CreateForm = z.infer<typeof createSchema>
const ALL_ROLES = Object.values(OrganizationMemberRole)

function CreateInviteDialog({
  organizationUuid,
}: {
  organizationUuid: string
}) {
  const [open, setOpen] = useState(false)
  const createInvite = useCreateOrganizationMemberInvite(organizationUuid)
  const form = useForm<CreateForm>({
    resolver: zodResolver(createSchema),
    defaultValues: { email: "", roles: [] },
  })
  const { errors, isSubmitting } = form.formState

  function changeOpen(next: boolean) {
    if (isSubmitting) return
    setOpen(next)
    if (!next) form.reset()
  }

  async function onSubmit(values: CreateForm) {
    try {
      const invite = await createInvite.mutateAsync(values)
      toast.success(`Convite enviado para ${invite.email}.`)
      setOpen(false)
      form.reset()
    } catch (error) {
      if (isApiError(error, "CONFLICT")) {
        form.setError("email", {
          message:
            "Este e-mail já tem um convite ou já faz parte da organização.",
        })
        return
      }
      if (applyFieldErrors(error, form.setError, ["email", "roles"])) return
      form.setError("root", {
        message: getErrorMessage(error, {
          FORBIDDEN: "Você não tem permissão para convidar membros.",
          NOT_FOUND: "Organização não encontrada.",
        }),
      })
    }
  }

  return (
    <Dialog open={open} onOpenChange={changeOpen}>
      <DialogTrigger render={<Button />}>
        <UserPlusIcon data-icon="inline-start" />
        Convidar membro
      </DialogTrigger>
      <DialogContent>
        <form
          onSubmit={form.handleSubmit(onSubmit)}
          noValidate
          className="flex flex-col gap-6"
        >
          <DialogHeader>
            <DialogTitle>Convidar membro</DialogTitle>
            <DialogDescription>
              Enviaremos um link por e-mail. O convite vale por 7 dias.
            </DialogDescription>
          </DialogHeader>
          <FieldGroup>
            {errors.root && (
              <Alert variant="destructive">
                <AlertDescription>{errors.root.message}</AlertDescription>
              </Alert>
            )}
            <Field data-invalid={!!errors.email}>
              <FieldLabel htmlFor="invite-email">E-mail</FieldLabel>
              <Input
                id="invite-email"
                type="email"
                autoFocus
                maxLength={255}
                aria-invalid={!!errors.email}
                {...form.register("email")}
              />
              <FieldError errors={[errors.email]} />
            </Field>

            <Controller
              control={form.control}
              name="roles"
              render={({ field }) => (
                <FieldSet>
                  <FieldLegend variant="label">Permissões</FieldLegend>
                  <FieldDescription>
                    Sem nenhuma marcada, o membro só participa da organização.
                  </FieldDescription>
                  <FieldGroup className="gap-3">
                    {ALL_ROLES.map((role) => (
                      <Field key={role} orientation="horizontal">
                        <Checkbox
                          id={`role-${role}`}
                          checked={field.value.includes(role)}
                          onCheckedChange={(checked) =>
                            field.onChange(
                              checked
                                ? [...field.value, role]
                                : field.value.filter((r) => r !== role)
                            )
                          }
                        />
                        <FieldLabel htmlFor={`role-${role}`}>
                          {ORGANIZATION_MEMBER_ROLE_LABELS[role]}
                        </FieldLabel>
                      </Field>
                    ))}
                  </FieldGroup>
                  <FieldError errors={[errors.roles]} />
                </FieldSet>
              )}
            />
          </FieldGroup>
          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={() => changeOpen(false)}
              disabled={isSubmitting}
            >
              Cancelar
            </Button>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting ? "Enviando..." : "Enviar convite"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}

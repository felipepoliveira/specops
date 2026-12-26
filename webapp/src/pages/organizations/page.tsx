import { zodResolver } from "@hookform/resolvers/zod"
import { PlusIcon } from "lucide-react"
import { useEffect, useMemo, useState } from "react"
import { useForm } from "react-hook-form"
import { Link, useNavigate, useSearchParams } from "react-router"
import { toast } from "sonner"
import type { z } from "zod"

import { PageHeader } from "@/components/app-layout"
import {
  ListPagination,
  QueryErrorAlert,
  SearchInput,
  SortableHead,
  TableEmptyRow,
  TableSkeletonRows,
} from "@/components/data-table"
import { Alert, AlertDescription } from "@/components/ui/alert"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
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
  Field,
  FieldError,
  FieldGroup,
  FieldLabel,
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
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs"
import { useListParams } from "@/hooks/use-list-params"
import {
  useCreateOrganization,
  useMyOrganizations,
  useMyOrganizationsCounts,
} from "@/hooks/use-organizations"
import {
  isApiError,
  organizationSchemas,
  UserOrganizationRole,
  type OrganizationOrderField,
  type OrganizationViewModel,
} from "@/lib/api"
import { formatDate } from "@/lib/format"
import { applyFieldErrors, getErrorMessage } from "@/lib/form-errors"

// ETF 6B76B398 — Listar organizações do ator (dono ou membro).
// ETF 95634EE1 — Criar organização.
//
// Modo de exibição, decidido pela paginação sem filtros (useMyOrganizationsCounts):
// - lista única: dono e membro cabem cada um em uma página. As duas listagens
//   são buscadas e unidas, com uma coluna "Papel";
// - abas "Sou dono" / "Sou membro": dono ou membro tem mais de uma página.
// A decisão não considera a busca, para a tela não trocar de modo ao digitar.

const ORDER_FIELDS: readonly OrganizationOrderField[] = ["NAME"]
const LIST_DEFAULTS = {
  orderField: "NAME" as OrganizationOrderField,
  orderDirection: "ASC" as const,
  allowedFields: ORDER_FIELDS,
}

type ListParams = ReturnType<typeof useListParams<OrganizationOrderField>>

export default function OrganizationsPage() {
  const counts = useMyOrganizationsCounts()
  const list = useListParams(LIST_DEFAULTS)

  const unified =
    counts.data &&
    counts.data.owner.totalPages <= 1 &&
    counts.data.member.totalPages <= 1

  return (
    <>
      <PageHeader
        title="Organizações"
        description="Organizações das quais você é dono ou membro."
        actions={<CreateOrganizationDialog />}
      />

      {counts.error ? (
        <QueryErrorAlert error={counts.error} />
      ) : !counts.data ? (
        <OrganizationsTable
          list={list}
          showRole={false}
          items={undefined}
          isFetching={false}
          emptyMessage=""
        />
      ) : unified ? (
        <UnifiedOrganizations list={list} />
      ) : (
        <TabbedOrganizations list={list} />
      )}
    </>
  )
}

// ---------------------------------------------------------------------------
// Lista única (poucas organizações)
// ---------------------------------------------------------------------------

type RoleTaggedOrganization = OrganizationViewModel & {
  role: UserOrganizationRole
}

function UnifiedOrganizations({ list }: { list: ListParams }) {
  const { params, update } = list
  const filters = {
    query: params.query || undefined,
    orderField: params.orderField,
    orderDirection: params.orderDirection,
  }
  const owner = useMyOrganizations({
    role: UserOrganizationRole.OWNER,
    ...filters,
  })
  const member = useMyOrganizations({
    role: UserOrganizationRole.MEMBER,
    ...filters,
  })

  // Cada listagem já vem ordenada; a união precisa ser reordenada.
  const items = useMemo<RoleTaggedOrganization[] | undefined>(() => {
    if (!owner.data || !member.data) return undefined
    const direction = params.orderDirection === "ASC" ? 1 : -1
    return [
      ...owner.data.items.map((org) => ({
        ...org,
        role: UserOrganizationRole.OWNER,
      })),
      ...member.data.items.map((org) => ({
        ...org,
        role: UserOrganizationRole.MEMBER,
      })),
    ].sort(
      (a, b) =>
        direction *
        a.name.localeCompare(b.name, "pt-BR", { sensitivity: "base" })
    )
  }, [owner.data, member.data, params.orderDirection])

  const error = owner.error ?? member.error

  return (
    <div className="flex flex-col gap-4">
      <div className="flex justify-end">
        <SearchInput
          value={params.query}
          onSearch={(query) => update({ query })}
          placeholder="Buscar por nome"
        />
      </div>
      {error ? (
        <QueryErrorAlert error={error} />
      ) : (
        <OrganizationsTable
          list={list}
          showRole
          items={items}
          isFetching={owner.isFetching || member.isFetching}
          emptyMessage={
            params.query
              ? "Nenhuma organização encontrada para a busca."
              : "Você ainda não participa de nenhuma organização. Crie a primeira ou aceite um convite."
          }
        />
      )}
    </div>
  )
}

// ---------------------------------------------------------------------------
// Abas (muitas organizações)
// ---------------------------------------------------------------------------

function TabbedOrganizations({ list }: { list: ListParams }) {
  const { params, update } = list
  const [searchParams, setSearchParams] = useSearchParams()
  const role =
    searchParams.get("role") === UserOrganizationRole.MEMBER
      ? UserOrganizationRole.MEMBER
      : UserOrganizationRole.OWNER

  const { data, error, isFetching } = useMyOrganizations({
    role,
    ...params,
    query: params.query || undefined,
  })

  // Página ficou vazia (ex.: busca mudou o total): volta para a última válida.
  useEffect(() => {
    if (data && data.items.length === 0 && params.page > 1 && !isFetching) {
      update({ page: Math.max(1, data.pagination.totalPages) })
    }
  }, [data, params.page, isFetching, update])

  function changeRole(next: UserOrganizationRole) {
    setSearchParams(
      (current) => {
        const sp = new URLSearchParams(current)
        sp.set("role", next)
        sp.delete("page")
        return sp
      },
      { replace: true }
    )
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <Tabs
          value={role}
          onValueChange={(value) => changeRole(value as UserOrganizationRole)}
        >
          <TabsList>
            <TabsTrigger value={UserOrganizationRole.OWNER}>
              Sou dono
            </TabsTrigger>
            <TabsTrigger value={UserOrganizationRole.MEMBER}>
              Sou membro
            </TabsTrigger>
          </TabsList>
        </Tabs>
        <SearchInput
          value={params.query}
          onSearch={(query) => update({ query })}
          placeholder="Buscar por nome"
        />
      </div>

      {error ? (
        <QueryErrorAlert error={error} />
      ) : (
        <OrganizationsTable
          list={list}
          showRole={false}
          items={data?.items}
          isFetching={isFetching}
          emptyMessage={
            params.query
              ? "Nenhuma organização encontrada para a busca."
              : role === UserOrganizationRole.OWNER
                ? "Você ainda não criou nenhuma organização."
                : "Você ainda não é membro de nenhuma organização."
          }
        />
      )}

      {data && (
        <ListPagination
          page={params.page}
          totalPages={data.pagination.totalPages}
          onPageChange={(page) => update({ page })}
        />
      )}
    </div>
  )
}

// ---------------------------------------------------------------------------
// Tabela (comum aos dois modos)
// ---------------------------------------------------------------------------

const ROLE_LABELS: Record<UserOrganizationRole, string> = {
  OWNER: "Dono",
  MEMBER: "Membro",
}

function OrganizationsTable({
  list,
  showRole,
  items,
  isFetching,
  emptyMessage,
}: {
  list: ListParams
  showRole: boolean
  /** undefined = carregando */
  items: (OrganizationViewModel & { role?: UserOrganizationRole })[] | undefined
  isFetching: boolean
  emptyMessage: string
}) {
  const { params, toggleOrder } = list
  const columns = showRole ? 4 : 3

  return (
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
          {showRole && <TableHead>Papel</TableHead>}
          <TableHead>Dono</TableHead>
          <TableHead>Criada em</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody className={isFetching ? "opacity-60" : undefined}>
        {!items ? (
          <TableSkeletonRows columns={columns} />
        ) : items.length === 0 ? (
          <TableEmptyRow columns={columns}>{emptyMessage}</TableEmptyRow>
        ) : (
          items.map((org) => (
            <TableRow key={org.uuid}>
              <TableCell className="font-medium">
                <Link
                  to={`/organizations/${org.uuid}`}
                  className="hover:underline"
                >
                  {org.name}
                </Link>
              </TableCell>
              {showRole && (
                <TableCell>
                  {org.role && (
                    <Badge
                      variant={
                        org.role === UserOrganizationRole.OWNER
                          ? "default"
                          : "secondary"
                      }
                    >
                      {ROLE_LABELS[org.role]}
                    </Badge>
                  )}
                </TableCell>
              )}
              <TableCell>
                <div className="flex flex-col">
                  <span>{org.owner.name}</span>
                  <span className="text-xs text-muted-foreground">
                    {org.owner.email}
                  </span>
                </div>
              </TableCell>
              <TableCell>{formatDate(org.createdAt)}</TableCell>
            </TableRow>
          ))
        )}
      </TableBody>
    </Table>
  )
}

// ---------------------------------------------------------------------------
// Criar organização
// ---------------------------------------------------------------------------

const createSchema = organizationSchemas.create
type CreateForm = z.infer<typeof createSchema>

function CreateOrganizationDialog() {
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)
  const createOrganization = useCreateOrganization()
  const form = useForm<CreateForm>({
    resolver: zodResolver(createSchema),
    defaultValues: { name: "" },
  })
  const { errors, isSubmitting } = form.formState

  function changeOpen(next: boolean) {
    if (isSubmitting) return
    setOpen(next)
    if (!next) form.reset()
  }

  async function onSubmit(values: CreateForm) {
    try {
      const org = await createOrganization.mutateAsync(values)
      toast.success(`Organização “${org.name}” criada.`)
      setOpen(false)
      form.reset()
      navigate(`/organizations/${org.uuid}`)
    } catch (error) {
      if (isApiError(error, "CONFLICT")) {
        form.setError("name", {
          message: "Você já tem uma organização com este nome.",
        })
        return
      }
      if (applyFieldErrors(error, form.setError, ["name"])) return
      form.setError("root", {
        message: getErrorMessage(error, {
          FORBIDDEN: "Você atingiu o limite de 10 organizações.",
        }),
      })
    }
  }

  return (
    <Dialog open={open} onOpenChange={changeOpen}>
      <DialogTrigger render={<Button />}>
        <PlusIcon data-icon="inline-start" />
        Nova organização
      </DialogTrigger>
      <DialogContent>
        <form
          onSubmit={form.handleSubmit(onSubmit)}
          noValidate
          className="flex flex-col gap-6"
        >
          <DialogHeader>
            <DialogTitle>Nova organização</DialogTitle>
            <DialogDescription>
              Você será o dono da organização.
            </DialogDescription>
          </DialogHeader>
          <FieldGroup>
            {errors.root && (
              <Alert variant="destructive">
                <AlertDescription>{errors.root.message}</AlertDescription>
              </Alert>
            )}
            <Field data-invalid={!!errors.name}>
              <FieldLabel htmlFor="organization-name">Nome</FieldLabel>
              <Input
                id="organization-name"
                autoFocus
                maxLength={80}
                aria-invalid={!!errors.name}
                {...form.register("name")}
              />
              <FieldError errors={[errors.name]} />
            </Field>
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
              {isSubmitting ? "Criando..." : "Criar organização"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}

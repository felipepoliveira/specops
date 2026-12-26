import { ChevronLeftIcon, TrashIcon } from "lucide-react"
import { useState } from "react"
import { Link, useNavigate, useParams } from "react-router"
import { toast } from "sonner"

import { ConfirmDialog } from "@/components/confirm-dialog"
import { QueryErrorAlert } from "@/components/data-table"
import { OrganizationMemberRoleBadges } from "@/components/organization-member-roles"
import { Badge } from "@/components/ui/badge"
import { Button } from "@/components/ui/button"
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card"
import { Skeleton } from "@/components/ui/skeleton"
import {
  useDeleteOrganizationMemberInvite,
  useOrganizationMemberInvite,
} from "@/hooks/use-organization-member-invites"
import { formatDateTime, isPast } from "@/lib/format"
import { getErrorMessage } from "@/lib/form-errors"

// ETF C1195FB5 — Ver convite. ETF 8290984E — Excluir convite.

export default function OrganizationMemberInvitePage() {
  const { organizationUuid = "", inviteUuid = "" } = useParams()
  const navigate = useNavigate()
  const [confirming, setConfirming] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const {
    data: invite,
    error,
    isPending,
  } = useOrganizationMemberInvite(inviteUuid, !deleting)
  const deleteInvite = useDeleteOrganizationMemberInvite(organizationUuid)
  const listPath = `/organizations/${organizationUuid}/member-invites`

  async function confirmDelete() {
    if (!invite) return
    setDeleting(true)
    try {
      await deleteInvite.mutateAsync(invite.uuid)
      toast.success(`Convite para ${invite.email} excluído.`)
      navigate(listPath, { replace: true })
    } catch (e) {
      toast.error(
        getErrorMessage(e, {
          FORBIDDEN: "Você não tem permissão para excluir convites.",
          NOT_FOUND: "Este convite já foi excluído ou aceito.",
        })
      )
      setDeleting(false)
      setConfirming(false)
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <Link
        to={listPath}
        className="inline-flex w-fit items-center gap-1 text-sm text-muted-foreground hover:text-foreground"
      >
        <ChevronLeftIcon className="size-4" />
        Convites
      </Link>

      {error ? (
        <QueryErrorAlert error={error} />
      ) : (
        <Card className="max-w-xl">
          <CardHeader>
            <CardTitle>
              {isPending ? <Skeleton className="h-5 w-48" /> : invite.email}
            </CardTitle>
            <CardDescription>Convite de membro da organização</CardDescription>
          </CardHeader>
          <CardContent>
            {isPending ? (
              <div className="flex flex-col gap-3">
                <Skeleton className="h-4 w-64" />
                <Skeleton className="h-4 w-40" />
                <Skeleton className="h-4 w-40" />
              </div>
            ) : (
              <dl className="grid grid-cols-[auto_1fr] gap-x-6 gap-y-3 text-sm">
                <dt className="text-muted-foreground">Permissões</dt>
                <dd>
                  <OrganizationMemberRoleBadges roles={invite.roles} />
                </dd>
                <dt className="text-muted-foreground">Enviado em</dt>
                <dd>{formatDateTime(invite.createdAt)}</dd>
                <dt className="text-muted-foreground">Expira em</dt>
                <dd className="flex items-center gap-2">
                  {formatDateTime(invite.expiresAt)}
                  {isPast(invite.expiresAt) && (
                    <Badge variant="destructive">Expirado</Badge>
                  )}
                </dd>
              </dl>
            )}
          </CardContent>
          {invite && (
            <CardFooter>
              <Button variant="destructive" onClick={() => setConfirming(true)}>
                <TrashIcon data-icon="inline-start" />
                Excluir convite
              </Button>
            </CardFooter>
          )}
        </Card>
      )}

      <ConfirmDialog
        open={confirming}
        onOpenChange={setConfirming}
        title="Excluir convite?"
        description={
          <>
            O link enviado para <strong>{invite?.email}</strong> deixará de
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

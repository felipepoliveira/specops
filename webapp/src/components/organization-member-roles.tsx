import { Badge } from "@/components/ui/badge"
import {
  ORGANIZATION_MEMBER_ROLE_LABELS,
  type OrganizationMemberRole,
} from "@/lib/api"

/** Permissões de membro como badges; "Sem permissões" se a lista for vazia. */
export function OrganizationMemberRoleBadges({
  roles,
}: {
  roles: OrganizationMemberRole[]
}) {
  if (roles.length === 0) {
    return <span className="text-muted-foreground">Sem permissões</span>
  }
  return (
    <div className="flex flex-wrap gap-1">
      {roles.map((role) => (
        <Badge key={role} variant="outline">
          {ORGANIZATION_MEMBER_ROLE_LABELS[role]}
        </Badge>
      ))}
    </div>
  )
}

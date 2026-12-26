import { ChevronLeftIcon } from "lucide-react"
import { Link, NavLink, Outlet, useParams } from "react-router"

import { useCachedOrganization } from "@/hooks/use-organizations"
import { cn } from "@/lib/utils"

/**
 * Moldura das rotas /organizations/:organizationUuid/*: nome da organização e
 * abas Membros / Convites.
 *
 * O nome vem do cache da listagem: o backend não tem endpoint para buscar uma
 * organização pelo uuid. Acessando direto pela URL, mostra "Organização".
 */
export default function OrganizationLayout() {
  const { organizationUuid = "" } = useParams()
  const organization = useCachedOrganization(organizationUuid)

  const tabClass = ({ isActive }: { isActive: boolean }) =>
    cn(
      "-mb-px border-b-2 px-1 pb-2 text-sm",
      isActive
        ? "border-foreground font-medium text-foreground"
        : "border-transparent text-muted-foreground hover:text-foreground"
    )

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-col gap-2">
        <Link
          to="/organizations"
          className="inline-flex w-fit items-center gap-1 text-sm text-muted-foreground hover:text-foreground"
        >
          <ChevronLeftIcon className="size-4" />
          Organizações
        </Link>
        <h1 className="text-2xl font-semibold tracking-tight">
          {organization?.name ?? "Organização"}
        </h1>
        {organization && (
          <p className="text-sm text-muted-foreground">
            Dono: {organization.owner.name} ({organization.owner.email})
          </p>
        )}
      </div>

      <nav className="flex gap-6 border-b" aria-label="Seções da organização">
        <NavLink to="members" className={tabClass}>
          Membros
        </NavLink>
        <NavLink to="member-invites" className={tabClass}>
          Convites
        </NavLink>
      </nav>

      <Outlet />
    </div>
  )
}

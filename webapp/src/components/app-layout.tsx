import { LogOutIcon } from "lucide-react"
import { NavLink, Outlet } from "react-router"

import { Button } from "@/components/ui/button"
import { authApi } from "@/lib/api"
import { cn } from "@/lib/utils"

/** Moldura das telas autenticadas: cabeçalho com navegação e Sair. */
export function AppLayout() {
  return (
    <div className="flex min-h-svh flex-col">
      <header className="border-b">
        <div className="mx-auto flex h-14 w-full max-w-6xl items-center gap-6 px-6">
          <NavLink to="/" className="font-semibold tracking-tight">
            SpecOps
          </NavLink>
          <nav className="flex flex-1 items-center gap-4 text-sm">
            <NavLink
              to="/organizations"
              className={({ isActive }) =>
                cn(
                  "text-muted-foreground hover:text-foreground",
                  isActive && "font-medium text-foreground"
                )
              }
            >
              Organizações
            </NavLink>
          </nav>
          <Button variant="ghost" size="sm" onClick={() => authApi.logout()}>
            <LogOutIcon data-icon="inline-start" />
            Sair
          </Button>
        </div>
      </header>
      <main className="mx-auto w-full max-w-6xl flex-1 px-6 py-8">
        <Outlet />
      </main>
    </div>
  )
}

/** Título e ações no topo de uma página do AppLayout. */
export function PageHeader({
  title,
  description,
  actions,
}: {
  title: string
  description?: string
  actions?: React.ReactNode
}) {
  return (
    <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
      <div className="flex flex-col gap-1">
        <h1 className="text-2xl font-semibold tracking-tight">{title}</h1>
        {description && (
          <p className="text-sm text-muted-foreground">{description}</p>
        )}
      </div>
      {actions && <div className="flex gap-2">{actions}</div>}
    </div>
  )
}

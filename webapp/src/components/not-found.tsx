import { Link } from "react-router"

import { Button } from "@/components/ui/button"

export function NotFound() {
  return (
    <div className="flex min-h-svh flex-col items-center justify-center gap-4 p-6 text-center">
      <h1 className="text-2xl font-semibold">Página não encontrada</h1>
      <p className="text-sm text-muted-foreground">
        O endereço acessado não existe.
      </p>
      <Button nativeButton={false} render={<Link to="/" />}>
        Voltar ao início
      </Button>
    </div>
  )
}

import { CircleCheckIcon, ExternalLinkIcon, MailOpenIcon } from "lucide-react"
import { useState } from "react"
import { Link, useLocation, useNavigate, useSearchParams } from "react-router"
import { toast } from "sonner"

import { AuthLayout } from "@/components/auth-layout"
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { useSession } from "@/hooks/use-session"
import {
  ApiError,
  authApi,
  getSession,
  isApiError,
  organizationMembersApi,
} from "@/lib/api"
import { getErrorMessage } from "@/lib/form-errors"

// ETF B8BA4312 — Ingresso em organização através de convite.
// Link do e-mail: {web-app-url}/organization-invite?id=<uuid>&token=<token>
// (OrganizationMemberInviteMail.kt). Só o token é enviado ao backend; o id não
// é usado porque ver o convite (C1195FB5) exige ser dono/gestor da organização.
//
// Sem sessão, o convidado pode criar a conta em outra aba (sem perder este
// link) ou ir para o login, que volta para cá. A sessão é compartilhada entre
// abas: ao entrar na outra aba, esta página muda sozinha para o estado logado.

export default function OrganizationInvitePage() {
  const session = useSession()
  const [searchParams] = useSearchParams()
  const token = searchParams.get("token")

  if (!token) {
    return (
      <AuthLayout title="Convite inválido">
        <Alert variant="destructive">
          <AlertTitle>Link incompleto</AlertTitle>
          <AlertDescription>
            O link do convite está incompleto. Abra novamente o link recebido
            por e-mail.
          </AlertDescription>
        </Alert>
      </AuthLayout>
    )
  }

  return session ? <AcceptInvite token={token} /> : <SignInRequired />
}

// ---------------------------------------------------------------------------
// Estado: não logado
// ---------------------------------------------------------------------------

function SignInRequired() {
  const navigate = useNavigate()
  const location = useLocation()

  function alreadyHaveAccount() {
    // Se entrou em outra aba, a sessão já existe: useSession re-renderiza a
    // página no estado logado. Senão, vai para o login e volta ao convite.
    if (getSession()) return
    const redirect = location.pathname + location.search
    navigate(`/login?redirect=${encodeURIComponent(redirect)}`)
  }

  return (
    <AuthLayout
      title="Você foi convidado"
      description="Para entrar na organização, acesse sua conta SpecOps com o e-mail que recebeu o convite."
    >
      <div className="flex flex-col gap-6">
        <Alert>
          <MailOpenIcon />
          <AlertTitle>Ainda não tem conta?</AlertTitle>
          <AlertDescription>
            Crie a conta em uma nova aba usando o e-mail do convite. Depois de
            entrar, volte a esta aba para aceitar o convite.
          </AlertDescription>
        </Alert>
        <div className="flex flex-col gap-2">
          <Button
            nativeButton={false}
            render={
              <a
                href="/create-account"
                target="_blank"
                rel="noopener noreferrer"
              />
            }
          >
            Criar conta
            <ExternalLinkIcon data-icon="inline-end" />
          </Button>
          <Button variant="outline" onClick={alreadyHaveAccount}>
            Já tenho uma conta
          </Button>
        </div>
      </div>
    </AuthLayout>
  )
}

// ---------------------------------------------------------------------------
// Estado: logado
// ---------------------------------------------------------------------------

type Outcome =
  | { kind: "accepted" }
  | { kind: "invalid-invite" }
  | { kind: "wrong-account"; reason: string | null }
  | { kind: "already-member" }

function AcceptInvite({ token }: { token: string }) {
  const [submitting, setSubmitting] = useState(false)
  const [outcome, setOutcome] = useState<Outcome | null>(null)
  const [error, setError] = useState<string | null>(null)

  async function accept() {
    setSubmitting(true)
    setError(null)
    try {
      await organizationMembersApi.createOrganizationMemberByInviteToken({
        token,
      })
      setOutcome({ kind: "accepted" })
    } catch (e) {
      if (isApiError(e, "INVALID_CREDENTIALS"))
        return setOutcome({ kind: "invalid-invite" })
      if (isApiError(e, "FORBIDDEN"))
        return setOutcome({ kind: "wrong-account", reason: e.reason })
      if (isApiError(e, "CONFLICT"))
        return setOutcome({ kind: "already-member" })
      if (e instanceof ApiError && e.status === 401 && !e.code) {
        // sessão expirou e não pôde ser renovada: a página volta sozinha ao
        // estado "não logado", porque a sessão local foi apagada
        toast.error("Sua sessão expirou. Entre novamente.")
        return
      }
      setError(getErrorMessage(e))
    } finally {
      setSubmitting(false)
    }
  }

  if (outcome?.kind === "accepted") {
    return (
      <AuthLayout title="Convite aceito">
        <div className="flex flex-col gap-6">
          <Alert>
            <CircleCheckIcon />
            <AlertTitle>Bem-vindo à organização</AlertTitle>
            <AlertDescription>
              Você agora é membro da organização, com as permissões definidas no
              convite.
            </AlertDescription>
          </Alert>
          <Button nativeButton={false} render={<Link to="/" replace />}>
            Ir para o início
          </Button>
        </div>
      </AuthLayout>
    )
  }

  if (outcome?.kind === "invalid-invite") {
    return (
      <AuthLayout title="Convite indisponível">
        <div className="flex flex-col gap-6">
          <Alert variant="destructive">
            <AlertTitle>Convite inválido ou expirado</AlertTitle>
            <AlertDescription>
              Este convite expirou ou foi cancelado. Peça um novo convite a quem
              administra a organização.
            </AlertDescription>
          </Alert>
          <Button
            variant="outline"
            nativeButton={false}
            render={<Link to="/" replace />}
          >
            Ir para o início
          </Button>
        </div>
      </AuthLayout>
    )
  }

  if (outcome?.kind === "already-member") {
    return (
      <AuthLayout title="Convite">
        <div className="flex flex-col gap-6">
          <Alert>
            <AlertTitle>Você já faz parte desta organização</AlertTitle>
            <AlertDescription>
              Sua conta já é dona ou membro da organização do convite.
            </AlertDescription>
          </Alert>
          <Button nativeButton={false} render={<Link to="/" replace />}>
            Ir para o início
          </Button>
        </div>
      </AuthLayout>
    )
  }

  return (
    <AuthLayout
      title="Aceitar convite"
      description="Você foi convidado para participar de uma organização no SpecOps."
    >
      <div className="flex flex-col gap-6">
        {outcome?.kind === "wrong-account" && (
          <Alert variant="destructive">
            <AlertTitle>Este convite é para outro e-mail</AlertTitle>
            <AlertDescription>
              O e-mail da conta conectada não é o mesmo do convite. Saia e entre
              com a conta do e-mail convidado.
            </AlertDescription>
          </Alert>
        )}
        {error && (
          <Alert variant="destructive">
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}
        <div className="flex flex-col gap-2">
          <Button onClick={accept} disabled={submitting}>
            {submitting ? "Aceitando..." : "Aceitar convite"}
          </Button>
          <Button
            variant="ghost"
            onClick={() => authApi.logout()}
            disabled={submitting}
          >
            Entrar com outra conta
          </Button>
        </div>
      </div>
    </AuthLayout>
  )
}

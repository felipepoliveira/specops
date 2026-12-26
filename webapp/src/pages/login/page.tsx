import { zodResolver } from "@hookform/resolvers/zod"
import { useForm } from "react-hook-form"
import {
  Link,
  Navigate,
  useLocation,
  useNavigate,
  useSearchParams,
} from "react-router"
import type { z } from "zod"

import { AuthLayout } from "@/components/auth-layout"
import { safeRedirect } from "@/components/require-auth"
import { Alert, AlertDescription } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import {
  Field,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@/components/ui/field"
import { Input } from "@/components/ui/input"
import { useSession } from "@/hooks/use-session"
import { authApi, authSchemas } from "@/lib/api"
import { applyFieldErrors, getErrorMessage } from "@/lib/form-errors"

// ETF 6358B316 — Login de Usuário Padrão com e-mail e senha.

const schema = authSchemas.authenticateWithEmailAndPassword
type LoginForm = z.infer<typeof schema>

export default function LoginPage() {
  const session = useSession()
  const navigate = useNavigate()
  const location = useLocation()
  const [searchParams] = useSearchParams()
  const redirectTo = safeRedirect(searchParams.get("redirect"))

  // e-mail pré-preenchido vindo do cadastro
  const prefilledEmail = (location.state as { email?: string } | null)?.email

  const form = useForm<LoginForm>({
    resolver: zodResolver(schema),
    defaultValues: { email: prefilledEmail ?? "", password: "" },
  })
  const { errors, isSubmitting } = form.formState

  if (session) return <Navigate to={redirectTo} replace />

  async function onSubmit(values: LoginForm) {
    try {
      await authApi.loginWithEmailAndPassword(values)
      navigate(redirectTo, { replace: true })
    } catch (error) {
      if (applyFieldErrors(error, form.setError, ["email", "password"])) return
      form.setError("root", {
        message: getErrorMessage(error, {
          // e-mail inexistente e senha incorreta retornam o mesmo NOT_FOUND
          NOT_FOUND: "E-mail ou senha incorretos.",
        }),
      })
      form.resetField("password")
    }
  }

  return (
    <AuthLayout
      title="Entrar"
      description="Acesse sua conta com e-mail e senha."
      footer={
        <span>
          Não tem uma conta?{" "}
          <Link
            to="/create-account"
            className="font-medium text-foreground underline underline-offset-4"
          >
            Criar conta
          </Link>
        </span>
      }
    >
      <form onSubmit={form.handleSubmit(onSubmit)} noValidate>
        <FieldGroup>
          {errors.root && (
            <Alert variant="destructive">
              <AlertDescription>{errors.root.message}</AlertDescription>
            </Alert>
          )}

          <Field data-invalid={!!errors.email}>
            <FieldLabel htmlFor="email">E-mail</FieldLabel>
            <Input
              id="email"
              type="email"
              autoComplete="email"
              autoFocus={!prefilledEmail}
              aria-invalid={!!errors.email}
              {...form.register("email")}
            />
            <FieldError errors={[errors.email]} />
          </Field>

          <Field data-invalid={!!errors.password}>
            <FieldLabel htmlFor="password">Senha</FieldLabel>
            <Input
              id="password"
              type="password"
              autoComplete="current-password"
              autoFocus={!!prefilledEmail}
              aria-invalid={!!errors.password}
              {...form.register("password")}
            />
            <FieldError errors={[errors.password]} />
          </Field>

          <Button type="submit" disabled={isSubmitting} className="w-full">
            {isSubmitting ? "Entrando..." : "Entrar"}
          </Button>
        </FieldGroup>
      </form>
    </AuthLayout>
  )
}

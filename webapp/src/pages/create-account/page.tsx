import { zodResolver } from "@hookform/resolvers/zod"
import { CheckIcon, CircleIcon, MailCheckIcon } from "lucide-react"
import { useState } from "react"
import { Controller, useForm, useWatch } from "react-hook-form"
import { Link, Navigate, useNavigate, useSearchParams } from "react-router"
import { toast } from "sonner"
import { z } from "zod"

import { AuthLayout } from "@/components/auth-layout"
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import {
  Field,
  FieldDescription,
  FieldError,
  FieldGroup,
  FieldLabel,
} from "@/components/ui/field"
import { Input } from "@/components/ui/input"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select"
import { useSession } from "@/hooks/use-session"
import {
  PASSWORD_RULES,
  SupportedLanguage,
  isApiError,
  userAccountSchemas,
  userAccountsApi,
} from "@/lib/api"
import { applyFieldErrors, getErrorMessage } from "@/lib/form-errors"

// Cadastro de Usuário Padrão em duas etapas:
//   1. sem ?token -> ETF F8358859, envia o e-mail de confirmação
//   2. com ?token -> ETF 0A59BC1A, cria a conta (link do e-mail:
//      {web-app-url}/create-account?token=..., UserAccountMail.kt)

const LANGUAGE_LABELS: Record<SupportedLanguage, string> = {
  PT_BR: "Português (Brasil)",
}

export default function CreateAccountPage() {
  const session = useSession()
  const [searchParams] = useSearchParams()
  const token = searchParams.get("token")

  if (session) return <Navigate to="/" replace />
  return token ? <CreateAccountStep token={token} /> : <SendConfirmationStep />
}

// ---------------------------------------------------------------------------
// Etapa 1 — envio do e-mail de confirmação
// ---------------------------------------------------------------------------

const sendSchema = userAccountSchemas.sendEmailConfirmationMail.pick({
  email: true,
})
type SendForm = z.infer<typeof sendSchema>

function SendConfirmationStep() {
  const [sentTo, setSentTo] = useState<string | null>(null)
  const form = useForm<SendForm>({
    resolver: zodResolver(sendSchema),
    defaultValues: { email: "" },
  })
  const { errors, isSubmitting } = form.formState

  async function send({ email }: SendForm) {
    await userAccountsApi.sendEmailConfirmationMail({
      email,
      language: SupportedLanguage.PT_BR,
    })
  }

  async function onSubmit(values: SendForm) {
    try {
      await send(values)
      setSentTo(values.email)
    } catch (error) {
      if (applyFieldErrors(error, form.setError, ["email"])) return
      if (isApiError(error, "CONFLICT")) {
        form.setError("email", {
          message: "Já existe uma conta com este e-mail.",
        })
        return
      }
      form.setError("root", { message: getErrorMessage(error) })
    }
  }

  async function resend() {
    if (!sentTo) return
    try {
      await send({ email: sentTo })
      toast.success("E-mail reenviado.")
    } catch (error) {
      toast.error(getErrorMessage(error))
    }
  }

  if (sentTo) {
    return (
      <AuthLayout title="Verifique seu e-mail" footer={<LoginLink />}>
        <div className="flex flex-col gap-6">
          <Alert>
            <MailCheckIcon />
            <AlertTitle>Link enviado</AlertTitle>
            <AlertDescription>
              Enviamos um link de confirmação para <strong>{sentTo}</strong>.
              Ele é válido por 15 minutos.
            </AlertDescription>
          </Alert>
          <div className="flex flex-col gap-2">
            <Button variant="outline" onClick={resend}>
              Reenviar e-mail
            </Button>
            <Button
              variant="ghost"
              onClick={() => {
                setSentTo(null)
                form.reset({ email: "" })
              }}
            >
              Usar outro e-mail
            </Button>
          </div>
        </div>
      </AuthLayout>
    )
  }

  return (
    <AuthLayout
      title="Criar conta"
      description="Informe seu e-mail. Enviaremos um link para confirmar que ele é seu."
      footer={<LoginLink />}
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
              autoFocus
              aria-invalid={!!errors.email}
              {...form.register("email")}
            />
            <FieldError errors={[errors.email]} />
          </Field>

          <Button type="submit" disabled={isSubmitting} className="w-full">
            {isSubmitting ? "Enviando..." : "Enviar link de confirmação"}
          </Button>
        </FieldGroup>
      </form>
    </AuthLayout>
  )
}

// ---------------------------------------------------------------------------
// Etapa 2 — criação da conta com o token do e-mail
// ---------------------------------------------------------------------------

const createSchema = userAccountSchemas.createWithConfirmationToken
  .omit({ token: true })
  .extend({ confirmPassword: z.string().min(1, "Confirme a senha") })
  .refine((v) => v.password === v.confirmPassword, {
    path: ["confirmPassword"],
    message: "As senhas não conferem",
  })
type CreateForm = z.infer<typeof createSchema>

type FatalError = "invalid-token" | "conflict"

function CreateAccountStep({ token }: { token: string }) {
  const navigate = useNavigate()
  const [fatal, setFatal] = useState<FatalError | null>(null)
  const form = useForm<CreateForm>({
    resolver: zodResolver(createSchema),
    defaultValues: {
      name: "",
      password: "",
      confirmPassword: "",
      preferredLanguage: SupportedLanguage.PT_BR,
    },
  })
  const { errors, isSubmitting } = form.formState
  const password = useWatch({ control: form.control, name: "password" })

  async function onSubmit(values: CreateForm) {
    try {
      const account =
        await userAccountsApi.createUserAccountWithConfirmationToken({
          name: values.name,
          password: values.password,
          preferredLanguage: values.preferredLanguage,
          token,
        })
      toast.success("Conta criada! Entre para continuar.")
      navigate("/login", { replace: true, state: { email: account.email } })
    } catch (error) {
      if (isApiError(error, "INVALID_CREDENTIALS"))
        return setFatal("invalid-token")
      if (isApiError(error, "CONFLICT")) return setFatal("conflict")
      if (
        applyFieldErrors(error, form.setError, [
          "name",
          "password",
          "preferredLanguage",
        ])
      )
        return
      form.setError("root", { message: getErrorMessage(error) })
    }
  }

  if (fatal) {
    const content =
      fatal === "invalid-token"
        ? {
            title: "Link inválido ou expirado",
            text: "O link de confirmação vale por 15 minutos. Solicite um novo para continuar.",
            action: (
              <Button
                nativeButton={false}
                render={<Link to="/create-account" replace />}
              >
                Solicitar novo link
              </Button>
            ),
          }
        : {
            title: "E-mail já cadastrado",
            text: "Já existe uma conta com este e-mail.",
            action: (
              <Button nativeButton={false} render={<Link to="/login" />}>
                Ir para o login
              </Button>
            ),
          }
    return (
      <AuthLayout title="Criar conta">
        <div className="flex flex-col gap-6">
          <Alert variant="destructive">
            <AlertTitle>{content.title}</AlertTitle>
            <AlertDescription>{content.text}</AlertDescription>
          </Alert>
          {content.action}
        </div>
      </AuthLayout>
    )
  }

  return (
    <AuthLayout
      title="Criar conta"
      description="E-mail confirmado. Complete seus dados para finalizar."
      footer={<LoginLink />}
    >
      <form onSubmit={form.handleSubmit(onSubmit)} noValidate>
        <FieldGroup>
          {errors.root && (
            <Alert variant="destructive">
              <AlertDescription>{errors.root.message}</AlertDescription>
            </Alert>
          )}

          <Field data-invalid={!!errors.name}>
            <FieldLabel htmlFor="name">Nome</FieldLabel>
            <Input
              id="name"
              autoComplete="name"
              autoFocus
              maxLength={80}
              aria-invalid={!!errors.name}
              {...form.register("name")}
            />
            <FieldError errors={[errors.name]} />
          </Field>

          <Field data-invalid={!!errors.password}>
            <FieldLabel htmlFor="password">Senha</FieldLabel>
            <Input
              id="password"
              type="password"
              autoComplete="new-password"
              aria-invalid={!!errors.password}
              aria-describedby="password-rules"
              {...form.register("password")}
            />
            <ul id="password-rules" className="flex flex-col gap-1 text-xs">
              {PASSWORD_RULES.map((rule) => {
                const ok = rule.test(password)
                return (
                  <li
                    key={rule.label}
                    className={
                      ok
                        ? "flex items-center gap-1.5 text-foreground"
                        : "flex items-center gap-1.5 text-muted-foreground"
                    }
                  >
                    {ok ? (
                      <CheckIcon className="size-3" />
                    ) : (
                      <CircleIcon className="size-3" />
                    )}
                    {rule.label}
                  </li>
                )
              })}
            </ul>
            <FieldError errors={[errors.password]} />
          </Field>

          <Field data-invalid={!!errors.confirmPassword}>
            <FieldLabel htmlFor="confirmPassword">Confirmar senha</FieldLabel>
            <Input
              id="confirmPassword"
              type="password"
              autoComplete="new-password"
              aria-invalid={!!errors.confirmPassword}
              {...form.register("confirmPassword")}
            />
            <FieldError errors={[errors.confirmPassword]} />
          </Field>

          <Field data-invalid={!!errors.preferredLanguage}>
            <FieldLabel htmlFor="preferredLanguage">Idioma</FieldLabel>
            <Controller
              control={form.control}
              name="preferredLanguage"
              render={({ field }) => (
                <Select
                  items={LANGUAGE_LABELS}
                  value={field.value}
                  onValueChange={(value) =>
                    value && field.onChange(value as SupportedLanguage)
                  }
                >
                  <SelectTrigger
                    id="preferredLanguage"
                    className="w-full"
                    aria-invalid={!!errors.preferredLanguage}
                    onBlur={field.onBlur}
                  >
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {Object.entries(LANGUAGE_LABELS).map(([value, label]) => (
                      <SelectItem key={value} value={value}>
                        {label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              )}
            />
            <FieldDescription>
              Usado nos e-mails e notificações que você receber.
            </FieldDescription>
            <FieldError errors={[errors.preferredLanguage]} />
          </Field>

          <Button type="submit" disabled={isSubmitting} className="w-full">
            {isSubmitting ? "Criando conta..." : "Criar conta"}
          </Button>
        </FieldGroup>
      </form>
    </AuthLayout>
  )
}

function LoginLink() {
  return (
    <span>
      Já tem uma conta?{" "}
      <Link
        to="/login"
        className="font-medium text-foreground underline underline-offset-4"
      >
        Entrar
      </Link>
    </span>
  )
}

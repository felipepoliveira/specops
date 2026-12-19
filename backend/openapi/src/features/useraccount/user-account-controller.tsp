import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "../../common/types.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/user-accounts")
@tag("Usuário Padrão")
interface UserAccountController {
  /**
   * Permite que um usuário anônimo crie uma conta de Usuário Padrão na plataforma.
   *
   * Token ou código de verificação inválido retorna `FORBIDDEN`. E-mail já utilizado retorna `CONFLICT`.
   */
  @summary("Criar Usuário Padrão")
  @extension("x-specops-rfid", "0A59BC1A")
  @useAuth(NoAuth)
  @route("/public/create-with-email-confirmation-token")
  @post
  createUserAccountWithConfirmationToken(
    @body dto: CreateUserAccountWithConfirmationTokenDTO,
  ):
    | UserAccountViewModel
    | BadRequestError
    | ForbiddenError<"FORBIDDEN" | "CONFLICT">
    | ValidationError
    | InternalServerError;

  /**
   * Permite que o ator envie um e-mail de confirmação de posse de um endereço de e-mail, necessário para criar uma conta
   * de Usuário Padrão.
   *
   * Em caso de sucesso, o corpo da resposta é um objeto vazio.
   */
  @summary("Enviar e-mail de confirmação de e-mail")
  @extension("x-specops-rfid", "F8358859")
  @useAuth(NoAuth)
  @route("/public/send-email-confirmation-mail")
  @post
  sendEmailConfirmationMail(@body dto: SendEmailConfirmationMailDTO):
    | EmptyResponse
    | BadRequestError
    | ForbiddenError<"CONFLICT">
    | ValidationError
    | InternalServerError;

  /**
   * Permite ao ator enviar um e-mail de troca de senha.
   *
   * E-mails sem conta também retornam sucesso, mas nada é enviado. Em caso de sucesso, o corpo da resposta é um objeto
   * vazio.
   */
  @summary("Enviar e-mail de troca de senha")
  @extension("x-specops-rfid", "0EA0C547")
  @useAuth(NoAuth)
  @route("/public/send-password-reset-mail")
  @post
  sendPasswordResetMail(@body dto: SendPasswordResetMailDTO):
    | EmptyResponse
    | BadRequestError
    | ValidationError
    | InternalServerError;

  /**
   * Permite que o ator troque a senha de sua conta.
   *
   * Senha atual incorreta retorna `FORBIDDEN`.
   */
  @summary("Alterar senha de usuário padrão")
  @extension("x-specops-rfid", "22254D5B")
  @route("/me/password")
  @put
  updatePassword(@body dto: UpdatePasswordDTO):
    | UserAccountViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | ValidationError
    | InternalServerError;
}

import "@typespec/http";
import "@typespec/openapi";
import "../../common/auth.tsp";
import "../../common/errors.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/auth")
@tag("Autenticação")
interface AuthController {
  /**
   * Permite que o ator realize login de uma conta Usuário Padrão no sistema.
   *
   * E-mail inexistente e senha incorreta retornam o mesmo erro `NOT_FOUND`.
   */
  @summary("Realizar login de Usuário Padrão através de e-mail e senha")
  @extension("x-specops-rfid", "6358B316")
  @useAuth(NoAuth)
  @route("/tokens/create-with-email-and-password")
  @post
  authenticateWithEmailAndPassword(
    @body dto: AuthenticateWithEmailAndPasswordDTO,
  ):
    | AuthenticationViewModel
    | BadRequestError
    | NotFoundError
    | ValidationError
    | InternalServerError;

  /**
   * Permite que aplicações cliente mantenham a conexão do usuário conectada gerando novos tokens de autenticação.
   *
   * O *refresh token* enviado deixa de valer e deve ser substituído pelo retornado. Reutilizar um *refresh token* já
   * trocado revoga a sessão.
   */
  @summary("Realizar login de Usuário Padrão através de refresh token")
  @extension("x-specops-rfid", "BF496692")
  @useAuth(RefreshTokenAuth)
  @route("/refresh")
  @post
  refresh(): AuthenticationViewModel | UnauthorizedError | InternalServerError;
}

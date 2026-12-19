import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "../../common/types.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/organization-members")
@tag("Membro de Organização")
interface OrganizationMemberController {
  /**
   * Permite que o ator remova um membro da organização e retorna os dados do membro removido.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`. O ator não pode
   * remover a si mesmo.
   */
  @summary("Remover Membro de Organização")
  @extension("x-specops-rfid", "F6AB3509")
  @route("/{uuid}")
  @delete
  delete(@path uuid: uuid):
    | OrganizationMemberViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;

  /**
   * Permite que o ator ingresse em uma Organização como Membro de Organização através de um Convite de Membro de
   * Organização.
   *
   * O e-mail da conta do ator deve ser o mesmo do convite. O membro recebe as permissões definidas no convite, que é
   * excluído após o ingresso.
   */
  @summary("Criar Membro de Organização através de convite")
  @extension("x-specops-rfid", "B8BA4312")
  @route("/by-invite-token")
  @post
  createByOrganizationMemberInviteToken(
    @body dto: CreateOrganizationMemberByInviteTokenDTO,
  ):
    | OrganizationMemberViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN" | "CONFLICT">
    | NotFoundError
    | ValidationError
    | InternalServerError;
}

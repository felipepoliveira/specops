import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "../../common/types.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/organization-member-invites")
@tag("Convite de Membro de Organização")
interface OrganizationMemberInviteController {
  /**
   * Permite que o ator exclua um convite e retorna os dados do convite excluído.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`.
   */
  @summary("Excluir Convite de Membro de Organização")
  @extension("x-specops-rfid", "8290984E")
  @route("/{uuid}")
  @delete
  delete(@path uuid: uuid):
    | OrganizationMemberInviteViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;

  /**
   * Permite que o ator visualize um convite cadastrado em uma organização.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`.
   */
  @summary("Ver Convite de Membro de Organização")
  @extension("x-specops-rfid", "C1195FB5")
  @route("/{uuid}")
  @get
  fetch(@path uuid: uuid):
    | OrganizationMemberInviteViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;
}

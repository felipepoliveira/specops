import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "../../common/types.tsp";
import "../../common/pagination.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/organizations/{organizationId}/member-invites")
@tag("Convite de Membro de Organização")
interface OrganizationBasedMemberInviteController {
  /**
   * Permite que o ator envie um convite por e-mail.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`. Retorna
   * `CONFLICT` se o e-mail já tiver um convite ou já pertencer ao dono ou a um membro da organização.
   */
  @summary("Criar Convite de Membro de Organização")
  @extension("x-specops-rfid", "C1AD27E6")
  @post
  register(
    /** Identificador da organização. */
    @path organizationId: uuid,

    @body dto: CreateOrganizationMemberInviteDTO,
  ):
    | OrganizationMemberInviteViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN" | "CONFLICT">
    | NotFoundError
    | ValidationError
    | InternalServerError;

  /**
   * Permite que o ator visualize convites cadastrados em uma organização.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`.
   */
  @summary("Listar Convites de Membro de Organização")
  @extension("x-specops-rfid", "C1195FB5")
  @get
  search(...OrganizationMemberInvitesSearchParams):
    | OrganizationMemberInviteViewModel[]
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;

  /**
   * Retorna os metadados de paginação da listagem de convites de uma organização.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`.
   */
  @summary("Paginação de Convites de Membro de Organização")
  @extension("x-specops-rfid", "C1195FB5")
  @route("/pagination")
  @get
  searchPagination(...OrganizationMemberInvitesSearchParams):
    | PaginationCount
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;
}

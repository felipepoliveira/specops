import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "../../common/pagination.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/organizations/{organizationUuid}/members")
@tag("Membro de Organização")
interface OrganizationBasedMembersController {
  /**
   * Permite que o ator liste os membros de uma organização.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`.
   */
  @summary("Listar Membros de Organização")
  @extension("x-specops-rfid", "EAA7FDE0")
  @get
  search(...OrganizationMembersSearchParams):
    | OrganizationMemberViewModel[]
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;

  /**
   * Retorna os metadados de paginação da listagem de membros de uma organização.
   *
   * Requer ser dono da organização ou membro com a permissão `ORGANIZATION_MEMBERS_WRITE`.
   */
  @summary("Paginação de Membros de Organização")
  @extension("x-specops-rfid", "EAA7FDE0")
  @route("/pagination")
  @get
  searchPagination(...OrganizationMembersSearchParams):
    | PaginationCount
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN">
    | NotFoundError
    | InternalServerError;
}

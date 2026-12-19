import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "../../common/pagination.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/my/organizations")
@tag("Organização")
interface MyOrganizationsController {
  /** Permite que o ator visualize dados de organizações em que ele é dono ou membro. */
  @summary("Listar Organizações pertencentes ao Usuário Padrão solicitante")
  @extension("x-specops-rfid", "6B76B398")
  @get
  search(...MyOrganizationsSearchParams):
    | OrganizationViewModel[]
    | BadRequestError
    | UnauthorizedError
    | NotFoundError
    | InternalServerError;

  /** Retorna os metadados de paginação da listagem de organizações do ator. */
  @summary("Paginação de Organizações pertencentes ao Usuário Padrão solicitante")
  @extension("x-specops-rfid", "6B76B398")
  @route("/pagination")
  @get
  searchPagination(...MyOrganizationsSearchParams):
    | PaginationCount
    | BadRequestError
    | UnauthorizedError
    | NotFoundError
    | InternalServerError;
}

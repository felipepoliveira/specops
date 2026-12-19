import "@typespec/http";
import "@typespec/openapi";
import "../../common/errors.tsp";
import "./models.tsp";

using Http;
using OpenAPI;

namespace SpecOps.Api;

@route("/api/organizations")
@tag("Organização")
interface OrganizationController {
  /** Permite que o ator crie uma organização em que ele seja dono. */
  @summary("Criar Organização")
  @extension("x-specops-rfid", "95634EE1")
  @post
  createOrganization(@body dto: CreateOrganizationDTO):
    | OrganizationViewModel
    | BadRequestError
    | UnauthorizedError
    | ForbiddenError<"FORBIDDEN" | "CONFLICT">
    | NotFoundError
    | ValidationError
    | InternalServerError;
}

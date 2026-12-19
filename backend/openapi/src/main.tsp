import "@typespec/http";
import "@typespec/openapi";

import "./common/auth.tsp";
import "./common/errors.tsp";
import "./common/pagination.tsp";
import "./common/types.tsp";

// Um import por feature, em ordem alfabética
import "./features/auth/main.tsp";
import "./features/organization/main.tsp";
import "./features/organizationmember/main.tsp";
import "./features/organizationmemberinvite/main.tsp";
import "./features/useraccount/main.tsp";

using Http;
using OpenAPI;

/**
 * API RESTful do SpecOps.
 *
 * Apenas endpoints que implementam uma ETF são documentados. O RFID da ETF de cada operação está na extensão
 * `x-specops-rfid`.
 */
@service(#{ title: "SpecOps API" })
@info(#{ version: "0.1.0" })
@server("http://localhost:8080", "Desenvolvimento local")
@tagMetadata("Autenticação", #{ description: "Login e renovação de tokens" })
@tagMetadata(
  "Convite de Membro de Organização",
  #{ description: "Convites para ingresso em organizações" }
)
@tagMetadata(
  "Membro de Organização",
  #{ description: "Membros de organizações" }
)
@tagMetadata("Organização", #{ description: "Organizações e suas listagens" })
@tagMetadata("Usuário Padrão", #{ description: "Contas de Usuário Padrão" })
@useAuth(AuthenticationTokenAuth | AuthenticationCookieAuth)
namespace SpecOps.Api;

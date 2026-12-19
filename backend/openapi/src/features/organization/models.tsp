import "@typespec/http";
import "../../common/pagination.tsp";
import "../../common/types.tsp";

using Http;

namespace SpecOps.Api;

/** Dados para criação de uma Organização. */
model CreateOrganizationDTO {
  /** Nome da organização. Não pode começar ou terminar com espaços em branco. */
  @minLength(3)
  @maxLength(80)
  @pattern("^\\S(?:.*\\S)?$")
  name: string;
}

/** Dados de uma Organização. */
model OrganizationViewModel {
  createdAt: utcDateTime;
  name: string;
  owner: UserAccountViewModel;
  uuid: uuid;
}

/** Relação entre o solicitante e a organização. */
enum UserOrganizationRole {
  /** O solicitante é membro da organização */
  MEMBER,

  /** O solicitante é dono da organização */
  OWNER,
}

/** Campos de ordenação de organizações. */
enum OrganizationOrderField {
  NAME,
}

/** Filtros da listagem de organizações do solicitante. */
model MyOrganizationsSearchParams {
  /** Relação do solicitante com as organizações listadas. Não diferencia maiúsculas de minúsculas. */
  @query role: UserOrganizationRole;

  /** Termo de busca aplicado ao nome da organização. */
  @query query?: string;

  /** Campo de ordenação. Valores desconhecidos são ignorados. */
  @query orderField?: OrganizationOrderField;

  /** Direção da ordenação. Valores desconhecidos são ignorados. */
  @query orderDirection?: OrderDirection;

  ...PaginationParams;
}

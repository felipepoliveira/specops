import "@typespec/http";
import "../../common/pagination.tsp";
import "../../common/types.tsp";

using Http;

namespace SpecOps.Api;

/** Dados para ingresso em uma organização através de convite. */
model CreateOrganizationMemberByInviteTokenDTO {
  /** Token enviado para o e-mail do convidado. */
  @minLength(1)
  token: string;
}

/** Dados de um Membro de Organização. */
model OrganizationMemberViewModel {
  createdAt: utcDateTime;

  /** E-mail da conta do membro. */
  email: string;

  /** Nome da conta do membro. */
  name: string;

  /** Identificador do membro, diferente do identificador da conta de usuário. */
  uuid: uuid;
}

/** Campos de ordenação de membros de organização. */
enum OrganizationMemberOrderField {
  EMAIL,
  NAME,
}

/** Filtros da listagem de membros de uma organização. */
model OrganizationMembersSearchParams {
  /** Identificador da organização. */
  @path organizationUuid: uuid;

  /** Filtra membros cujo e-mail ou nome comece com o termo. */
  @query query?: string;

  /** Campo de ordenação. Quando ausente ou desconhecido, ordena por `NAME`. */
  @query orderField?: OrganizationMemberOrderField;

  /** Direção da ordenação. Quando ausente ou desconhecida, usa `ASC`. */
  @query orderDirection?: OrderDirection;

  ...PaginationParams;
}

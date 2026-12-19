import "@typespec/http";
import "../../common/pagination.tsp";
import "../../common/types.tsp";

using Http;

namespace SpecOps.Api;

/** Permissões de Membro de Organização. */
enum OrganizationMemberRole {
  /** Leitura e escrita de membros e convites da organização */
  ORGANIZATION_MEMBERS_WRITE,

  /** Leitura de projetos */
  PROJECTS_READ,

  /** Leitura e escrita de projetos */
  PROJECTS_WRITE,
}

/** Dados para criação de um Convite de Membro de Organização. */
model CreateOrganizationMemberInviteDTO {
  /** E-mail do convidado. */
  @format("email")
  @minLength(1)
  @maxLength(255)
  email: string;

  /** Permissões que o convidado terá ao ingressar na organização. Pode ser vazia. */
  roles: OrganizationMemberRole[];
}

/** Dados de um Convite de Membro de Organização. */
model OrganizationMemberInviteViewModel {
  createdAt: utcDateTime;

  /** E-mail do convidado. */
  email: string;

  /** Data de expiração, 7 dias após a criação. */
  expiresAt: utcDateTime;

  /** Permissões que o convidado terá ao ingressar na organização. */
  roles: OrganizationMemberRole[];

  uuid: uuid;
}

/** Campos de ordenação de convites de membro de organização. */
enum OrganizationMemberInviteOrderField {
  EMAIL,
  EXPIRES_AT,
}

/** Filtros da listagem de convites de uma organização. */
model OrganizationMemberInvitesSearchParams {
  /** Identificador da organização. */
  @path organizationId: uuid;

  /** Filtra convites cujo e-mail comece com o termo. */
  @query query?: string;

  /** Campo de ordenação. Quando ausente ou desconhecido, ordena por `EXPIRES_AT`. */
  @query orderField?: OrganizationMemberInviteOrderField;

  /** Direção da ordenação. Quando ausente ou desconhecida, usa `DESC`. */
  @query orderDirection?: OrderDirection;

  ...PaginationParams;
}

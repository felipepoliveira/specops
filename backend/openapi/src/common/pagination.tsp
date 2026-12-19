import "@typespec/http";

using Http;

namespace SpecOps.Api;

/** Direção de ordenação. */
enum OrderDirection {
  ASC,
  DESC,
}

/** Parâmetros lidos por `BaseRestController.paginationSearchParamsFromRequest`. */
model PaginationParams {
  /** Página desejada, iniciando em 1. */
  @query page?: int32 = 1;

  /** Quantidade de itens por página. Valores acima de 30 são reduzidos para 30. */
  @query limit?: int32 = 10;
}

/** Metadados de paginação de uma listagem. */
model PaginationCount {
  /** Quantidade de itens por página. */
  itemsPerPage: int64;

  /** Quantidade total de itens. */
  totalItems: int64;

  /** Quantidade total de páginas. */
  totalPages: int64;
}

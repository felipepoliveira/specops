import "@typespec/http";

using Http;

namespace SpecOps.Api;

// Espelha `config/ExceptionHandler.kt` (status e corpo) e
// `extensions/ResponseEntityBodyBuilderExtensions.kt` (headers).

/** Headers presentes nos erros tratados pela API. */
model ErrorHeaders<Code extends string> {
  /** Código do erro. */
  @header("X-Error-Code") errorCode: Code;

  /** Descrição do motivo do erro. */
  @header("X-Error-Reason") errorReason: string;
}

/** A requisição está malformada e não pôde ser interpretada. */
@error
model BadRequestError {
  @statusCode _: 400;
  ...ErrorHeaders<"BAD_REQUEST">;
}

/** Credenciais ausentes ou inválidas. Os headers de erro só estão presentes quando uma credencial é recusada por regra de negócio. */
@error
model UnauthorizedError {
  @statusCode _: 401;
  ...OptionalProperties<ErrorHeaders<"INVALID_CREDENTIALS">>;
}

/** A operação foi bloqueada por uma regra de negócio. */
@error
model ForbiddenError {
  @statusCode _: 403;
  ...ErrorHeaders<"FORBIDDEN">;
}

/** A operação conflita com o estado atual de um recurso (ex.: valor que deveria ser único já utilizado). */
@error
model ConflictError {
  @statusCode _: 409;
  ...ErrorHeaders<"CONFLICT">;
}

/** Um recurso necessário para a operação não foi encontrado. */
@error
model NotFoundError {
  @statusCode _: 404;
  ...ErrorHeaders<"NOT_FOUND">;
}

/** Os dados enviados violam regras de validação. */
@error
model ValidationError {
  @statusCode _: 422;
  ...ErrorHeaders<"DATA_VALIDATION_RULES">;

  /** Mapa de campo inválido para a descrição do erro. */
  @body details: Record<string>;
}

/** Erro inesperado no servidor. */
@error
model InternalServerError {
  @statusCode _: 500;
  ...ErrorHeaders<"INTERNAL_SERVER_ERROR" | "UNEXPECTED_ERROR">;
}

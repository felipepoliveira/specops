import "@typespec/http";

using Http;

namespace SpecOps.Api;

/** Identificador único universal. */
@format("uuid")
scalar uuid extends string;

/** Idiomas suportados. */
enum SupportedLanguage {
  /** Português do Brasil */
  PT_BR,
}

/** Dados públicos de uma conta de Usuário Padrão. */
model UserAccountViewModel {
  uuid: uuid;
  email: string;
  name: string;
  preferredLanguage: SupportedLanguage;
}

/** Operação concluída. O corpo é um objeto JSON vazio. */
model EmptyResponse {
  @statusCode _: 200;
  @body body: {};
}

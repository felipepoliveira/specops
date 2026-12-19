import "@typespec/http";

using Http;

namespace SpecOps.Api;

/** Token de autenticação no header `Authorization: Bearer`. Tem precedência sobre o cookie. */
model AuthenticationTokenAuth is BearerAuth;

/** Token de autenticação no cookie `specops_auth`. */
model AuthenticationCookieAuth is ApiKeyAuth<
  ApiKeyLocation.cookie,
  "specops_auth"
>;

/** *Refresh token* no header `Authorization: Bearer`. Aceito apenas na renovação de tokens. */
model RefreshTokenAuth is BearerAuth;

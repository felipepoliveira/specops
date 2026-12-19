import "../../common/types.tsp";

namespace SpecOps.Api;

/** Tipos de agente de usuário. */
enum UserAgentType {
  /** O cliente não conseguiu identificar o tipo do agente de usuário */
  UNKNOWN,

  /** Navegador web */
  WEB_BROWSER,
}

/** Informações do agente de usuário, fornecidas pelo cliente. */
model UserAgentDTO {
  /** Tipo do agente de usuário. Quando ausente, a sessão é registrada como `UNKNOWN`. */
  type?: UserAgentType | null;

  /** Nome do agente de usuário. */
  @maxLength(255)
  name?: string | null;
}

/** Credenciais de login. */
model AuthenticateWithEmailAndPasswordDTO {
  @format("email")
  @minLength(1)
  email: string;

  @minLength(1)
  password: string;

  userAgent?: UserAgentDTO | null;
}

/** Dados contidos no token de autenticação. */
model AuthenticationTokenPayload {
  /** Perfis do cliente. Nenhum perfil está definido no momento, portanto a lista é sempre vazia. */
  roles: string[];

  /** Identificador da sessão. */
  sessionId: uuid;

  /** Identificador do usuário. */
  userId: uuid;
}

/** Token de autenticação (JWT) e os dados contidos nele. */
model AuthenticationTokenAndPayload {
  token: string;
  payload: AuthenticationTokenPayload;
}

/** Dados contidos no *refresh token*. */
model RefreshTokenPayload {
  /** Código de autenticação da sessão, trocado a cada renovação. */
  authenticationCode: string;

  /** Endereço IP do cliente para o qual o token foi emitido. */
  originalClientIpAddress: string;

  /** Perfis do cliente. Nenhum perfil está definido no momento, portanto a lista é sempre vazia. */
  roles: string[];

  /** Identificador da sessão. */
  sessionId: uuid;

  /** Identificador do usuário. */
  userId: uuid;
}

/** *Refresh token* (JWT) e os dados contidos nele. */
model RefreshTokenAndPayload {
  token: string;
  payload: RefreshTokenPayload;
}

/** Tokens emitidos para a sessão. */
model AuthenticationViewModel {
  /** Token de autenticação, válido por 15 minutos. */
  authentication: AuthenticationTokenAndPayload;

  /** *Refresh token*, válido por 7 dias. */
  refresh: RefreshTokenAndPayload;
}

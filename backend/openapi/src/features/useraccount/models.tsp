import "../../common/types.tsp";

namespace SpecOps.Api;

/** Dados para criação de uma conta de Usuário Padrão. */
model CreateUserAccountWithConfirmationTokenDTO {
  @minLength(1)
  @maxLength(80)
  name: string;

  /** Deve conter letra minúscula, letra maiúscula, dígito e símbolo. */
  @minLength(1)
  password: string;

  preferredLanguage: SupportedLanguage;

  /** Token recebido no e-mail de confirmação. Define o e-mail da conta. */
  @minLength(1)
  token: string;

  /** Código de verificação recebido no e-mail de confirmação. */
  @minLength(1)
  verificationCode: string;
}

/** Dados para envio do e-mail de confirmação de e-mail. */
model SendEmailConfirmationMailDTO {
  @format("email")
  @minLength(1)
  email: string;

  /** Idioma do e-mail. */
  language: SupportedLanguage;
}

/** Dados para envio do e-mail de troca de senha. */
model SendPasswordResetMailDTO {
  @format("email")
  @minLength(1)
  email: string;

  /** Idioma do e-mail. */
  language: SupportedLanguage;
}

/** Dados para troca da senha da conta do ator. */
model UpdatePasswordDTO {
  @minLength(1)
  currentPassword: string;

  /** Deve conter letra minúscula, letra maiúscula, dígito e símbolo. Não pode ser igual à senha atual. */
  @minLength(1)
  newPassword: string;
}

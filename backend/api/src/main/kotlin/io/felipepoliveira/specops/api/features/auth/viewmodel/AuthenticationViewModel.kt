package io.felipepoliveira.specops.api.features.auth.viewmodel

import io.felipepoliveira.specops.api.features.auth.security.AuthenticationTokenAndPayload
import io.felipepoliveira.specops.api.features.auth.security.RefreshTokenAndPayload
import io.felipepoliveira.specops.api.features.auth.security.RefreshTokenPayload

data class AuthenticationViewModel(
    val authentication: AuthenticationTokenAndPayload,
    val refresh: RefreshTokenAndPayload,
)
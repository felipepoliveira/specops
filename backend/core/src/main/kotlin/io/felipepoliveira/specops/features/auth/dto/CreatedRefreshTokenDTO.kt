package io.felipepoliveira.specops.features.auth.dto

import io.felipepoliveira.specops.features.auth.RefreshTokenModel

data class CreatedRefreshTokenDTO(
    /**
     * The authentication code associated in the refresh token
     */
    val authenticationCode: String,

    /**
     * The created refresh token model
     */
    val refreshToken: RefreshTokenModel
)
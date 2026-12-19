package io.felipepoliveira.specops.api.features.useraccount.viewmodel

import io.felipepoliveira.specops.config.SupportedLanguage
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import java.util.UUID

data class UserAccountViewModel(
    val uuid: UUID,
    val email: String,
    val name: String,
    val preferredLanguage: SupportedLanguage,
) {
    constructor(userAccount: UserAccountModel) : this(
        userAccount.uuid,
        userAccount.email,
        userAccount.name,
        userAccount.preferredLanguage
    )
}
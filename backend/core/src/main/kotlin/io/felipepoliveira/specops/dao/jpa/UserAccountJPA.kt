package io.felipepoliveira.specops.dao.jpa

import io.felipepoliveira.specops.extensions.fetchFirst
import io.felipepoliveira.specops.features.useraccount.UserAccountDAO
import io.felipepoliveira.specops.features.useraccount.UserAccountModel
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class UserAccountJPA : UserAccountDAO, BaseJPA<Long, UserAccountModel>() {

    override fun findByEmail(email: String): UserAccountModel? {
        return query("u")
            .where("u.email").isEquals(email)
            .build()
            .prepareQuery()
            .fetchFirst()
    }

    override fun findByUuid(uuid: UUID): UserAccountModel? {
        return query("u")
            .where("u.uuid").isEquals(uuid)
            .build()
            .prepareQuery()
            .fetchFirst()
    }

    override fun entityName(): String = UserAccountModel::class.java.name
}
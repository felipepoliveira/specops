package io.felipepoliveira.specops.components

import org.springframework.security.crypto.bcrypt.BCrypt
import org.springframework.stereotype.Component

@Component
class PasswordSafetyProvider {

    /**
     * Implementation of specification #D911B1C3
     *
     * Criptografa uma senha inserida (BCrypt com custo 12)
     */
    fun encryptPasswordToString(password: String): String {
        val salt = BCrypt.gensalt(12)
        return BCrypt.hashpw(password, salt)
    }

    /**
     * Safely check if the given password matches with the encryptedPassword
     */
    fun checkPassword(password: String, encryptedPassword: String): Boolean {
        return BCrypt.checkpw(password, encryptedPassword)
    }

    /**
     * Implementation of specification #8E1F8C6C
     *
     * Verifica se uma determinada senha atribuída a uma conta de Usuário Padrão é considerada segura
     */
    fun isSafe(password: String): Boolean {
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        return hasLowerCase && hasUpperCase && hasDigit && hasSymbol
    }
}
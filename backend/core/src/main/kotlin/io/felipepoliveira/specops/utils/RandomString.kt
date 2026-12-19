package io.felipepoliveira.specops.utils

import kotlin.random.Random

/**
 * Contains functions to handle random string generation
 */
final class RandomString {
    companion object {

        const val DIGITS = "0123456789"
        const val LOWER_CASE_LATIN_LETTERS = "abcdefghijklmnopqrstuvwxyz"
        const val UPPER_CASE_LATIN_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

        /**
         * Generate a random string with the given length
         * using the characters contained in the seed parameter.
         */
        fun generate(length: Int, seed: String): String {
            if (length < 1) {
                throw IllegalArgumentException("Length must be greater than 0.")
            }
            if (seed.isBlank()) {
                throw IllegalArgumentException("Seed must not be empty.")
            }

            val strBuilder = StringBuilder()
            val rand = Random(System.currentTimeMillis())
            for (i in 0 until length) {
                strBuilder.append(seed[rand.nextInt(seed.length - 1)])
            }

            return strBuilder.toString()
        }
    }
}
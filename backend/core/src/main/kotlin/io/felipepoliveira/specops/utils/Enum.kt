package io.felipepoliveira.specops.utils

inline fun <reified T : Enum<T>> tryParseEnum(value: String?, ignoreCase: Boolean = false): T? {
    if (value == null) return null
    return enumValues<T>().firstOrNull { it.name.equals(value.trim(), ignoreCase) }
}
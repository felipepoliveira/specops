package io.felipepoliveira.specops.extensions

/**
 * Escape the HTML special characters of this string so it can be safely placed into HTML content
 */
fun String.escapeHtml(): String {
    val strBuilder = StringBuilder(length)
    for (c in this) {
        when (c) {
            '&' -> strBuilder.append("&amp;")
            '<' -> strBuilder.append("&lt;")
            '>' -> strBuilder.append("&gt;")
            '"' -> strBuilder.append("&quot;")
            '\'' -> strBuilder.append("&#39;")
            else -> strBuilder.append(c)
        }
    }
    return strBuilder.toString()
}

package io.felipepoliveira.specops.utils

class WildcardString(
    /**
     * The original content served as input to the WildcardString object
     */
    private val originalContent: String
) {

    /**
     * Store all wildcards localed on the original content
     */
    private val wildcards: Set<String>

    /**
     * Store all the values that should replace the wildcards
     */
    val values: MutableMap<String, String> = mutableMapOf()

    init {
        // localize all wildcards on the original content
        val wildcardsRegex = Regex("""\{\{([^{}]+)}}""")

        wildcards = wildcardsRegex
            .findAll(originalContent)
            .map { it.groupValues[1] }
            .toSet()
    }

    /**
     * Replace all values on wildcard presents in the original text with the values
     * stores in `values` property
     */
    override fun toString(): String {
        // check if all wildcards were defined
        if (values.size != wildcards.size) {
            throw IllegalArgumentException(
                "Not all wildcards were defined: ${wildcards.filter { w -> !values.containsKey(w) }}"
            )
        }

        // replace all wildcards for values and return it
        var modifiedContent = originalContent
        for (k in values.keys) {
            modifiedContent = modifiedContent.replace("{{$k}}", values[k]!!)
        }

        return modifiedContent
    }


}
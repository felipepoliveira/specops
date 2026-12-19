package io.felipepoliveira.specops.api.config

import io.felipepoliveira.specops.config.CoreConfiguration
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.core.convert.converter.Converter
import org.springframework.core.convert.converter.ConverterFactory
import org.springframework.format.FormatterRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
@Import(value = [CoreConfiguration::class])
class ApiConfiguration : WebMvcConfigurer {

    /**
     * Make enum request parameters case-insensitive (e.g. `?role=owner` binds to `OWNER`).
     * Unknown values throw IllegalArgumentException, which Spring reports as MethodArgumentTypeMismatchException
     */
    override fun addFormatters(registry: FormatterRegistry) {
        registry.addConverterFactory(CaseInsensitiveEnumConverterFactory())
    }
}

private class CaseInsensitiveEnumConverterFactory : ConverterFactory<String, Enum<*>> {
    override fun <T : Enum<*>> getConverter(targetType: Class<T>): Converter<String, T> = Converter { source ->
        targetType.enumConstants.firstOrNull { it.name.equals(source.trim(), ignoreCase = true) }
            ?: throw IllegalArgumentException("'$source' is not a valid value for ${targetType.simpleName}")
    }
}

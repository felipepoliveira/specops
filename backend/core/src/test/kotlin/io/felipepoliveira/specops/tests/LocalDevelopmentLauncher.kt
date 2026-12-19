package io.felipepoliveira.specops.tests

import io.felipepoliveira.specops.config.CoreConfiguration
import org.springframework.boot.WebApplicationType
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.context.annotation.Import

@SpringBootApplication
@Import(CoreConfiguration::class)
class LocalDevelopmentLauncher

fun main(args: Array<String>) {
    val context = SpringApplicationBuilder(LocalDevelopmentLauncher::class.java)
        .web(WebApplicationType.NONE)
        .run(*args)
}
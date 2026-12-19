plugins {
    kotlin("jvm") version "2.1.10"
    kotlin("plugin.spring") version "2.1.10"
    kotlin("plugin.jpa") version "2.1.10"
    id("org.springframework.boot") version "4.0.8"
}

group = "io.felipepoliveira.specops.api"
version = "0.1.0"

dependencies {
    // SpecOps Core
    implementation(project(":core"))

    // Java JWT
    // Source: https://mvnrepository.com/artifact/com.auth0/java-jwt
    implementation("com.auth0:java-jwt:4.6.1")

    // Spring Boot Dependencies (BOM)
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-dependencies
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.0.8"))

    // Spring Boot Starter Web MVC
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-webmvc
    implementation("org.springframework.boot:spring-boot-starter-webmvc")

    // Spring Boot Starter Security
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-security
    implementation("org.springframework.boot:spring-boot-starter-security")

    // Spring Boot Starter Validation
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-validation
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // Jackson Kotlin Module
    // Source: https://mvnrepository.com/artifact/tools.jackson.module/jackson-module-kotlin
    implementation("tools.jackson.module:jackson-module-kotlin")

    // Kotlin Reflect
    // Source: https://mvnrepository.com/artifact/org.jetbrains.kotlin/kotlin-reflect
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // --- TESTS DEPENDENCIES ---
    // Spring Boot Starter Test
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-test
    testImplementation("org.springframework.boot:spring-boot-starter-test")

    // Spring Security Test
    // Source: https://mvnrepository.com/artifact/org.springframework.security/spring-security-test
    testImplementation("org.springframework.security:spring-security-test")
}

repositories {
    mavenCentral()
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.test {
    useJUnitPlatform()
}

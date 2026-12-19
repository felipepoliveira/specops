plugins {
    kotlin("jvm") version "2.1.10"
    kotlin("plugin.allopen") version "2.1.10"
    kotlin("plugin.jpa") version "2.1.10"
}

group = "io.felipepoliveira.specops"
version = "0.1.0"

allOpen {
    annotation("org.springframework.stereotype.Component")
}

dependencies {
    // Eclipse Expressly
    // Source: https://mvnrepository.com/artifact/org.glassfish.expressly/expressly
    implementation("org.glassfish.expressly:expressly:6.0.0")

    // Hibernate Validator Engine
    // Source: https://mvnrepository.com/artifact/org.hibernate.validator/hibernate-validator
    implementation("org.hibernate.validator:hibernate-validator:9.0.1.Final")

    // HikariCP
    // Source: https://mvnrepository.com/artifact/com.zaxxer/HikariCP
    implementation("com.zaxxer:HikariCP:7.1.0")

    // Jakarta Validation API
    // Source: https://mvnrepository.com/artifact/jakarta.validation/jakarta.validation-api
    implementation("jakarta.validation:jakarta.validation-api:3.1.1")

    // Java JWT
    // Source: https://mvnrepository.com/artifact/com.auth0/java-jwt
    implementation("com.auth0:java-jwt:4.6.1")

    // MySQL Connector
    // Source: https://mvnrepository.com/artifact/com.mysql/mysql-connector-j
    implementation("com.mysql:mysql-connector-j:26.10.0")

    // Spring Boot Starter
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter
    implementation("org.springframework.boot:spring-boot-starter:4.0.8")

    // Spring Boot Starter Data JPA
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-data-jpa
    implementation("org.springframework.boot:spring-boot-starter-data-jpa:4.0.8")

    // Spring Security Crypto
    // Source: https://mvnrepository.com/artifact/org.springframework.security/spring-security-crypto
    implementation("org.springframework.security:spring-security-crypto:7.1.1")

    // --- TESTS DEPENDENCIES ---
    // Kotest
    // Kotlin Test Framework
    // Source: https://mvnrepository.com/artifact/io.kotest/kotest-assertions-core-jvm
    testImplementation("io.kotest:kotest-assertions-core-jvm:5.8.1")

    // Kotest Spring Extension
    // Source: https://mvnrepository.com/artifact/io.kotest.extensions/kotest-extensions-spring
    testImplementation("io.kotest.extensions:kotest-extensions-spring:1.3.0")

    // Source: https://mvnrepository.com/artifact/io.kotest/kotest-runner-junit5
    testImplementation("io.kotest:kotest-runner-junit5:5.8.1")

    // Spring Boot Test
    // Source: https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-test
    testImplementation("org.springframework.boot:spring-boot-test:4.0.8")
}

repositories {
    mavenCentral()
}

// Kotest runs on top of the JUnit 5 Platform
tasks.test {
    useJUnitPlatform()
}
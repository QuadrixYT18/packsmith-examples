import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Example of a third-party plugin that uses the Packsmith API. Standalone Gradle project: the Packsmith API is read from a
// local jar in libs/ (see libs/README.md); the jar is not part of this repository.
plugins {
    kotlin("jvm") version "2.5.0"
}

group = "de.quadrix.packsmith.example"
version = "0.1.0"

val packsmithApiVersion = providers.gradleProperty("packsmithApiVersion").orElse("0.1.0-SNAPSHOT")

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
}

dependencies {
    compileOnly(files("libs/packsmith-api-${packsmithApiVersion.get()}.jar"))
    // Never bundle the Kotlin standard library: Packsmith ships it, and a second copy breaks the API calls.
    compileOnly(kotlin("stdlib"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.278-stable")
}

tasks.named<Jar>("jar") {
    archiveBaseName = "Packsmith-ApiExample"
    archiveClassifier = ""
}

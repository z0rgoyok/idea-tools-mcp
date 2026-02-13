plugins {
    kotlin("jvm") version "2.1.20"
    kotlin("plugin.serialization") version "2.1.20"
    id("org.jetbrains.intellij.platform") version "2.10.5"
}

group = "com.github.hechtcarmel"
version = "1.0.0"

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    intellijPlatform {
        create("IC", "2025.1.3")
        bundledPlugins("com.intellij.java")
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "gradle-sync-tool"
    }
}

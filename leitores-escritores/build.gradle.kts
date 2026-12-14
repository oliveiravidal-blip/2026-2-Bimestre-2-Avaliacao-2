plugins {
    kotlin("jvm") version "1.9.23"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1"
    )
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("MainKt")
}

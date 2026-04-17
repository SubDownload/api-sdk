plugins {
    kotlin("jvm") version "1.9.24"
    application
}

group = "com.subdownload"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.code.gson:gson:2.11.0")
}

kotlin {
    jvmToolchain(11)
}

application {
    mainClass.set("com.subdownload.demo.DemoKt")
}

plugins {
    kotlin("jvm") version "2.3.0"
    application
    id("com.gradleup.shadow") version "9.4.1"
}

group = "org.kkotlyarenko"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("dev.inmo:tgbotapi:33.1.0")
    implementation("io.github.cdimascio:dotenv-kotlin:6.5.1")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("org.kkotlyarenko.MainKt")
}

tasks.test {
    useJUnitPlatform()
}

plugins {
    kotlin("jvm") version "2.2.21"
    id("com.gradleup.shadow") version "9.2.2"
}

group = "kt.astar"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("net.minestom:minestom:2025.10.05-1.21.8")
    implementation("org.slf4j:slf4j-simple:2.1.0-alpha1")
    implementation("org.jctools:jctools-core:4.0.5")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

tasks.build {
    dependsOn("shadowJar")
}

tasks.shadowJar {
    manifest {
        attributes["Main-Class"] = "kr.astar.petalstom.MainKt"
    }
    mergeServiceFiles()
    archiveClassifier.set("")
}

tasks.test {
    useJUnitPlatform()
}
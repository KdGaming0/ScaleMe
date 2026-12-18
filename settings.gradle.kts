pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
    id("dev.kikugie.loom-back-compat") version "0.4.3"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        versions("1.20.1", "1.21.1", "1.21.10", "1.21.11")
        version("26.1", "26.1.2")
        versions("26.2", "26.3")
        version("26.4", "26.4.1")
        // NeoForge builds, from 26.1. Same Minecraft versions, their own build script.
        versions("26.1-neoforge" to "26.1.2", "26.2-neoforge" to "26.2", "26.3-neoforge" to "26.3", "26.4-neoforge" to "26.4.1")
            .buildscript("neoforge.gradle.kts")
        vcsVersion = "26.4"
    }
}

rootProject.name = "ScaleMe"
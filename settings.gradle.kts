pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.minecraftforge.net/") { name = "MinecraftForge" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "wkd-world-explorer-light"

include(":core")

stonecutter {
    create(rootProject) {
        // 1.16 (Java 8)
        version("1.16.1-fabric", "1.16.1").buildscript("build.fabric-remap.gradle.kts")
        version("1.16.5-fabric", "1.16.5").buildscript("build.fabric-remap.gradle.kts")
        version("1.16.5-forge", "1.16.5").buildscript("build.forge-fg7-reobf.gradle.kts")

        // 1.17 - 1.19 (Java 16/17)
        version("1.17.1-fabric", "1.17.1").buildscript("build.fabric-remap.gradle.kts")
        version("1.17.1-forge", "1.17.1").buildscript("build.forge-fg7-reobf.gradle.kts")
        version("1.18.2-fabric", "1.18.2").buildscript("build.fabric-remap.gradle.kts")
        version("1.18.2-forge", "1.18.2").buildscript("build.forge-legacy.gradle.kts")
        version("1.19-fabric", "1.19").buildscript("build.fabric-remap.gradle.kts")
        version("1.19.2-fabric", "1.19.2").buildscript("build.fabric-remap.gradle.kts")
        version("1.19.2-forge", "1.19.2").buildscript("build.forge-legacy.gradle.kts")
        version("1.19.3-fabric", "1.19.3").buildscript("build.fabric-remap.gradle.kts")
        version("1.19.4-fabric", "1.19.4").buildscript("build.fabric-remap.gradle.kts")
        version("1.19.4-forge", "1.19.4").buildscript("build.forge-legacy.gradle.kts")

        // 1.20 (Java 17 / Java 21)
        version("1.20.1-fabric", "1.20.1").buildscript("build.fabric-remap.gradle.kts")
        version("1.20.1-forge", "1.20.1").buildscript("build.forge-legacy.gradle.kts")
        version("1.20.4-fabric", "1.20.4").buildscript("build.fabric-remap.gradle.kts")
        version("1.20.4-neoforge", "1.20.4").buildscript("build.neoforge.gradle.kts")
        version("1.20.4-forge", "1.20.4").buildscript("build.forge-fg7-reobf.gradle.kts")
        version("1.20.6-fabric", "1.20.6").buildscript("build.fabric-remap.gradle.kts")
        version("1.20.6-neoforge", "1.20.6").buildscript("build.neoforge.gradle.kts")

        // 1.21 (Java 21)
        version("1.21.1-fabric", "1.21.1").buildscript("build.fabric-remap.gradle.kts")
        version("1.21.1-neoforge", "1.21.1").buildscript("build.neoforge.gradle.kts")
        version("1.21.1-forge", "1.21.1").buildscript("build.forge-fg7.gradle.kts")
        version("1.21.4-fabric", "1.21.4").buildscript("build.fabric-remap.gradle.kts")
        version("1.21.4-neoforge", "1.21.4").buildscript("build.neoforge.gradle.kts")
        version("1.21.4-forge", "1.21.4").buildscript("build.forge-fg7.gradle.kts")
        version("1.21.5-fabric", "1.21.5").buildscript("build.fabric-remap.gradle.kts")
        version("1.21.5-neoforge", "1.21.5").buildscript("build.neoforge.gradle.kts")
        version("1.21.8-fabric", "1.21.8").buildscript("build.fabric-remap.gradle.kts")
        version("1.21.8-neoforge", "1.21.8").buildscript("build.neoforge.gradle.kts")
        version("1.21.10-fabric", "1.21.10").buildscript("build.fabric-remap.gradle.kts")
        version("1.21.10-neoforge", "1.21.10").buildscript("build.neoforge.gradle.kts")
        version("1.21.11-fabric", "1.21.11").buildscript("build.fabric-remap.gradle.kts")
        version("1.21.11-neoforge", "1.21.11").buildscript("build.neoforge.gradle.kts")

        // 26.x (Java 25)
        version("26.1.2-fabric", "26.1.2").buildscript("build.fabric.gradle.kts")
        version("26.1.2-neoforge", "26.1.2").buildscript("build.neoforge.gradle.kts")
        version("26.2-fabric", "26.2").buildscript("build.fabric.gradle.kts")
        version("26.2-neoforge", "26.2").buildscript("build.neoforge.gradle.kts")
        version("26.3-fabric", "26.3").buildscript("build.fabric.gradle.kts")
        version("26.3-neoforge", "26.3").buildscript("build.neoforge.gradle.kts")
        version("26.4.1-fabric", "26.4.1").buildscript("build.fabric.gradle.kts")
        version("26.4.1-neoforge", "26.4.1").buildscript("build.neoforge.gradle.kts")

        vcsVersion = "26.4.1-fabric"
    }
}

plugins {
    java
    id("net.fabricmc.fabric-loom-remap") version "1.20.2"
}

val modId = rootProject.property("mod_id").toString()
val modVersion = rootProject.property("mod_version").toString()
val modName = rootProject.property("mod_name").toString()
val modAuthor = rootProject.property("mod_author").toString()
val archivesBase = rootProject.property("archives_base_name").toString()
val mcVersion = property("mc_version").toString()
val javaVersion = property("java_version").toString().toInt()
val modmenuVersion = findProperty("modmenu_version")?.toString()?.trim().orEmpty()

group = rootProject.property("maven_group").toString()
version = "$modVersion+$mcVersion-fabric"

base {
    archivesName.set(archivesBase)
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/") { name = "FabricMC" }
    maven("https://maven.terraformersmc.com/releases/") { name = "TerraformersMC" }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
}

sourceSets.named("main") {
    java {
        exclude("gg/wkd/worldexplorer/platform/neoforge/**")
        exclude("gg/wkd/worldexplorer/platform/forge/**")
        if (modmenuVersion.isEmpty()) {
            exclude("gg/wkd/worldexplorer/platform/fabric/WorldExplorerModMenu.java")
        }
    }
}

val bundleCore = configurations.create("bundleCore") {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    if (modmenuVersion.isNotEmpty()) {
        modCompileOnly("com.terraformersmc:modmenu:$modmenuVersion") {
            isTransitive = false
        }
    }
    implementation(project(":core"))
    bundleCore(project(":core"))
}

val targetRelease = if (mcVersion == "1.17.1") 16 else javaVersion

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    if (targetRelease >= 9) {
        options.release.set(targetRelease)
    }
}

val needsLegacyChatMixin = mcVersion in setOf("1.16.5", "1.17.1", "1.18.2", "1.19", "1.19.2")

tasks.named<ProcessResources>("processResources") {
    exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml")
    if (mcVersion != "1.16.1") {
        exclude("wkd_world_explorer_light.1161.mixins.json")
    }
    if (!needsLegacyChatMixin) {
        exclude("wkd_world_explorer_light.1165.mixins.json")
    }
    val packFormat = project.property("pack_format").toString()
    val useMinMaxPackFormat = packFormat.toInt() > 64
    val activeMixin = when {
        mcVersion == "1.16.1" -> "wkd_world_explorer_light.1161.mixins.json"
        needsLegacyChatMixin -> "wkd_world_explorer_light.1165.mixins.json"
        else -> ""
    }
    val props = mapOf(
        "mod_id" to modId,
        "mod_version" to modVersion,
        "mod_name" to modName,
        "mod_description" to rootProject.property("mod_description").toString(),
        "mod_author" to modAuthor,
        "mod_homepage" to rootProject.property("mod_homepage").toString(),
        "mod_sources" to rootProject.property("mod_sources").toString(),
        "mod_issues" to rootProject.property("mod_issues").toString(),
        "mod_license" to rootProject.property("mod_license").toString(),
        "fabric_loader_min" to project.property("fabric_loader_min").toString(),
        "mc_range_fabric" to project.property("mc_range_fabric").toString(),
        "java_version" to targetRelease.toString(),
        "fabric_api_dep_id" to project.property("fabric_api_dep_id").toString(),
        "pack_format" to packFormat
    )
    inputs.properties(
        props + mapOf(
            "use_min_max_pack_format" to useMinMaxPackFormat,
            "has_modmenu" to modmenuVersion.isNotEmpty(),
            "active_mixin" to activeMixin
        )
    )
    filesMatching(listOf("fabric.mod.json", "pack.mcmeta")) {
        expand(props)
        if (name == "pack.mcmeta" && useMinMaxPackFormat) {
            filter { it.replace("\"pack_format\": $packFormat", "\"min_format\": $packFormat,\n    \"max_format\": $packFormat") }
        }
    }
    doLast {
        val fmj = destinationDir.resolve("fabric.mod.json")
        if (fmj.exists()) {
            var text = fmj.readText(Charsets.UTF_8)
            if (modmenuVersion.isEmpty()) {
                text = text.replace(Regex(",\\r?\\n\\s*\"modmenu\": \\[\\r?\\n\\s*\"[^\"]+\"\\r?\\n\\s*]"), "")
            }
            text = if (activeMixin.isNotEmpty()) {
                text.replace(
                    Regex("\"mixins\": \\[[^]]*]"),
                    "\"mixins\": [\n    \"$activeMixin\"\n  ]"
                )
            } else {
                text.replace(Regex("\\s*\"mixins\": \\[[^]]*],\\r?\\n"), "\n")
            }
            fmj.writeText(text, Charsets.UTF_8)
        }
    }
}

tasks.named<Jar>("jar") {
    dependsOn(bundleCore)
    from(rootProject.file("LICENSE"))
    from({ bundleCore.map { zipTree(it) } }) {
        exclude("META-INF/**")
    }
    manifest {
        attributes(
            "Implementation-Title" to modName,
            "Implementation-Version" to project.version.toString(),
            "Implementation-Vendor" to modAuthor
        )
    }
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    dependsOn("build")
    from(tasks.named("remapJar"))
    into(rootProject.layout.buildDirectory.dir("libs"))
}

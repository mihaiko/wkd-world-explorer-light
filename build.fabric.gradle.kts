plugins {
    java
    id("net.fabricmc.fabric-loom") version "1.20.2"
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
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    if (modmenuVersion.isNotEmpty()) {
        compileOnly("com.terraformersmc:modmenu:$modmenuVersion") {
            isTransitive = false
        }
    }
    implementation(project(":core"))
    bundleCore(project(":core"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.named<ProcessResources>("processResources") {
    exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "*.mixins.json")
    val packFormat = project.property("pack_format").toString()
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
        "java_version" to javaVersion.toString(),
        "fabric_api_dep_id" to project.property("fabric_api_dep_id").toString(),
        "pack_format" to packFormat
    )
    inputs.properties(props + ("has_modmenu" to modmenuVersion.isNotEmpty()))
    filesMatching(listOf("fabric.mod.json", "pack.mcmeta")) {
        expand(props)
        if (name == "pack.mcmeta" && mcVersion.startsWith("26.")) {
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
            text = text.replace(Regex("\\s*\"mixins\": \\[[^]]*],\\r?\\n"), "\n")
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
    from(tasks.named<Jar>("jar").flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs"))
}

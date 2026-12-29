plugins {
    java
    id("net.neoforged.moddev") version "2.0.152"
}

val modId = rootProject.property("mod_id").toString()
val modVersion = rootProject.property("mod_version").toString()
val modName = rootProject.property("mod_name").toString()
val modAuthor = rootProject.property("mod_author").toString()
val archivesBase = rootProject.property("archives_base_name").toString()
val mcVersion = property("mc_version").toString()
val javaVersion = property("java_version").toString().toInt()

group = rootProject.property("maven_group").toString()
version = "$modVersion+$mcVersion-neoforge"

base {
    archivesName.set(archivesBase)
}

repositories {
    mavenCentral()
    maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
}

sourceSets.named("main") {
    java {
        exclude("gg/wkd/worldexplorer/platform/fabric/**")
        exclude("gg/wkd/worldexplorer/platform/forge/**")
    }
}

neoForge {
    version = property("neoforge_version").toString()

    runs {
        create("client") {
            client()
        }
        create("server") {
            server()
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

val bundleCore = configurations.create("bundleCore") {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

dependencies {
    implementation(project(":core"))
    bundleCore(project(":core"))
    val usesAdditionalRuntimeCp = !mcVersion.startsWith("26.") && mcVersion != "1.21.10" && mcVersion != "1.21.11"
    if (usesAdditionalRuntimeCp && configurations.findByName("additionalRuntimeClasspath") != null) {
        add("additionalRuntimeClasspath", project(":core"))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.named<ProcessResources>("processResources") {
    exclude("fabric.mod.json", "META-INF/mods.toml", "*.mixins.json")
    val packFormat = project.property("pack_format").toString()
    val useMinMaxPackFormat = packFormat.toInt() > 64
    val isLegacyNeo = mcVersion == "1.20.4"
    val props = mapOf(
        "mod_id" to modId,
        "mod_version" to modVersion,
        "mod_name" to modName,
        "mod_description" to rootProject.property("mod_description").toString(),
        "mod_author" to modAuthor,
        "mod_homepage" to rootProject.property("mod_homepage").toString(),
        "mod_issues" to rootProject.property("mod_issues").toString(),
        "mod_license" to rootProject.property("mod_license").toString(),
        "neoforge_loader_range" to project.property("neoforge_loader_range").toString(),
        "neoforge_version_range" to project.property("neoforge_version_range").toString(),
        "mc_range_neoforge" to project.property("mc_range_neoforge").toString(),
        "neoforge_icon_key" to if (mcVersion.startsWith("26.")) "iconFile" else "logoFile",
        "neoforge_legacy_display_test" to if (isLegacyNeo) "\ndisplayTest=\"IGNORE_ALL_VERSION\"" else "",
        "pack_format" to packFormat
    )
    inputs.properties(props + ("use_min_max_pack_format" to useMinMaxPackFormat) + ("is_legacy_neo" to isLegacyNeo))
    filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) {
        expand(props)
        if (name == "pack.mcmeta" && useMinMaxPackFormat) {
            filter { it.replace("\"pack_format\": $packFormat", "\"min_format\": $packFormat,\n    \"max_format\": $packFormat") }
        }
        if (name == "neoforge.mods.toml" && isLegacyNeo) {
            name = "mods.toml"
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

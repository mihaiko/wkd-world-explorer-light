plugins {
    java
    id("net.minecraftforge.gradle") version "7.0.42"
}

val modId = rootProject.property("mod_id").toString()
val modVersion = rootProject.property("mod_version").toString()
val modName = rootProject.property("mod_name").toString()
val modAuthor = rootProject.property("mod_author").toString()
val archivesBase = rootProject.property("archives_base_name").toString()
val mcVersion = property("mc_version").toString()
val forgeVersion = property("forge_version").toString()
val javaVersion = property("java_version").toString().toInt()

group = rootProject.property("maven_group").toString()
version = "$modVersion+$mcVersion-forge"

base {
    archivesName.set(archivesBase)
}

if (rootDir.absolutePath.startsWith("\\\\") || rootDir.absolutePath.contains(" ")) {
    val localRepo = file("${System.getProperty("user.home")}/.gradle/wkd-builds/${rootProject.name}/mavenizer/repo")
    (minecraft as Any).javaClass.getMethod("getMavenizerOutput")
        .invoke(minecraft)
        .let { (it as org.gradle.api.file.DirectoryProperty).set(localRepo) }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    withSourcesJar()
}

sourceSets.named("main") {
    java {
        exclude("gg/wkd/worldexplorer/platform/fabric/**")
        exclude("gg/wkd/worldexplorer/platform/neoforge/**")
    }
}

// Forge 1.20.4+ expects compiled classes and resources in the same directory for dev runs.
sourceSets.configureEach {
    val mergedDir = layout.buildDirectory.dir("sourceSets/$name")
    output.setResourcesDir(mergedDir)
    java.destinationDirectory.set(mergedDir)
}

val bundleCore = configurations.create("bundleCore") {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$forgeVersion"))
    implementation(project(":core"))
    bundleCore(project(":core"))
}

minecraft {
    mappings("official", mcVersion)

    runs {
        register("client") {
            workingDir.set(layout.projectDirectory.dir("run"))
            extraLibraries(bundleCore)
            mods {
                register(modId) {
                    source(sourceSets.main.get())
                }
            }
        }
        register("server") {
            workingDir.set(layout.projectDirectory.dir("run"))
            args("--nogui")
            extraLibraries(bundleCore)
            mods {
                register(modId) {
                    source(sourceSets.main.get())
                }
            }
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.named<ProcessResources>("processResources") {
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml", "*.mixins.json")
    val props = mapOf(
        "mod_id" to modId,
        "mod_version" to modVersion,
        "mod_name" to modName,
        "mod_description" to rootProject.property("mod_description").toString(),
        "mod_author" to modAuthor,
        "mod_homepage" to rootProject.property("mod_homepage").toString(),
        "mod_issues" to rootProject.property("mod_issues").toString(),
        "mod_license" to rootProject.property("mod_license").toString(),
        "forge_loader_range" to project.property("forge_loader_range").toString(),
        "forge_version_range" to project.property("forge_version_range").toString(),
        "mc_range_forge" to project.property("mc_range_forge").toString(),
        "pack_format" to project.property("pack_format").toString()
    )
    inputs.properties(props)
    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
        expand(props)
    }
}

tasks.named<Jar>("jar") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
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

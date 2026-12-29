import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.ReleaseType

plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

stonecutter active "26.4.1-fabric" /* [SC] DO NOT EDIT */

// Redirect intermediate build outputs to local disk when checked out on a network share or path with spaces.
if (rootDir.absolutePath.startsWith("\\\\") || rootDir.absolutePath.contains(" ")) {
    val localBuildRoot = file("${System.getProperty("user.home")}/.gradle/wkd-builds/${rootProject.name}")
    subprojects {
        layout.buildDirectory.set(file("$localBuildRoot/${project.name}"))
    }
}

stonecutter parameters {
    val parts = current.project.split('-', limit = 2)
    val loader = parts[1]

    constants {
        match(loader, "fabric", "neoforge", "forge")
    }

    // Forge 1.16.5 uses Mojang method/field names with MCP class names under official mappings.
    val isForge116 = loader == "forge" && eval(current.version, "<1.17")
    replacements {
        string(isForge116) { replace("com.mojang.blaze3d.platform.InputConstants", "net.minecraft.client.util.InputMappings") }
        string(isForge116) { replace("com.mojang.blaze3d.vertex.PoseStack", "com.mojang.blaze3d.matrix.MatrixStack") }
        string(isForge116) { replace("net.minecraft.SharedConstants", "net.minecraft.util.SharedConstants") }
        string(isForge116) { replace("net.minecraft.resources.ResourceLocation", "net.minecraft.util.ResourceLocation") }
        string(isForge116) { replace("net.minecraft.client.KeyMapping", "net.minecraft.client.settings.KeyBinding") }
        string(isForge116) { replace("net.minecraft.client.gui.Font", "net.minecraft.client.gui.FontRenderer") }
        string(isForge116) { replace("net.minecraft.client.gui.components.AbstractWidget", "net.minecraft.client.gui.widget.Widget") }
        string(isForge116) { replace("Button.OnPress", "Button.IPressable") }
        string(isForge116) { replace("net.minecraft.client.gui.components.Button", "net.minecraft.client.gui.widget.button.Button") }
        string(isForge116) { replace("net.minecraft.client.gui.components.Checkbox", "net.minecraft.client.gui.widget.button.CheckboxButton") }
        string(isForge116) { replace("net.minecraft.client.gui.components.EditBox", "net.minecraft.client.gui.widget.TextFieldWidget") }
        string(isForge116) { replace("net.minecraft.client.gui.screens.Screen", "net.minecraft.client.gui.screen.Screen") }
        string(isForge116) { replace("net.minecraft.client.player.LocalPlayer", "net.minecraft.client.entity.player.ClientPlayerEntity") }
        string(isForge116) { replace("net.minecraft.client.server.IntegratedServer", "net.minecraft.server.integrated.IntegratedServer") }
        string(isForge116) { replace("net.minecraft.network.chat.Component", "net.minecraft.util.text.ITextComponent") }
        string(isForge116) { replace("net.minecraft.network.chat.TextComponent", "net.minecraft.util.text.StringTextComponent") }
        string(isForge116) { replace("net.minecraft.network.chat.TranslatableComponent", "net.minecraft.util.text.TranslationTextComponent") }
        string(isForge116) { replace("net.minecraft.server.level.ServerLevel", "net.minecraft.world.server.ServerWorld") }
        string(isForge116) { replace("net.minecraft.server.level.ServerPlayer", "net.minecraft.entity.player.ServerPlayerEntity") }
        string(isForge116) { replace("net.minecraft.network.FriendlyByteBuf", "net.minecraft.network.PacketBuffer") }
        string(isForge116) { replace("net.minecraft.world.level.chunk.ChunkGenerator", "net.minecraft.world.gen.ChunkGenerator") }
        string(isForge116) { replace("net.minecraft.world.level.biome.BiomeSource", "net.minecraft.world.biome.provider.BiomeProvider") }
        string(isForge116) { replace("net.minecraft.world.level.biome.OverworldBiomeSource", "net.minecraft.world.biome.provider.OverworldBiomeProvider") }

        string(isForge116) { replace("net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator", "net.minecraft.world.gen.NoiseChunkGenerator") }
        string(isForge116) { replace("net.minecraft.world.level.levelgen.NoiseGeneratorSettings", "net.minecraft.world.gen.DimensionSettings") }
        string(isForge116) { replace("net.minecraft.core.Registry", "net.minecraft.util.registry.Registry") }

        regex(isForge116) { replace("\\bNoiseBasedChunkGenerator\\b", "NoiseChunkGenerator", "\\bNoiseChunkGenerator\\b", "NoiseBasedChunkGenerator") }
        regex(isForge116) { replace("\\bNoiseGeneratorSettings\\b", "DimensionSettings", "\\bDimensionSettings\\b", "NoiseGeneratorSettings") }
        regex(isForge116) { replace("\\bInputConstants\\b", "InputMappings", "\\bInputMappings\\b", "InputConstants") }
        regex(isForge116) { replace("\\bPoseStack\\b", "MatrixStack", "\\bMatrixStack\\b", "PoseStack") }
        regex(isForge116) { replace("\\bKeyMapping\\b", "KeyBinding", "\\bKeyBinding\\b", "KeyMapping") }
        regex(isForge116) { replace("\\bFont\\b", "FontRenderer", "\\bFontRenderer\\b", "Font") }
        regex(isForge116) { replace("\\bAbstractWidget\\b", "Widget", "\\bWidget\\b", "AbstractWidget") }
        regex(isForge116) { replace("\\bCheckbox\\b", "CheckboxButton", "\\bCheckboxButton\\b", "Checkbox") }
        regex(isForge116) { replace("\\bEditBox\\b", "TextFieldWidget", "\\bTextFieldWidget\\b", "EditBox") }
        regex(isForge116) { replace("\\bLocalPlayer\\b", "ClientPlayerEntity", "\\bClientPlayerEntity\\b", "LocalPlayer") }
        regex(isForge116) { replace("\\bTranslatableComponent\\b", "TranslationTextComponent", "\\bTranslationTextComponent\\b", "TranslatableComponent") }
        regex(isForge116) { replace("\\bTextComponent\\b", "StringTextComponent", "\\bStringTextComponent\\b", "TextComponent") }
        regex(isForge116) { replace("\\bComponent\\b", "ITextComponent", "\\bITextComponent\\b", "Component") }
        regex(isForge116) { replace("\\bServerLevel\\b", "ServerWorld", "\\bServerWorld\\b", "ServerLevel") }
        regex(isForge116) { replace("\\bServerPlayer\\b", "ServerPlayerEntity", "\\bServerPlayerEntity\\b", "ServerPlayer") }
        regex(isForge116) { replace("\\bFriendlyByteBuf\\b", "PacketBuffer", "\\bPacketBuffer\\b", "FriendlyByteBuf") }
        regex(isForge116) { replace("\\bBiomeSource\\b", "BiomeProvider", "\\bBiomeProvider\\b", "BiomeSource") }
        regex(isForge116) { replace("\\bOverworldBiomeSource\\b", "OverworldBiomeProvider", "\\bOverworldBiomeProvider\\b", "OverworldBiomeSource") }
    }
}

val chiseledBuild = tasks.register("chiseledBuild") {
    group = "project"
    dependsOn(stonecutter.tasks.names("buildAndCollect").map { it.values })
}

// --- Multi-platform publishing (GitHub Releases, Modrinth, CurseForge) ---

val modVersion = property("mod_version").toString()
val modName = property("mod_name").toString()
val archivesBase = property("archives_base_name").toString()
val releaseChangelog = file("CHANGELOG.md").takeIf { it.exists() }?.readText()?.trim().orEmpty()
val isDryRun = providers.gradleProperty("publishDryRun").map { it.toBoolean() }.orElse(true)
val modrinthProjectIdProp = findProperty("modrinth_project_id")?.toString()?.trim().orEmpty()
val curseforgeProjectIdProp = findProperty("curseforge_project_id")?.toString()?.trim().orEmpty()
val githubRepoProp = findProperty("github_repository")?.toString()?.trim().orEmpty()

// Forge and NeoForge have a version of their own for every Minecraft release, so one file rarely covers two.
// Keep this in step with the version ranges in versions/*/gradle.properties and the table in README.md.
fun compatibleMcVersions(mcVersion: String, loader: String): List<String> = when (mcVersion) {
    "1.16.1" -> listOf("1.16.1")
    "1.16.5" -> if (loader == "fabric") listOf("1.16.2", "1.16.3", "1.16.4", "1.16.5") else listOf("1.16.5")
    "1.17.1" -> if (loader == "fabric") listOf("1.17", "1.17.1") else listOf("1.17.1")
    "1.18.2" -> listOf("1.18.2")
    "1.19.2" -> if (loader == "fabric") listOf("1.19.1", "1.19.2") else listOf("1.19.2")
    "1.19.4" -> listOf("1.19.4")
    "1.20.1" -> if (loader == "fabric") listOf("1.20", "1.20.1") else listOf("1.20.1")
    "1.20.4" -> if (loader == "fabric") listOf("1.20.3", "1.20.4") else listOf("1.20.4")
    "1.20.6" -> if (loader == "fabric") listOf("1.20.5", "1.20.6") else listOf("1.20.6")
    "1.21.1" -> if (loader == "fabric") listOf("1.21", "1.21.1") else listOf("1.21.1")
    "1.21.4" -> listOf("1.21.4")
    "1.21.5" -> listOf("1.21.5")
    "1.21.8" -> listOf("1.21.6", "1.21.7", "1.21.8")
    "1.21.10" -> listOf("1.21.9", "1.21.10")
    "1.21.11" -> listOf("1.21.11")
    "26.1.2" -> listOf("26.1", "26.1.1", "26.1.2")
    "26.2" -> listOf("26.2")
    "26.3" -> listOf("26.3")
    "26.4.1" -> listOf("26.4", "26.4.1")
    else -> listOf(mcVersion)
}

publishMods {
    dryRun.set(isDryRun)
    changelog.set(releaseChangelog)
    type.set(ReleaseType.STABLE)
    version.set(modVersion)
    displayName.set("$modName $modVersion")

    github {
        repository.set(githubRepoProp)
        accessToken.set(providers.environmentVariable("GITHUB_TOKEN").orElse(providers.gradleProperty("github_token")))
        commitish.set("main")
        tagName.set("v$modVersion")
        allowEmptyFiles.set(true)
        additionalFiles.from(fileTree(layout.buildDirectory.dir("libs")) { include("*.jar") })
    }
}

tasks.named("publishGithub") {
    dependsOn(chiseledBuild)
}

subprojects {
    if (name == "core") return@subprojects

    apply(plugin = "me.modmuss50.mod-publish-plugin")

    afterEvaluate {
        val parts = name.split('-', limit = 2)
        val mcVer = parts[0]
        val loader = parts[1]
        val loaderLabel = when (loader) {
            "fabric" -> "Fabric"
            "neoforge" -> "NeoForge"
            "forge" -> "Forge"
            else -> loader
        }
        val mcVersions = compatibleMcVersions(mcVer, loader)
        val hasModMenu = findProperty("modmenu_version")?.toString()?.trim().orEmpty().isNotEmpty()
        val jarFile = rootProject.layout.buildDirectory.file("libs/$archivesBase-$modVersion+$name.jar")

        extensions.configure<ModPublishExtension>("publishMods") {
            dryRun.set(isDryRun)
            file.set(jarFile)
            changelog.set(releaseChangelog)
            type.set(ReleaseType.STABLE)
            version.set("$modVersion+$name")
            displayName.set("$modName $modVersion ($mcVer $loaderLabel)")
            modLoaders.add(loader)

            if (modrinthProjectIdProp.isNotEmpty() || isDryRun.get()) {
                modrinth {
                    projectId.set(modrinthProjectIdProp.ifEmpty { "DRY_RUN_MODRINTH_ID" })
                    accessToken.set(providers.environmentVariable("MODRINTH_TOKEN").orElse(providers.gradleProperty("modrinth_token")))
                    minecraftVersions.addAll(mcVersions)
                    environment.set(CLIENT_ONLY_SERVER_OPTIONAL)
                    if (loader == "fabric") {
                        requires("fabric-api")
                        if (hasModMenu) {
                            optional("modmenu")
                        }
                    }
                }
            }

            if (curseforgeProjectIdProp.isNotEmpty() || isDryRun.get()) {
                curseforge {
                    projectId.set(curseforgeProjectIdProp.ifEmpty { "000000" })
                    accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN").orElse(providers.gradleProperty("curseforge_token")))
                    minecraftVersions.addAll(mcVersions)
                    client.set(true)
                    server.set(false)
                    if (loader == "fabric") {
                        requires("fabric-api")
                        if (hasModMenu) {
                            optional("modmenu")
                        }
                    }
                }
            }
        }

        tasks.matching { it.name.startsWith("publish") && it.name != "publish" }.configureEach {
            dependsOn(chiseledBuild)
        }
    }
}

tasks.register("publishAllModrinth") {
    group = "publishing"
    dependsOn(subprojects.filter { it.name != "core" }.map { ":${it.name}:publishModrinth" })
}

tasks.register("publishAllCurseforge") {
    group = "publishing"
    dependsOn(subprojects.filter { it.name != "core" }.map { ":${it.name}:publishCurseforge" })
}

tasks.register("publishAllPlatforms") {
    group = "publishing"
    dependsOn("publishGithub", "publishAllModrinth", "publishAllCurseforge")
}

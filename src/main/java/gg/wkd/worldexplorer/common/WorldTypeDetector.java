package gg.wkd.worldexplorer.common;

import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

//? if <1.18 {
/*import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.OverworldBiomeSource;
import java.util.Optional;
*///?}

/**
 * Server-safe detector for the kind of Overworld a world has (never imports net.minecraft.client.*).
 */
public final class WorldTypeDetector {
    private WorldTypeDetector() {
    }

    public static WorldType detect(ServerLevel overworld) {
        if (overworld == null) {
            return WorldType.DEFAULT;
        }
        try {
            return isLargeBiomes(overworld.getChunkSource().getGenerator(), overworld.getSeed())
                    ? WorldType.LARGE_BIOMES
                    : WorldType.DEFAULT;
        } catch (Throwable ignored) {
            // Fall back cleanly to DEFAULT for custom worldgen mods.
            return WorldType.DEFAULT;
        }
    }

    /**
     * True for worlds World Explorer can't draw: Superflat, Amplified, Single Biome, Debug,
     * and worlds whose generation comes from a mod or a datapack with its own biomes.
     */
    public static boolean isCustom(ServerLevel overworld) {
        if (overworld == null) {
            return false;
        }
        try {
            return !isNormalGenerator(overworld.getChunkSource().getGenerator(), overworld.getSeed())
                    || hasModdedBiomes(overworld);
        } catch (Throwable ignored) {
            // Better no warning than one on every world.
            return false;
        }
    }

    static boolean isLargeBiomes(ChunkGenerator generator, long seed) {
        //? if >=1.19 {
        return generator instanceof NoiseBasedChunkGenerator
                && ((NoiseBasedChunkGenerator) generator).generatorSettings().is(NoiseGeneratorSettings.LARGE_BIOMES);
        //?} else if >=1.18 {
        /*return generator instanceof NoiseBasedChunkGenerator
                && ((NoiseBasedChunkGenerator) generator).stable(seed, NoiseGeneratorSettings.LARGE_BIOMES);
        *///?} else {
        /*// Read it the way the game saves it. A field's own name differs between development and the released game.
        BiomeSource biomes = generator.getBiomeSource();
        if (!(biomes instanceof OverworldBiomeSource)) {
            return false;
        }
        Optional<JsonElement> saved = OverworldBiomeSource.CODEC.encodeStart(JsonOps.INSTANCE, (OverworldBiomeSource) biomes).result();
        return saved.isPresent()
                && saved.get().getAsJsonObject().has("large_biomes")
                && saved.get().getAsJsonObject().get("large_biomes").getAsBoolean();
        *///?}
    }

    static boolean isNormalGenerator(ChunkGenerator generator, long seed) {
        if (!(generator instanceof NoiseBasedChunkGenerator)) {
            return false;
        }
        NoiseBasedChunkGenerator noise = (NoiseBasedChunkGenerator) generator;
        //? if >=1.19 {
        return (noise.generatorSettings().is(NoiseGeneratorSettings.OVERWORLD)
                || noise.generatorSettings().is(NoiseGeneratorSettings.LARGE_BIOMES))
                && generator.getBiomeSource().possibleBiomes().size() > 1;
        //?} else if >=1.18 {
        /*return (noise.stable(seed, NoiseGeneratorSettings.OVERWORLD)
                || noise.stable(seed, NoiseGeneratorSettings.LARGE_BIOMES))
                && generator.getBiomeSource().possibleBiomes().size() > 1;
        *///?} else if >=1.16.5 {
        /*return noise.stable(seed, NoiseGeneratorSettings.OVERWORLD)
                && generator.getBiomeSource() instanceof OverworldBiomeSource;
        *///?} else {
        /*return noise.stable(seed, NoiseGeneratorSettings.Preset.OVERWORLD)
                && generator.getBiomeSource() instanceof OverworldBiomeSource;
        *///?}
    }

    private static boolean hasModdedBiomes(ServerLevel overworld) {
        //? if >=1.18 {
        return overworld.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream()
                .anyMatch(biome -> biome.unwrapKey().map(key -> !isVanillaId(biomeId(key))).orElse(true));
        //?} else if >=1.16.5 {
        /*return hasModdedIds(overworld.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).keySet());
        *///?} else {
        /*return hasModdedIds(Registry.BIOME.keySet());
        *///?}
    }

    //? if >=1.21.11 {
    private static Object biomeId(net.minecraft.resources.ResourceKey<?> key) {
        return key.identifier();
    }
    //?} else if >=1.18 {
    /*private static Object biomeId(net.minecraft.resources.ResourceKey<?> key) {
        return key.location();
    }
    *///?}

    /** True if any of the registry names comes from a mod or a datapack. */
    public static boolean hasModdedIds(Iterable<?> ids) {
        for (Object id : ids) {
            if (!isVanillaId(id)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isVanillaId(Object id) {
        return String.valueOf(id).startsWith("minecraft:");
    }
}

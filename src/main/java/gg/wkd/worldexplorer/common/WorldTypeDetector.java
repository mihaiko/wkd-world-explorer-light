package gg.wkd.worldexplorer.common;

import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

//? if >=1.18 {
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
//?} else {
/*import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.OverworldBiomeSource;
import java.lang.reflect.Field;
import java.util.Locale;
*///?}

/**
 * Server-safe Large Biomes detector (never imports net.minecraft.client.*).
 */
public final class WorldTypeDetector {
    private WorldTypeDetector() {
    }

    public static WorldType detect(ServerLevel overworld) {
        if (overworld == null) {
            return WorldType.DEFAULT;
        }
        try {
            ChunkGenerator generator = overworld.getChunkSource().getGenerator();
            //? if >=1.19 {
            if (generator instanceof NoiseBasedChunkGenerator) {
                NoiseBasedChunkGenerator noise = (NoiseBasedChunkGenerator) generator;
                if (noise.generatorSettings().is(NoiseGeneratorSettings.LARGE_BIOMES)) {
                    return WorldType.LARGE_BIOMES;
                }
            }
            //?} else if >=1.18 {
            /*if (generator instanceof NoiseBasedChunkGenerator) {
                NoiseBasedChunkGenerator noise = (NoiseBasedChunkGenerator) generator;
                if (noise.stable(overworld.getSeed(), NoiseGeneratorSettings.LARGE_BIOMES)) {
                    return WorldType.LARGE_BIOMES;
                }
            }
            *///?} else {
            /*BiomeSource biomeSource = generator.getBiomeSource();
            if (biomeSource instanceof OverworldBiomeSource) {
                for (Field field : OverworldBiomeSource.class.getDeclaredFields()) {
                    if (field.getType() == boolean.class) {
                        String name = field.getName().toLowerCase(Locale.ROOT);
                        if (name.contains("large")) {
                            field.setAccessible(true);
                            return field.getBoolean(biomeSource) ? WorldType.LARGE_BIOMES : WorldType.DEFAULT;
                        }
                    }
                }
            }
            *///?}
        } catch (Throwable ignored) {
            // Fall back cleanly to DEFAULT for custom worldgen mods.
        }
        return WorldType.DEFAULT;
    }
}

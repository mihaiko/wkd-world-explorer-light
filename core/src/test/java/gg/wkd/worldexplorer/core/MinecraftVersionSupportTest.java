package gg.wkd.worldexplorer.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinecraftVersionSupportTest {

    @Test
    void detectsLargeBiomesSupport() {
        assertFalse(MinecraftVersionSupport.supportsLargeBiomes("1.2.5"));
        assertTrue(MinecraftVersionSupport.supportsLargeBiomes("1.3.1"));
        assertTrue(MinecraftVersionSupport.supportsLargeBiomes("1.16.1"));
        assertTrue(MinecraftVersionSupport.supportsLargeBiomes("26.4.1"));
        assertTrue(MinecraftVersionSupport.supportsLargeBiomes("latest"));
    }

    @Test
    void normalizesLoaderDecoratedVersions() {
        assertEquals("1.20.1", MinecraftVersionSupport.normalizeVersion("1.20.1-forge"));
        assertEquals("1.16.1", MinecraftVersionSupport.normalizeVersion("1.16.1+fabric"));
        assertEquals("26.4-snapshot-8", MinecraftVersionSupport.normalizeVersion("26.4-snapshot-8"));
        assertEquals("latest", MinecraftVersionSupport.normalizeVersion(""));
    }

    @Test
    void parsesNumericAndTextSeeds() {
        assertEquals(123456789L, SeedParser.parse("123456789").getAsLong());
        assertEquals(-9223372036854775808L, SeedParser.parse("-9223372036854775808").getAsLong());
        // Unsigned 64-bit values wrap to signed 64-bit two's complement.
        assertEquals(-1L, SeedParser.parse("18446744073709551615").getAsLong());
        assertThrows(IllegalArgumentException.class, () -> SeedParser.parse("99999999999999999999999999999"));
        assertEquals("glacier".hashCode(), SeedParser.parse("glacier").getAsLong());
        assertFalse(SeedParser.parse("   ").isPresent());
    }

    @Test
    void extractsSeedFromLocalizedChatMessages() {
        assertEquals(-4294967296L, SeedParser.extractFromChatMessage("Seed: [-4294967296]").getAsLong());
        assertEquals(8675309L, SeedParser.extractFromChatMessage("Graine : [8675309]").getAsLong());
        assertEquals(100L, SeedParser.extractFromChatMessage("World seed is 100").getAsLong());
        assertFalse(SeedParser.extractFromChatMessage("You do not have permission").isPresent());
    }
}

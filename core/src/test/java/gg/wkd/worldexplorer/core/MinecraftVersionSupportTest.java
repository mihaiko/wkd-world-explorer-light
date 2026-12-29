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
    void firstReleasesGetTheirOwnNameInLinks() {
        // In links "1.21" means 1.21.11, so the game's own "1.21" goes out as 1.21.0.
        assertEquals("1.21.0", MinecraftVersionSupport.toLinkVersion("1.21"));
        assertEquals("1.20.0", MinecraftVersionSupport.toLinkVersion("1.20"));
        assertEquals("1.19.0", MinecraftVersionSupport.toLinkVersion("1.19"));
        assertEquals("1.17.0", MinecraftVersionSupport.toLinkVersion("1.17-fabric"));
        assertEquals("1.21.11", MinecraftVersionSupport.toLinkVersion("1.21.11"));
        assertEquals("26.4", MinecraftVersionSupport.toLinkVersion("26.4"));
        assertEquals("26.4.1", MinecraftVersionSupport.toLinkVersion("26.4.1"));
        assertEquals("latest", MinecraftVersionSupport.toLinkVersion(""));
    }

    @Test
    void parsesNumericAndTextSeeds() {
        assertEquals(123456789L, SeedParser.parse("123456789").getAsLong());
        assertEquals(-9223372036854775808L, SeedParser.parse("-9223372036854775808").getAsLong());
        assertEquals(5L, SeedParser.parse("+5").getAsLong());
        // The game treats numbers that don't fit as text.
        assertEquals(-929656225L, SeedParser.parse("10000000000000000000").getAsLong());
        assertEquals("99999999999999999999".hashCode(), SeedParser.parse("99999999999999999999").getAsLong());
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

    @Test
    void onlyWholeSeedAnswersCountInPlainChat() {
        assertEquals(-42L, SeedParser.extractFromAnswerLine("Seed: [-42]").getAsLong());
        assertEquals(42L, SeedParser.extractFromAnswerLine("  world seed: 42 ").getAsLong());
        assertEquals(100L, SeedParser.extractFromAnswerLine("The world seed is 100.").getAsLong());
        assertFalse(SeedParser.extractFromAnswerLine("[Shop] Wheat Seeds x64 for $5").isPresent());
        assertFalse(SeedParser.extractFromAnswerLine("Steve: my seed farm is at 1200 70 -300").isPresent());
        assertFalse(SeedParser.extractFromAnswerLine("<Steve> Seed: 5").isPresent());
        assertFalse(SeedParser.extractFromAnswerLine("Seed: 5 diamonds").isPresent());
        assertFalse(SeedParser.extractFromAnswerLine(null).isPresent());
    }
}

package gg.wkd.worldexplorer.core;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * The fingerprint of a world's seed that servers send to every client up to Minecraft 26.3
 * (BiomeManager.obfuscateSeed: the first 8 bytes of the seed's SHA-256). It cannot be turned
 * back into the seed, but it tells whether a seed belongs to the world the player is in.
 * Minecraft 26.4 stopped sending it.
 */
public final class WorldHash {
    private WorldHash() {
    }

    public static long of(long seed) {
        byte[] input = new byte[8];
        for (int i = 0; i < 8; i++) {
            input[i] = (byte) (seed >>> (8 * i));
        }
        byte[] digest;
        try {
            digest = MessageDigest.getInstance("SHA-256").digest(input);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
        long out = 0L;
        for (int i = 7; i >= 0; i--) {
            out = (out << 8) | (digest[i] & 0xFFL);
        }
        return out;
    }

    /** True when the seed is known to belong to the world with this fingerprint. */
    public static boolean matches(Long worldHash, long seed) {
        return worldHash != null && worldHash == of(seed);
    }
}

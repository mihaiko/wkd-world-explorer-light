package gg.wkd.worldexplorer.core;

import java.math.BigInteger;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SeedParser {
    private static final Pattern NUMERIC_SEED = Pattern.compile("^[+-]?\\d+$");
    private static final Pattern BRACKETED_NUMBER = Pattern.compile("\\[\\s*([+-]?\\d+)\\s*]");
    private static final Pattern ANY_LONG = Pattern.compile("(?<![\\w.])([+-]?\\d+)(?![\\w.])");
    private static final BigInteger MIN_SIGNED_64 = BigInteger.ONE.shiftLeft(63).negate();
    private static final BigInteger MAX_UNSIGNED_64 = BigInteger.ONE.shiftLeft(64).subtract(BigInteger.ONE);

    private SeedParser() {
    }

    /**
     * Parses a seed string using Java Edition rules:
     * numeric values in [-2^63, 2^64 - 1] convert to a signed 64-bit long,
     * non-numeric strings hash via String.hashCode(), and blank input returns empty.
     *
     * @throws IllegalArgumentException if a numeric seed is outside the 64-bit range.
     */
    public static OptionalLong parse(String raw) {
        if (raw == null) {
            return OptionalLong.empty();
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return OptionalLong.empty();
        }
        if (NUMERIC_SEED.matcher(trimmed).matches()) {
            BigInteger value = new BigInteger(trimmed);
            if (value.compareTo(MIN_SIGNED_64) < 0 || value.compareTo(MAX_UNSIGNED_64) > 0) {
                throw new IllegalArgumentException("Numeric seed is outside the 64-bit seed range.");
            }
            return OptionalLong.of(value.longValue());
        }
        return OptionalLong.of((long) trimmed.hashCode());
    }

    public static OptionalLong tryParse(String raw) {
        try {
            return parse(raw);
        } catch (IllegalArgumentException ignored) {
            return OptionalLong.empty();
        }
    }

    /**
     * Extracts a signed 64-bit seed from a vanilla or customized /seed chat message
     * such as "Seed: [-123456789]" or "Seed: 123456789".
     */
    public static OptionalLong extractFromChatMessage(String text) {
        if (text == null || text.trim().isEmpty()) {
            return OptionalLong.empty();
        }
        Matcher bracketed = BRACKETED_NUMBER.matcher(text);
        if (bracketed.find()) {
            return tryParse(bracketed.group(1));
        }
        Matcher anyNumber = ANY_LONG.matcher(text);
        if (anyNumber.find()) {
            return tryParse(anyNumber.group(1));
        }
        return OptionalLong.empty();
    }
}

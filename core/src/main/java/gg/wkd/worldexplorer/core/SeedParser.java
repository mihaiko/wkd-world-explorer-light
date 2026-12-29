package gg.wkd.worldexplorer.core;

import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SeedParser {
    private static final Pattern BRACKETED_NUMBER = Pattern.compile("\\[\\s*([+-]?\\d+)\\s*]");
    private static final Pattern ANY_LONG = Pattern.compile("(?<![\\w.])([+-]?\\d+)(?![\\w.])");
    /** A whole chat line that is a seed answer, such as "Seed: [123]" or "World seed: 123". */
    private static final Pattern SEED_ANSWER_LINE = Pattern.compile(
            "^\\s*(?:the\\s+)?(?:world\\s+)?seed\\s*(?::|=|\\bis\\b)\\s*(?:\\[\\s*([+-]?\\d+)\\s*]|([+-]?\\d+))\\s*\\.?\\s*$",
            Pattern.CASE_INSENSITIVE
    );

    private SeedParser() {
    }

    /**
     * Parses a seed the way Minecraft Java Edition does (WorldOptions.parseSeed):
     * whatever fits a signed 64-bit number is that number, and everything else, longer
     * numbers included, is the text's hashCode(). Blank input returns empty.
     */
    public static OptionalLong parse(String raw) {
        if (raw == null) {
            return OptionalLong.empty();
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(trimmed));
        } catch (NumberFormatException ignored) {
            return OptionalLong.of((long) trimmed.hashCode());
        }
    }

    /**
     * Finds the seed inside a message that is already known to be the game's own /seed answer,
     * such as "Seed: [-123456789]" in any language.
     */
    public static OptionalLong extractFromChatMessage(String text) {
        if (text == null || text.trim().isEmpty()) {
            return OptionalLong.empty();
        }
        Matcher bracketed = BRACKETED_NUMBER.matcher(text);
        if (bracketed.find()) {
            return exactLong(bracketed.group(1));
        }
        Matcher anyNumber = ANY_LONG.matcher(text);
        if (anyNumber.find()) {
            return exactLong(anyNumber.group(1));
        }
        return OptionalLong.empty();
    }

    /**
     * Reads the seed from a plain chat line, only when the whole line is a seed answer.
     * Other lines that mention seeds and numbers (shops, players talking) return empty.
     */
    public static OptionalLong extractFromAnswerLine(String text) {
        if (text == null) {
            return OptionalLong.empty();
        }
        Matcher answer = SEED_ANSWER_LINE.matcher(text);
        if (!answer.matches()) {
            return OptionalLong.empty();
        }
        return exactLong(answer.group(1) != null ? answer.group(1) : answer.group(2));
    }

    private static OptionalLong exactLong(String digits) {
        try {
            return OptionalLong.of(Long.parseLong(digits));
        } catch (NumberFormatException ignored) {
            return OptionalLong.empty();
        }
    }
}

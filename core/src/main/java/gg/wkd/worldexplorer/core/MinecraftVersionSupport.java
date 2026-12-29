package gg.wkd.worldexplorer.core;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MinecraftVersionSupport {
    private static final Pattern RELEASE_PREFIX = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:[\\s._-].*)?$");
    private static final Pattern FIRST_RELEASE = Pattern.compile("^1\\.\\d+$");
    private static final Pattern LOADER_SUFFIX = Pattern.compile("(?i)(?:[-+ ]+(?:fabric|neoforge|forge|quilt|optifine|modded).*)$");

    private MinecraftVersionSupport() {
    }

    public static String normalizeVersion(String rawVersion) {
        if (rawVersion == null) {
            return "latest";
        }
        String trimmed = rawVersion.trim();
        if (trimmed.isEmpty()) {
            return "latest";
        }
        String cleaned = LOADER_SUFFIX.matcher(trimmed).replaceFirst("").trim();
        return cleaned.isEmpty() ? "latest" : cleaned;
    }

    /**
     * The version name World Explorer links use. The game calls the first release of a 1.x line
     * just "1.21", but in links "1.21" has always meant the newest one (1.21.11), so the first
     * one is sent as "1.21.0". The 26.x names are the same in both.
     */
    public static String toLinkVersion(String rawVersion) {
        String version = normalizeVersion(rawVersion);
        return FIRST_RELEASE.matcher(version).matches() ? version + ".0" : version;
    }

    public static boolean supportsLargeBiomes(String rawVersion) {
        String version = normalizeVersion(rawVersion);
        if ("latest".equalsIgnoreCase(version)) {
            return true;
        }
        Matcher release = RELEASE_PREFIX.matcher(version);
        if (release.matches()) {
            int major = Integer.parseInt(release.group(1));
            int minor = Integer.parseInt(release.group(2));
            return major > 1 || minor >= 3;
        }
        return true;
    }
}

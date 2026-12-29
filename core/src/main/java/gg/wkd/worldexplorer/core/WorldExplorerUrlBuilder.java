package gg.wkd.worldexplorer.core;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.Map;

public final class WorldExplorerUrlBuilder {
    private WorldExplorerUrlBuilder() {
    }

    public static String normalizeBaseUrl(String rawBaseUrl) {
        if (rawBaseUrl == null || rawBaseUrl.trim().isEmpty()) {
            return ModConstants.DEFAULT_BASE_URL;
        }
        String candidate = rawBaseUrl.trim();
        int queryIdx = candidate.indexOf('?');
        if (queryIdx >= 0) {
            candidate = candidate.substring(0, queryIdx);
        }
        int hashIdx = candidate.indexOf('#');
        if (hashIdx >= 0) {
            candidate = candidate.substring(0, hashIdx);
        }
        try {
            URI uri = URI.create(candidate);
            String scheme = uri.getScheme();
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
                return ModConstants.DEFAULT_BASE_URL;
            }
            if (uri.getHost() == null || uri.getHost().isEmpty()) {
                return ModConstants.DEFAULT_BASE_URL;
            }
            return candidate;
        } catch (IllegalArgumentException ignored) {
            return ModConstants.DEFAULT_BASE_URL;
        }
    }

    /**
     * Returns the sanitized base World Explorer URL without any world parameters.
     */
    public static String buildBareUrl(String baseUrl) {
        return normalizeBaseUrl(baseUrl) + '?' + ModConstants.LINK_TAG;
    }

    /**
     * Converts Minecraft yaw (degrees: 0=South, +90=West, +-180=North, -90=East)
     * to World Explorer 3D yaw (radians in (-pi, pi]: 0=North, +pi/2=West, -pi/2=East, pi=South).
     */
    public static double toWorldExplorerYaw(float minecraftYawDegrees) {
        double radians = Math.toRadians(180.0 - (double) minecraftYawDegrees);
        double wrapped = Math.atan2(Math.sin(radians), Math.cos(radians));
        double rounded = Math.round(wrapped * 10000.0) / 10000.0;
        if (rounded == 0.0) {
            return 0.0;
        }
        if (rounded > 3.1416) {
            return 3.1416;
        }
        if (rounded < -3.1416) {
            return -3.1416;
        }
        return rounded;
    }

    public static boolean resolveUse3D(ViewMode viewMode) {
        return viewMode != ViewMode.VIEW_2D;
    }

    /**
     * Builds a World Explorer URL for the current world state.
     * Omits `y` so terrain is shown at the surface without slicing.
     *
     * @throws IllegalArgumentException if seed is null or dimension is unsupported without Overworld fallback.
     */
    public static String buildContextUrl(UrlBuildRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Build request must not be null.");
        }
        if (request.seed == null) {
            throw new IllegalArgumentException("A seed is required to build a context-aware World Explorer link.");
        }

        WorldContext ctx = request.context;
        if (!ctx.isSupportedDimension() && !request.fallbackToOverworld) {
            throw new IllegalArgumentException("Unsupported dimension: " + ctx.getRawDimensionId());
        }

        String baseUrl = normalizeBaseUrl(request.baseUrl);
        String version = MinecraftVersionSupport.normalizeVersion(ctx.getMcVersion());
        WorldType worldType = request.worldType != null ? request.worldType : WorldType.DEFAULT;
        boolean usingFallbackOverworld = !ctx.isSupportedDimension();
        DimensionType targetDim = usingFallbackOverworld ? DimensionType.OVERWORLD : ctx.getDimension();

        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("seed", Long.toString(request.seed));
        params.put("edition", "java");
        params.put("version", MinecraftVersionSupport.toLinkVersion(version));
        if (worldType == WorldType.LARGE_BIOMES && MinecraftVersionSupport.supportsLargeBiomes(version)) {
            params.put("worldType", WorldType.LARGE_BIOMES.getId());
        }
        params.put("dimension", Integer.toString(targetDim.getUrlId()));

        // Omit `y` so Overworld/End stay uncut and the Nether uses its default surface view.
        // Always include zoom as a fallback when 3D is unavailable.
        double zoom = roundTo(
                clamp(request.zoom2d, ModConstants.MIN_ZOOM_2D, ModConstants.MAX_ZOOM_2D),
                6
        );
        boolean use3d = resolveUse3D(request.viewMode);

        if (!usingFallbackOverworld) {
            double clampedX = clamp(ctx.getX(), -ModConstants.WORLD_BORDER, ModConstants.WORLD_BORDER);
            double clampedZ = clamp(ctx.getZ(), -ModConstants.WORLD_BORDER, ModConstants.WORLD_BORDER);
            int pinX = clampInt((int) Math.floor(clampedX), -(int) ModConstants.WORLD_BORDER, (int) ModConstants.WORLD_BORDER);
            int pinZ = clampInt((int) Math.floor(clampedZ), -(int) ModConstants.WORLD_BORDER, (int) ModConstants.WORLD_BORDER);

            params.put("x", formatDecimal(roundTo(clampedX, 3)));
            params.put("z", formatDecimal(roundTo(clampedZ, 3)));
            params.put("zoom", formatDecimal(zoom));
            params.put("px", Integer.toString(pinX));
            params.put("pz", Integer.toString(pinZ));

            if (use3d) {
                double yaw = toWorldExplorerYaw(ctx.getPlayerYawDegrees());
                double distance = roundTo(
                        clamp(request.distance3d, ModConstants.MIN_DISTANCE_3D, ModConstants.MAX_DISTANCE_3D),
                        3
                );
                int pinY = clampInt(ctx.getBlockY(), ModConstants.MIN_BLOCK_Y, ModConstants.MAX_BLOCK_Y);
                params.put("yaw", formatDecimal(yaw));
                params.put("distance", formatDecimal(distance));
                params.put("py", Integer.toString(pinY));
            }
        } else {
            // Fall back to default Overworld view without reusing custom-dimension coordinates.
            params.put("zoom", formatDecimal(zoom));
            if (use3d) {
                double distance = roundTo(
                        clamp(request.distance3d, ModConstants.MIN_DISTANCE_3D, ModConstants.MAX_DISTANCE_3D),
                        3
                );
                params.put("yaw", "0");
                params.put("distance", formatDecimal(distance));
            }
        }

        StringBuilder sb = new StringBuilder(baseUrl);
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            sb.append(first ? '?' : '&');
            first = false;
            sb.append(encodeParam(entry.getKey())).append('=').append(encodeParam(entry.getValue()));
        }
        return sb.append('&').append(ModConstants.LINK_TAG).toString();
    }

    private static String encodeParam(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 not supported", e);
        }
    }

    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double roundTo(double value, int decimals) {
        double scale = Math.pow(10.0, decimals);
        double rounded = Math.round(value * scale) / scale;
        return rounded == 0.0 ? 0.0 : rounded;
    }

    private static String formatDecimal(double value) {
        if (value == 0.0) {
            return "0";
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    public static final class UrlBuildRequest {
        public final String baseUrl;
        public final WorldContext context;
        public final Long seed;
        public final WorldType worldType;
        public final ViewMode viewMode;
        public final double zoom2d;
        public final double distance3d;
        public final boolean fallbackToOverworld;

        public UrlBuildRequest(
                String baseUrl,
                WorldContext context,
                Long seed,
                WorldType worldType,
                ViewMode viewMode,
                double zoom2d,
                double distance3d,
                boolean fallbackToOverworld
        ) {
            this.baseUrl = baseUrl;
            this.context = context;
            this.seed = seed;
            this.worldType = worldType;
            this.viewMode = viewMode;
            this.zoom2d = zoom2d;
            this.distance3d = distance3d;
            this.fallbackToOverworld = fallbackToOverworld;
        }
    }
}

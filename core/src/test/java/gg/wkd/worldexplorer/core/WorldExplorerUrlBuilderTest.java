package gg.wkd.worldexplorer.core;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WorldExplorerUrlBuilderTest {

    @Test
    void yawConversionMatchesWorldExplorerForwardVector() {
        // North (MC +-180) -> WE 0
        assertEquals(0.0, WorldExplorerUrlBuilder.toWorldExplorerYaw(180f), 1e-4);
        assertEquals(0.0, WorldExplorerUrlBuilder.toWorldExplorerYaw(-180f), 1e-4);
        // West (MC +90) -> WE +pi/2
        assertEquals(Math.PI / 2.0, WorldExplorerUrlBuilder.toWorldExplorerYaw(90f), 1e-3);
        // East (MC -90 / +270) -> WE -pi/2
        assertEquals(-Math.PI / 2.0, WorldExplorerUrlBuilder.toWorldExplorerYaw(-90f), 1e-3);
        assertEquals(-Math.PI / 2.0, WorldExplorerUrlBuilder.toWorldExplorerYaw(270f), 1e-3);
        // South (MC 0) -> WE +-pi
        assertEquals(Math.PI, Math.abs(WorldExplorerUrlBuilder.toWorldExplorerYaw(0f)), 1e-3);
    }

    @Test
    void view3dIncludes3dParamsAndFallbackZoomWithoutCuttingTerrain() {
        WorldContext ctx = new WorldContext(
                "26.4.1", DimensionType.OVERWORLD, "minecraft:overworld",
                123.4567, 72.8, -456.7891,
                90.0f, true, null, -1234567890123456789L, WorldType.LARGE_BIOMES
        );

        String url = WorldExplorerUrlBuilder.buildContextUrl(new WorldExplorerUrlBuilder.UrlBuildRequest(
                ModConstants.DEFAULT_BASE_URL, ctx, ctx.getDirectSeed(), ctx.getDirectWorldType(),
                ViewMode.VIEW_3D, 0.5, ModConstants.DEFAULT_DISTANCE_3D, false
        ));

        Map<String, String> params = parseQuery(url);
        assertEquals("-1234567890123456789", params.get("seed"));
        assertEquals("java", params.get("edition"));
        assertEquals("26.4.1", params.get("version"));
        assertEquals("large-biomes", params.get("worldType"));
        assertEquals("0", params.get("dimension"));
        assertEquals("123.457", params.get("x"));
        assertEquals("-456.789", params.get("z"));
        assertEquals("0.5", params.get("zoom"));
        assertEquals("123", params.get("px"));
        assertEquals("-457", params.get("pz"));
        assertEquals("72", params.get("py"));
        assertEquals("1.5708", params.get("yaw"));
        assertEquals("60", params.get("distance"));
        assertEquals("wkd-mod", params.get("utm_source"));
        // Surface-only: omit y so terrain is not sliced.
        assertFalse(params.containsKey("y"));
    }

    @Test
    void view2dOmits3dParams() {
        WorldContext ctx = new WorldContext(
                "1.16.1", DimensionType.NETHER, "minecraft:the_nether",
                -10.2, 64.0, 20.8,
                0.0f, true, null, 42L, WorldType.DEFAULT
        );

        String url = WorldExplorerUrlBuilder.buildContextUrl(new WorldExplorerUrlBuilder.UrlBuildRequest(
                ModConstants.DEFAULT_BASE_URL, ctx, 42L, WorldType.DEFAULT,
                ViewMode.VIEW_2D, 0.5, ModConstants.DEFAULT_DISTANCE_3D, false
        ));

        Map<String, String> params = parseQuery(url);
        assertEquals("42", params.get("seed"));
        assertEquals("1.16.1", params.get("version"));
        assertEquals("-1", params.get("dimension"));
        assertEquals("0.5", params.get("zoom"));
        assertEquals("-11", params.get("px"));
        assertEquals("20", params.get("pz"));
        assertEquals("wkd-mod", params.get("utm_source"));
        assertFalse(params.containsKey("worldType"));
        assertFalse(params.containsKey("y"));
        assertFalse(params.containsKey("yaw"));
        assertFalse(params.containsKey("distance"));
        assertFalse(params.containsKey("py"));
    }

    @Test
    void firstReleaseOpensItsOwnMap() {
        WorldContext ctx = new WorldContext(
                "1.21", DimensionType.OVERWORLD, "minecraft:overworld",
                0, 64, 0, 0f, true, null, 1L, WorldType.DEFAULT
        );
        String url = WorldExplorerUrlBuilder.buildContextUrl(new WorldExplorerUrlBuilder.UrlBuildRequest(
                ModConstants.DEFAULT_BASE_URL, ctx, 1L, WorldType.DEFAULT,
                ViewMode.VIEW_3D, 0.5, ModConstants.DEFAULT_DISTANCE_3D, false
        ));
        assertEquals("1.21.0", parseQuery(url).get("version"));
        assertEquals("1.21", ctx.getMcVersion());
    }

    @Test
    void refusesContextUrlWithoutSeed() {
        WorldContext ctx = new WorldContext(
                "1.21.1", DimensionType.OVERWORLD, "minecraft:overworld",
                0, 64, 0, 0f, false, "play.example.com", null, null
        );
        assertThrows(IllegalArgumentException.class, () -> WorldExplorerUrlBuilder.buildContextUrl(
                new WorldExplorerUrlBuilder.UrlBuildRequest(
                        ModConstants.DEFAULT_BASE_URL, ctx, null, WorldType.DEFAULT,
                        ViewMode.VIEW_3D, 0.5, ModConstants.DEFAULT_DISTANCE_3D, false
                )
        ));
    }

    @Test
    void unsupportedDimensionFallbackOpensOverworldWithoutBogusCoords() {
        WorldContext ctx = new WorldContext(
                "1.21.1", DimensionType.UNSUPPORTED, "twilightforest:twilight_forest",
                9999, 40, -8888, 45f, true, null, 777L, WorldType.DEFAULT
        );

        assertThrows(IllegalArgumentException.class, () -> WorldExplorerUrlBuilder.buildContextUrl(
                new WorldExplorerUrlBuilder.UrlBuildRequest(
                        ModConstants.DEFAULT_BASE_URL, ctx, 777L, WorldType.DEFAULT,
                        ViewMode.VIEW_3D, 0.5, ModConstants.DEFAULT_DISTANCE_3D, false
                )
        ));

        String url = WorldExplorerUrlBuilder.buildContextUrl(new WorldExplorerUrlBuilder.UrlBuildRequest(
                ModConstants.DEFAULT_BASE_URL, ctx, 777L, WorldType.DEFAULT,
                ViewMode.VIEW_3D, 0.5, ModConstants.DEFAULT_DISTANCE_3D, true
        ));

        Map<String, String> params = parseQuery(url);
        assertEquals("0", params.get("dimension"));
        assertEquals("777", params.get("seed"));
        assertEquals("wkd-mod", params.get("utm_source"));
        assertFalse(params.containsKey("x"));
        assertFalse(params.containsKey("z"));
        assertFalse(params.containsKey("px"));
        assertFalse(params.containsKey("pz"));
        assertFalse(params.containsKey("py"));
        assertFalse(params.containsKey("y"));
    }

    @Test
    void bareUrlSanitizesInvalidSchemes() {
        assertEquals(ModConstants.DEFAULT_BASE_URL + "?utm_source=wkd-mod&utm_medium=referral", WorldExplorerUrlBuilder.buildBareUrl("javascript:alert(1)"));
        assertEquals(ModConstants.DEFAULT_BASE_URL + "?utm_source=wkd-mod&utm_medium=referral", WorldExplorerUrlBuilder.buildBareUrl("   "));
        assertEquals("http://localhost:8080/world-explorer/?utm_source=wkd-mod&utm_medium=referral", WorldExplorerUrlBuilder.buildBareUrl("http://localhost:8080/world-explorer/?seed=123#foo"));
    }

    private static Map<String, String> parseQuery(String url) {
        URI uri = URI.create(url);
        Map<String, String> out = new LinkedHashMap<String, String>();
        String query = uri.getRawQuery();
        if (query == null || query.isEmpty()) {
            return out;
        }
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            String k = decodeUtf8(pair.substring(0, eq));
            String v = decodeUtf8(pair.substring(eq + 1));
            out.put(k, v);
        }
        return out;
    }

    private static String decodeUtf8(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

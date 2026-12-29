package gg.wkd.worldexplorer.client;

import com.mojang.blaze3d.platform.InputConstants;
import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.common.WorldTypeDetector;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.SeedParser;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;

//? if >=26.3 {
import com.mojang.blaze3d.Blaze3D;
import net.minecraft.network.chat.contents.TranslatableContents;
//?} else if >=1.21.11 {
/*import net.minecraft.util.Util;
import net.minecraft.network.chat.contents.TranslatableContents;
*///?} else if >=1.19 {
/*import net.minecraft.Util;
import net.minecraft.network.chat.contents.TranslatableContents;
*///?} else if forge && <1.17 {
/*import net.minecraft.util.Util;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///?} else {
/*import net.minecraft.Util;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///?}

//? if >=26.4 {
import net.minecraft.core.registries.Registries;
//?} else if >=1.19.3 {
/*import net.minecraft.core.registries.Registries;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
*///?} else {
/*import net.minecraft.core.Registry;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
*///?}

import java.net.URI;
import java.util.Locale;
import java.util.OptionalLong;

/**
 * Isolates cross-version Minecraft API differences (1.16.1 through 26.4.1) in one place.
 */
public final class McCompat {
    //? if >=1.21.9 {
    private static KeyMapping.Category cachedCategory;
    //?}

    private McCompat() {
    }

    public static Component literal(String text) {
        //? if >=1.19 {
        return Component.literal(text != null ? text : "");
        //?} else {
        /*return new TextComponent(text != null ? text : "");
        *///?}
    }

    public static Component translatable(String key, Object... args) {
        //? if >=1.19 {
        return Component.translatable(key, args);
        //?} else {
        /*return new TranslatableComponent(key, args);
        *///?}
    }

    public static int defaultOpenKeyCode() {
        //? if >=1.17 {
        return InputConstants.KEY_COMMA;
        //?} else {
        /*// Minecraft 1.16.x always uses GLFW key codes (GLFW_KEY_COMMA = 44).
        return 44;
        *///?}
    }

    public static KeyMapping createOpenKeyMapping() {
        int keyCode = defaultOpenKeyCode();
        //? if >=26.3 {
        if (cachedCategory == null) {
            cachedCategory = KeyMapping.Category.register(ModIds.id("general"));
        }
        return new KeyMapping(
                "key." + ModConstants.MOD_ID + ".open",
                InputConstants.Type.KEYBOARD,
                keyCode,
                cachedCategory
        );
        //?} else if >=1.21.9 {
        /*if (cachedCategory == null) {
            cachedCategory = KeyMapping.Category.register(ModIds.id("general"));
        }
        return new KeyMapping(
                "key." + ModConstants.MOD_ID + ".open",
                InputConstants.Type.KEYSYM,
                keyCode,
                cachedCategory
        );
        *///?} else {
        /*return new KeyMapping(
                "key." + ModConstants.MOD_ID + ".open",
                InputConstants.Type.KEYSYM,
                keyCode,
                "key.categories." + ModConstants.MOD_ID
        );
        *///?}
    }

    public static void openUri(String url) {
        //? if >=26.3 {
        Blaze3D.openUri(URI.create(url));
        //?} else {
        /*Util.getPlatform().openUri(URI.create(url));
        *///?}
    }

    public static Screen currentScreen(Minecraft mc) {
        //? if >=26.2 {
        return mc.gui.screen();
        //?} else {
        /*return mc.screen;
        *///?}
    }

    public static void setScreen(Minecraft mc, Screen screen) {
        //? if >=26.2 {
        mc.gui.setScreen(screen);
        //?} else {
        /*mc.setScreen(screen);
        *///?}
    }

    public static boolean hasShiftDown(Minecraft mc) {
        //? if >=1.21.9 {
        return mc.hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    public static void setClipboard(Minecraft mc, String value) {
        mc.keyboardHandler.setClipboard(value);
    }

    public static void sendActionBar(Minecraft mc, Component message) {
        if (mc.player == null) {
            return;
        }
        //? if >=26.1 {
        mc.player.sendOverlayMessage(message);
        //?} else {
        /*mc.player.displayClientMessage(message, true);
        *///?}
    }

    public static void sendChatMessage(Minecraft mc, Component message) {
        if (mc.player == null) {
            return;
        }
        //? if >=26.1 {
        mc.player.sendSystemMessage(message);
        //?} else {
        /*mc.player.displayClientMessage(message, false);
        *///?}
    }

    public static boolean sendSeedCommand(Minecraft mc) {
        if (mc.player == null || mc.getConnection() == null) {
            return false;
        }
        //? if >=1.19.3 {
        mc.getConnection().sendCommand("seed");
        //?} else if >=1.19.1 {
        /*mc.player.commandUnsigned("seed");
        *///?} else if >=1.19 {
        /*mc.player.command("seed");
        *///?} else {
        /*mc.player.chat("/seed");
        *///?}
        return true;
    }

    public static String getMcVersionString() {
        //? if >=1.21.6 {
        return SharedConstants.getCurrentVersion().name();
        //?} else {
        /*return SharedConstants.getCurrentVersion().getName();
        *///?}
    }

    public static float getPlayerYRot(LocalPlayer player) {
        //? if >=1.17 {
        return player.getYRot();
        //?} else {
        /*return player.yRot;
        *///?}
    }

    public static String getDimensionId(LocalPlayer player) {
        //? if >=1.21.11 {
        return player.level().dimension().identifier().toString();
        //?} else if >=1.20 {
        /*return player.level().dimension().location().toString();
        *///?} else {
        /*return player.level.dimension().location().toString();
        *///?}
    }

    public static WorldType detectIntegratedWorldType(IntegratedServer server) {
        if (server == null) {
            return WorldType.DEFAULT;
        }
        return WorldTypeDetector.detect(server.overworld());
    }

    /**
     * The seed fingerprint of the world the player is in (see WorldHash), or null.
     * Minecraft 26.4 and later no longer send it.
     */
    public static Long getWorldHash(Minecraft mc) {
        //? if >=26.4 {
        return null;
        //?} else {
        /*if (mc.level == null) {
            return null;
        }
        try {
            // The only number each biome manager holds. Found by its type: its name differs between versions and loaders.
            Object biomeManager = mc.level.getBiomeManager();
            for (Field field : biomeManager.getClass().getDeclaredFields()) {
                if (field.getType() == long.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    return field.getLong(biomeManager);
                }
            }
        } catch (Throwable ignored) {
            // Without it the mod treats the world like one on 26.4.
        }
        return null;
        *///?}
    }

    /** True if the server has biomes that don't come with the game. */
    public static boolean hasModdedBiomes(Minecraft mc) {
        if (mc.level == null) {
            return false;
        }
        try {
            //? if >=1.21.2 {
            return WorldTypeDetector.hasModdedIds(mc.level.registryAccess().lookupOrThrow(Registries.BIOME).keySet());
            //?} else if >=1.19.3 {
            /*return WorldTypeDetector.hasModdedIds(mc.level.registryAccess().registryOrThrow(Registries.BIOME).keySet());
            *///?} else if >=1.16.5 {
            /*return WorldTypeDetector.hasModdedIds(mc.level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).keySet());
            *///?} else {
            /*return WorldTypeDetector.hasModdedIds(Registry.BIOME.keySet());
            *///?}
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True only for the game's own answer to /seed, whatever the language. */
    public static boolean isSeedAnswer(Component message) {
        if (message == null) {
            return false;
        }
        //? if >=1.19 {
        return message.getContents() instanceof TranslatableContents
                && "commands.seed.success".equals(((TranslatableContents) message.getContents()).getKey());
        //?} else {
        /*return message instanceof TranslatableComponent
                && "commands.seed.success".equals(((TranslatableComponent) message).getKey());
        *///?}
    }

    public static OptionalLong extractSeedFromComponent(Component message, boolean allowPlainFallback) {
        if (message == null) {
            return OptionalLong.empty();
        }
        //? if >=1.19 {
        if (message.getContents() instanceof TranslatableContents) {
            TranslatableContents tc = (TranslatableContents) message.getContents();
            if ("commands.seed.success".equals(tc.getKey())) {
                OptionalLong fromArgs = extractSeedFromArgs(tc.getArgs());
                if (fromArgs.isPresent()) {
                    return fromArgs;
                }
                return SeedParser.extractFromChatMessage(message.getString());
            }
        }
        //?} else {
        /*if (message instanceof TranslatableComponent) {
            TranslatableComponent tc = (TranslatableComponent) message;
            if ("commands.seed.success".equals(tc.getKey())) {
                OptionalLong fromArgs = extractSeedFromArgs(tc.getArgs());
                if (fromArgs.isPresent()) {
                    return fromArgs;
                }
                return SeedParser.extractFromChatMessage(message.getString());
            }
        }
        *///?}

        if (allowPlainFallback) {
            return SeedParser.extractFromAnswerLine(message.getString());
        }
        return OptionalLong.empty();
    }

    private static OptionalLong extractSeedFromArgs(Object[] args) {
        if (args == null) {
            return OptionalLong.empty();
        }
        for (Object arg : args) {
            if (arg instanceof Component) {
                OptionalLong parsed = SeedParser.extractFromChatMessage(((Component) arg).getString());
                if (parsed.isPresent()) {
                    return parsed;
                }
            } else if (arg != null) {
                OptionalLong parsed = SeedParser.extractFromChatMessage(arg.toString());
                if (parsed.isPresent()) {
                    return parsed;
                }
            }
        }
        return OptionalLong.empty();
    }

    public static boolean isSeedCommandFailure(Component message) {
        if (message == null) {
            return false;
        }
        //? if >=1.19 {
        if (message.getContents() instanceof TranslatableContents) {
            String key = ((TranslatableContents) message.getContents()).getKey();
            if (isFailureTranslationKey(key)) {
                return true;
            }
        }
        //?} else {
        /*if (message instanceof TranslatableComponent) {
            String key = ((TranslatableComponent) message).getKey();
            if (isFailureTranslationKey(key)) {
                return true;
            }
        }
        *///?}
        String lower = message.getString().toLowerCase(Locale.ROOT);
        return lower.contains("unknown command")
                || lower.contains("unknown or incomplete command")
                || lower.contains("do not have permission")
                || lower.contains("don't have permission")
                || lower.contains("no permission");
    }

    private static boolean isFailureTranslationKey(String key) {
        if (key == null) {
            return false;
        }
        return key.startsWith("command.unknown")
                || key.startsWith("commands.unknown")
                || key.startsWith("permissions.requires")
                || "commands.help.failed".equals(key);
    }

    public static Button createButton(int x, int y, int width, int height, Component label, Button.OnPress onPress) {
        //? if >=1.19.3 {
        return Button.builder(label, onPress).bounds(x, y, width, height).build();
        //?} else {
        /*return new Button(x, y, width, height, label, onPress);
        *///?}
    }

    public static Checkbox createCheckbox(Font font, int x, int y, int width, Component label, boolean selected) {
        //? if >=1.21 {
        return Checkbox.builder(label, font).pos(x, y).selected(selected).maxWidth(width).build();
        //?} else if >=1.20.3 {
        /*return Checkbox.builder(label, font).pos(x, y).selected(selected).build();
        *///?} else {
        /*return new Checkbox(x, y, width, 20, label, selected);
        *///?}
    }
}

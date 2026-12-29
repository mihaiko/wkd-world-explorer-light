package gg.wkd.worldexplorer.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import gg.wkd.worldexplorer.core.ViewMode;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Registers /worldexplorer and /wkd client commands across all supported loaders and versions.
 */
public final class WorldExplorerCommands {
    private WorldExplorerCommands() {
    }

    public static <S> void register(CommandDispatcher<S> dispatcher) {
        dispatcher.register(buildCommandTree("worldexplorer"));
        dispatcher.register(buildCommandTree("wkd"));
    }

    private static <S> LiteralArgumentBuilder<S> buildCommandTree(String rootName) {
        return LiteralArgumentBuilder.<S>literal(rootName)
                .executes(ctx -> {
                    runOnClient(mc -> WorldExplorerClient.trigger(mc, WorldExplorerClient.TriggerMode.OPEN, null, false));
                    return 1;
                })
                .then(LiteralArgumentBuilder.<S>literal("open").executes(ctx -> {
                    runOnClient(mc -> WorldExplorerClient.trigger(mc, WorldExplorerClient.TriggerMode.OPEN, null, false));
                    return 1;
                }))
                .then(LiteralArgumentBuilder.<S>literal("copy").executes(ctx -> {
                    runOnClient(mc -> WorldExplorerClient.trigger(mc, WorldExplorerClient.TriggerMode.COPY, null, false));
                    return 1;
                }))
                .then(LiteralArgumentBuilder.<S>literal("2d").executes(ctx -> {
                    runOnClient(mc -> WorldExplorerClient.trigger(mc, WorldExplorerClient.TriggerMode.OPEN, ViewMode.VIEW_2D, false));
                    return 1;
                }))
                .then(LiteralArgumentBuilder.<S>literal("3d").executes(ctx -> {
                    runOnClient(mc -> WorldExplorerClient.trigger(mc, WorldExplorerClient.TriggerMode.OPEN, ViewMode.VIEW_3D, false));
                    return 1;
                }))
                .then(LiteralArgumentBuilder.<S>literal("config").executes(ctx -> {
                    runOnClient(mc -> WorldExplorerClient.openConfigScreen(mc, null));
                    return 1;
                }))
                .then(LiteralArgumentBuilder.<S>literal("seed")
                        .then(LiteralArgumentBuilder.<S>literal("clear").executes(ctx -> {
                            runOnClient(mc -> {
                                Component msg = WorldExplorerClient.clearManualServerSeed(mc);
                                McCompat.sendChatMessage(mc, msg);
                            });
                            return 1;
                        }))
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.word())
                                .executes(ctx -> {
                                    String rawSeed = StringArgumentType.getString(ctx, "value");
                                    runOnClient(mc -> {
                                        Component msg = WorldExplorerClient.saveManualServerSeed(mc, rawSeed, WorldType.DEFAULT);
                                        McCompat.sendChatMessage(mc, msg);
                                    });
                                    return 1;
                                })
                                .then(RequiredArgumentBuilder.<S, String>argument("worldType", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String rawSeed = StringArgumentType.getString(ctx, "value");
                                            WorldType wt = WorldType.fromId(StringArgumentType.getString(ctx, "worldType"));
                                            runOnClient(mc -> {
                                                Component msg = WorldExplorerClient.saveManualServerSeed(mc, rawSeed, wt);
                                                McCompat.sendChatMessage(mc, msg);
                                            });
                                            return 1;
                                        }))));
    }

    /**
     * Fallback client command dispatcher for 1.16.x environments without Brigadier client command hooks
     * (1.16.1 Fabric and 1.16.5 Forge).
     *
     * @return true if the outgoing chat message was handled as a /wkd or /worldexplorer command.
     */
    public static boolean tryHandleRawCommand(Minecraft mc, String rawMessage) {
        if (mc == null || rawMessage == null) {
            return false;
        }
        String trimmed = rawMessage.trim();
        if (!trimmed.startsWith("/")) {
            return false;
        }
        String[] parts = trimmed.substring(1).split("\\s+");
        if (parts.length == 0) {
            return false;
        }
        String root = parts[0].toLowerCase(Locale.ROOT);
        if (!"wkd".equals(root) && !"worldexplorer".equals(root)) {
            return false;
        }

        if (parts.length == 1 || "open".equalsIgnoreCase(parts[1])) {
            runOnClient(c -> WorldExplorerClient.trigger(c, WorldExplorerClient.TriggerMode.OPEN, null, false));
            return true;
        }
        String sub = parts[1].toLowerCase(Locale.ROOT);
        if ("copy".equals(sub)) {
            runOnClient(c -> WorldExplorerClient.trigger(c, WorldExplorerClient.TriggerMode.COPY, null, false));
            return true;
        }
        if ("2d".equals(sub)) {
            runOnClient(c -> WorldExplorerClient.trigger(c, WorldExplorerClient.TriggerMode.OPEN, ViewMode.VIEW_2D, false));
            return true;
        }
        if ("3d".equals(sub)) {
            runOnClient(c -> WorldExplorerClient.trigger(c, WorldExplorerClient.TriggerMode.OPEN, ViewMode.VIEW_3D, false));
            return true;
        }
        if ("config".equals(sub)) {
            runOnClient(c -> WorldExplorerClient.openConfigScreen(c, null));
            return true;
        }
        if ("seed".equals(sub)) {
            if (parts.length >= 3 && "clear".equalsIgnoreCase(parts[2])) {
                runOnClient(c -> McCompat.sendChatMessage(c, WorldExplorerClient.clearManualServerSeed(c)));
                return true;
            }
            if (parts.length >= 3) {
                String rawSeed = parts[2];
                WorldType wt = parts.length >= 4 ? WorldType.fromId(parts[3]) : WorldType.DEFAULT;
                runOnClient(c -> McCompat.sendChatMessage(c, WorldExplorerClient.saveManualServerSeed(c, rawSeed, wt)));
                return true;
            }
        }

        McCompat.sendChatMessage(mc, McCompat.translatable("message." + gg.wkd.worldexplorer.core.ModConstants.MOD_ID + ".usage"));
        return true;
    }

    /**
     * Waits for the next tick: the game closes the chat right after a command runs, and up to
     * 1.21.10 that would close any window the command had just opened.
     */
    private static void runOnClient(java.util.function.Consumer<Minecraft> action) {
        WorldExplorerClient.runNextTick(action);
    }
}

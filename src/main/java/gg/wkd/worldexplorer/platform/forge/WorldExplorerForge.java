package gg.wkd.worldexplorer.platform.forge;

import gg.wkd.worldexplorer.client.WorldExplorerClient;
import gg.wkd.worldexplorer.client.WorldExplorerCommands;
import gg.wkd.worldexplorer.client.WorldExplorerConfigScreen;
import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import gg.wkd.worldexplorer.server.WorldExplorerServer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

//? if forge && >=1.20.4 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
*///?} else if forge && >=1.19 {
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
*///?} else if forge && >=1.18 {
/*import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
*///?} else if forge && >=1.17 {
/*import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fmlclient.ConfigGuiHandler;
import net.minecraftforge.fmlclient.registry.ClientRegistry;
import net.minecraftforge.fmllegacy.network.NetworkDirection;
import net.minecraftforge.fmllegacy.network.NetworkRegistry;
import net.minecraftforge.fmllegacy.network.PacketDistributor;
import net.minecraftforge.fmllegacy.network.simple.SimpleChannel;
*///?} else if forge {
/*import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import org.apache.commons.lang3.tuple.Pair;
*///?}

import java.util.Optional;

@Mod(ModConstants.MOD_ID)
public final class WorldExplorerForge {
    private static final String PROTOCOL_VERSION = "1";
    private final SimpleChannel channel;

    //? if forge && >=1.21 {
    /*public WorldExplorerForge(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        WorldExplorerServer.init(FMLPaths.CONFIGDIR.get());
        this.channel = createChannel();

        MinecraftForge.EVENT_BUS.addListener(this::onPlayerJoin);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.init(modBus, context));
    }
    *///?} else if forge && >=1.17 {
    /*public WorldExplorerForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        WorldExplorerServer.init(FMLPaths.CONFIGDIR.get());
        this.channel = createChannel();

        MinecraftForge.EVENT_BUS.addListener(this::onPlayerJoin);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.init(modBus));
    }
    *///?} else if forge {
    /*public WorldExplorerForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        WorldExplorerServer.init(FMLPaths.CONFIGDIR.get());
        ModLoadingContext.get().registerExtensionPoint(
                ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (remote, isServer) -> true)
        );
        this.channel = createChannel();

        MinecraftForge.EVENT_BUS.addListener(this::onPlayerJoin);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.init(modBus));
    }
    *///?}

    private static SimpleChannel createChannel() {
        //? if forge && >=1.20.4 {
        /*SimpleChannel ch = ChannelBuilder.named(ModIds.id(ModConstants.NETWORK_CHANNEL_PATH))
                .networkProtocolVersion(1)
                .optional()
                .simpleChannel();
        ch.messageBuilder(SeedSyncPacket.class, 0)
                .encoder(SeedSyncPacket::encode)
                .decoder(SeedSyncPacket::decode)
                .consumerMainThread((pkt, ctx) -> {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.onSeedSync(pkt));
                    ctx.setPacketHandled(true);
                })
                .add();
        return ch;
        *///?} else if forge {
        /*SimpleChannel ch = NetworkRegistry.ChannelBuilder
                .named(ModIds.id(ModConstants.NETWORK_CHANNEL_PATH))
                .networkProtocolVersion(() -> PROTOCOL_VERSION)
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();
        ch.registerMessage(
                0,
                SeedSyncPacket.class,
                SeedSyncPacket::encode,
                SeedSyncPacket::decode,
                (pkt, ctxSupplier) -> {
                    ctxSupplier.get().enqueueWork(() ->
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.onSeedSync(pkt))
                    );
                    ctxSupplier.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
        return ch;
        *///?}
    }

    private void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        //? if forge && >=1.19 {
        /*if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getEntity();
        *///?} else if forge {
        /*if (!(event.getPlayer() instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getPlayer();
        *///?}

        if (!WorldExplorerServer.shouldShareWith(player)) {
            return;
        }
        WorldExplorerServer.SeedSyncData data = WorldExplorerServer.collectServerSeed(player.getServer());
        if (data == null) {
            return;
        }
        try {
            //? if forge && >=1.20.4 {
            /*channel.send(
                    new SeedSyncPacket(data.seed, data.worldType == WorldType.LARGE_BIOMES),
                    PacketDistributor.PLAYER.with(player)
            );
            *///?} else if forge {
            /*channel.send(
                    PacketDistributor.PLAYER.with(() -> player),
                    new SeedSyncPacket(data.seed, data.worldType == WorldType.LARGE_BIOMES)
            );
            *///?}
        } catch (Throwable ignored) {
            // Ignore if client does not have the optional channel registered.
        }
    }

    private static final class SeedSyncPacket {
        final long seed;
        final boolean largeBiomes;

        SeedSyncPacket(long seed, boolean largeBiomes) {
            this.seed = seed;
            this.largeBiomes = largeBiomes;
        }

        static void encode(SeedSyncPacket pkt, FriendlyByteBuf buf) {
            buf.writeLong(pkt.seed);
            buf.writeBoolean(pkt.largeBiomes);
        }

        static SeedSyncPacket decode(FriendlyByteBuf buf) {
            return new SeedSyncPacket(buf.readLong(), buf.readBoolean());
        }
    }

    private static final class ClientHooks {
        //? if forge && >=1.21 {
        /*static void init(IEventBus modBus, FMLJavaModLoadingContext context) {
            WorldExplorerClient.init(FMLPaths.CONFIGDIR.get());
            context.registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new WorldExplorerConfigScreen(parent))
            );
            modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(WorldExplorerClient.getOrCreateOpenKey()));
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post e) ->
                    WorldExplorerClient.onClientTick(Minecraft.getInstance())
            );
            MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) ->
                    WorldExplorerCommands.register(e.getDispatcher())
            );
            MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent.System e) -> {
                if (WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
        }
        *///?} else if forge && >=1.19 {
        /*static void init(IEventBus modBus) {
            WorldExplorerClient.init(FMLPaths.CONFIGDIR.get());
            ModLoadingContext.get().registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new WorldExplorerConfigScreen(parent))
            );
            modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(WorldExplorerClient.getOrCreateOpenKey()));
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
                if (e.phase == TickEvent.Phase.END) {
                    WorldExplorerClient.onClientTick(Minecraft.getInstance());
                }
            });
            MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) ->
                    WorldExplorerCommands.register(e.getDispatcher())
            );
            MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent.System e) -> {
                if (WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
        }
        *///?} else if forge && >=1.18 {
        /*static void init(IEventBus modBus) {
            WorldExplorerClient.init(FMLPaths.CONFIGDIR.get());
            ModLoadingContext.get().registerExtensionPoint(
                    ConfigGuiHandler.ConfigGuiFactory.class,
                    () -> new ConfigGuiHandler.ConfigGuiFactory((mc, parent) -> new WorldExplorerConfigScreen(parent))
            );
            modBus.addListener((FMLClientSetupEvent e) ->
                    ClientRegistry.registerKeyBinding(WorldExplorerClient.getOrCreateOpenKey())
            );
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
                if (e.phase == TickEvent.Phase.END) {
                    WorldExplorerClient.onClientTick(Minecraft.getInstance());
                }
            });
            MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) ->
                    WorldExplorerCommands.register(e.getDispatcher())
            );
            MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent e) -> {
                if (WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
        }
        *///?} else if forge && >=1.17 {
        /*static void init(IEventBus modBus) {
            WorldExplorerClient.init(FMLPaths.CONFIGDIR.get());
            ModLoadingContext.get().registerExtensionPoint(
                    ConfigGuiHandler.ConfigGuiFactory.class,
                    () -> new ConfigGuiHandler.ConfigGuiFactory((mc, parent) -> new WorldExplorerConfigScreen(parent))
            );
            modBus.addListener((FMLClientSetupEvent e) ->
                    ClientRegistry.registerKeyBinding(WorldExplorerClient.getOrCreateOpenKey())
            );
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
                if (e.phase == TickEvent.Phase.END) {
                    WorldExplorerClient.onClientTick(Minecraft.getInstance());
                }
            });
            MinecraftForge.EVENT_BUS.addListener((ClientChatEvent e) -> {
                if (WorldExplorerCommands.tryHandleRawCommand(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
            MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent e) -> {
                if (WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
        }
        *///?} else if forge {
        /*static void init(IEventBus modBus) {
            WorldExplorerClient.init(FMLPaths.CONFIGDIR.get());
            ModLoadingContext.get().registerExtensionPoint(
                    ExtensionPoint.CONFIGGUIFACTORY,
                    () -> (mc, parent) -> new WorldExplorerConfigScreen(parent)
            );
            modBus.addListener((FMLClientSetupEvent e) ->
                    ClientRegistry.registerKeyBinding(WorldExplorerClient.getOrCreateOpenKey())
            );
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
                if (e.phase == TickEvent.Phase.END) {
                    WorldExplorerClient.onClientTick(Minecraft.getInstance());
                }
            });
            MinecraftForge.EVENT_BUS.addListener((ClientChatEvent e) -> {
                if (WorldExplorerCommands.tryHandleRawCommand(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
            MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent e) -> {
                if (WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
        }
        *///?}

        static void onSeedSync(SeedSyncPacket pkt) {
            WorldExplorerClient.onServerSeedSync(
                    Minecraft.getInstance(),
                    pkt.seed,
                    pkt.largeBiomes ? WorldType.LARGE_BIOMES : WorldType.DEFAULT
            );
        }
    }
}

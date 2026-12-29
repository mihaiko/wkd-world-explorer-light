package gg.wkd.worldexplorer.platform.neoforge;

import gg.wkd.worldexplorer.client.WorldExplorerClient;
import gg.wkd.worldexplorer.client.WorldExplorerCommands;
import gg.wkd.worldexplorer.client.WorldExplorerConfigScreen;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import gg.wkd.worldexplorer.server.WorldExplorerServer;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

//? if neoforge && >=1.20.5 {
import gg.wkd.worldexplorer.network.SeedSyncPayload;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
//?} else if neoforge {
/*import gg.wkd.worldexplorer.common.ModIds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.ConfigScreenHandler;
import net.neoforged.neoforge.event.TickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.registration.IPayloadRegistrar;
*///?}

@Mod(ModConstants.MOD_ID)
public final class WorldExplorerNeoForge {
    public WorldExplorerNeoForge(IEventBus modBus, ModContainer container) {
        WorldExplorerServer.init(FMLPaths.CONFIGDIR.get());

        modBus.addListener(this::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(this::onPlayerJoin);

        //? if >=1.21.9 {
        boolean isClient = FMLEnvironment.getDist() == Dist.CLIENT;
        //?} else {
        /*boolean isClient = FMLEnvironment.dist == Dist.CLIENT;
        *///?}
        if (isClient) {
            ClientHooks.init(modBus, container);
        }
    }

    //? if neoforge && >=1.20.5 {
    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToClient(
                SeedSyncPayload.TYPE,
                SeedSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientHooks.onSeedSync(payload.seed(), payload.worldType()))
        );
    }

    private void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getEntity();
        if (!WorldExplorerServer.shouldShareWith(player)) {
            return;
        }
        if (!player.connection.hasChannel(SeedSyncPayload.TYPE)) {
            return;
        }
        WorldExplorerServer.SeedSyncData data = WorldExplorerServer.collectServerSeed(player.level().getServer());
        if (data != null) {
            PacketDistributor.sendToPlayer(player, SeedSyncPayload.of(data.seed, data.worldType));
        }
    }
    //?} else if neoforge {
    /*private void onRegisterPayloads(RegisterPayloadHandlerEvent event) {
        IPayloadRegistrar registrar = event.registrar(ModConstants.MOD_ID).versioned("1").optional();
        registrar.play(
                LegacySeedSyncPayload.ID,
                LegacySeedSyncPayload::new,
                handler -> handler.client((payload, context) ->
                        context.workHandler().submitAsync(() ->
                                ClientHooks.onSeedSync(payload.seed, payload.largeBiomes ? WorldType.LARGE_BIOMES : WorldType.DEFAULT)
                        )
                )
        );
    }

    private void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getEntity();
        if (!WorldExplorerServer.shouldShareWith(player)) {
            return;
        }
        if (!player.connection.isConnected(LegacySeedSyncPayload.ID)) {
            return;
        }
        WorldExplorerServer.SeedSyncData data = WorldExplorerServer.collectServerSeed(player.level().getServer());
        if (data != null) {
            PacketDistributor.PLAYER.with(player).send(
                    new LegacySeedSyncPayload(data.seed, data.worldType == WorldType.LARGE_BIOMES)
            );
        }
    }

    private static final class LegacySeedSyncPayload implements CustomPacketPayload {
        static final ResourceLocation ID = ModIds.id(ModConstants.NETWORK_CHANNEL_PATH);
        final long seed;
        final boolean largeBiomes;

        LegacySeedSyncPayload(long seed, boolean largeBiomes) {
            this.seed = seed;
            this.largeBiomes = largeBiomes;
        }

        LegacySeedSyncPayload(FriendlyByteBuf buf) {
            this(buf.readLong(), buf.readBoolean());
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeLong(seed);
            buf.writeBoolean(largeBiomes);
        }

        @Override
        public ResourceLocation id() {
            return ID;
        }
    }
    *///?}

    private static final class ClientHooks {
        static void init(IEventBus modBus, ModContainer container) {
            WorldExplorerClient.init(FMLPaths.CONFIGDIR.get());
            //? if neoforge && >=1.20.5 {
            container.registerExtensionPoint(
                    IConfigScreenFactory.class,
                    (modContainer, parent) -> new WorldExplorerConfigScreen(parent)
            );
            modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(WorldExplorerClient.getOrCreateOpenKey()));
            NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) ->
                    WorldExplorerClient.onClientTick(Minecraft.getInstance())
            );
            //?} else if neoforge {
            /*container.registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new WorldExplorerConfigScreen(parent))
            );
            modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(WorldExplorerClient.getOrCreateOpenKey()));
            NeoForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
                if (e.phase == TickEvent.Phase.END) {
                    WorldExplorerClient.onClientTick(Minecraft.getInstance());
                }
            });
            *///?}
            NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) ->
                    WorldExplorerCommands.register(e.getDispatcher())
            );
            NeoForge.EVENT_BUS.addListener((ClientChatReceivedEvent.System e) -> {
                if (WorldExplorerClient.onIncomingGameMessage(Minecraft.getInstance(), e.getMessage())) {
                    e.setCanceled(true);
                }
            });
        }

        static void onSeedSync(long seed, WorldType worldType) {
            WorldExplorerClient.onServerSeedSync(Minecraft.getInstance(), seed, worldType);
        }
    }
}

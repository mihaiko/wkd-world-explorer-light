package gg.wkd.worldexplorer.network;

//? if >=1.20.5 {
import gg.wkd.worldexplorer.common.ModIds;
import gg.wkd.worldexplorer.core.ModConstants;
import gg.wkd.worldexplorer.core.WorldType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Optional server -> client seed sync payload for Minecraft 1.21+ and 26.x.
 */
public final class SeedSyncPayload implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SeedSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(ModIds.id(ModConstants.NETWORK_CHANNEL_PATH));

    public static final StreamCodec<FriendlyByteBuf, SeedSyncPayload> STREAM_CODEC =
            StreamCodec.of(SeedSyncPayload::write, SeedSyncPayload::read);

    private final long seed;
    private final boolean largeBiomes;

    public SeedSyncPayload(long seed, boolean largeBiomes) {
        this.seed = seed;
        this.largeBiomes = largeBiomes;
    }

    public static SeedSyncPayload of(long seed, WorldType worldType) {
        return new SeedSyncPayload(seed, worldType == WorldType.LARGE_BIOMES);
    }

    private static void write(FriendlyByteBuf buf, SeedSyncPayload payload) {
        buf.writeLong(payload.seed);
        buf.writeBoolean(payload.largeBiomes);
    }

    private static SeedSyncPayload read(FriendlyByteBuf buf) {
        long seed = buf.readLong();
        boolean largeBiomes = buf.readBoolean();
        return new SeedSyncPayload(seed, largeBiomes);
    }

    public long seed() {
        return seed;
    }

    public WorldType worldType() {
        return largeBiomes ? WorldType.LARGE_BIOMES : WorldType.DEFAULT;
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//?}

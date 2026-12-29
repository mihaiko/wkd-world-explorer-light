package gg.wkd.worldexplorer.mixin.fabric116;

//? if fabric && >=1.19 && <1.19.3 {
/*import gg.wkd.worldexplorer.client.WorldExplorerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public final class ClientPacketListenerMixin {
    @Shadow
    private Minecraft minecraft;

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void wkd$onHandleSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (WorldExplorerClient.onIncomingGameMessage(this.minecraft, packet.content())) {
            ci.cancel();
        }
    }
}
*///?} else if fabric && <1.19 {
/*import gg.wkd.worldexplorer.client.WorldExplorerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public final class ClientPacketListenerMixin {
    @Shadow
    private Minecraft minecraft;

    @Inject(method = "handleChat", at = @At("HEAD"), cancellable = true)
    private void wkd$onHandleChat(ClientboundChatPacket packet, CallbackInfo ci) {
        if (WorldExplorerClient.onIncomingGameMessage(this.minecraft, packet.getMessage())) {
            ci.cancel();
        }
    }
}
*///?}

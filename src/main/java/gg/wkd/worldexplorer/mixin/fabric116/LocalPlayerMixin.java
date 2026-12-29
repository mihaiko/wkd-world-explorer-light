package gg.wkd.worldexplorer.mixin.fabric116;

//? if fabric && <1.16.5 {
/*import gg.wkd.worldexplorer.client.WorldExplorerCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public final class LocalPlayerMixin {
    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(method = "chat", at = @At("HEAD"), cancellable = true)
    private void wkd$onClientChat(String message, CallbackInfo ci) {
        if (WorldExplorerCommands.tryHandleRawCommand(this.minecraft, message)) {
            ci.cancel();
        }
    }
}
*///?}

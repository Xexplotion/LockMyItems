package net.xexplotion.lockmyitems.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "drop(Z)V", at = @At("HEAD"), cancellable = true)
    private void lockmyitems$drop(boolean all, CallbackInfo ci) {
        ServerPlayer instance = (ServerPlayer)((Object)this);
        if(instance.getInventory().getSelectedItem().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE) == LockModeType.NONE) return;
        ci.cancel();
        instance.inventoryMenu.broadcastFullState();
    }
}

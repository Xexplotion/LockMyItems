package net.xexplotion.lockmyitems.mixin;

import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handlePlayerAction", at = @At(
            value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V",
            shift = At.Shift.AFTER), cancellable = true)
    private void lockmyitems$handlePlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if(packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
            LockModeType mainLock = (LockModeType) player.getItemInHand(InteractionHand.MAIN_HAND).getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
            LockModeType offLock = (LockModeType) player.getItemInHand(InteractionHand.OFF_HAND).getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
            if ((mainLock == LockModeType.SLOT || mainLock == LockModeType.HOTBAR)  || (offLock == LockModeType.SLOT || offLock == LockModeType.HOTBAR)) ci.cancel();
        }
    }
}

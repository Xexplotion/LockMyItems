package net.xexplotion.lockmyitems.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "drop(Z)V", at = @At("HEAD"), cancellable = true)
    private void lockmyitems$drop(boolean all, CallbackInfo ci) {
        ServerPlayer instance = (ServerPlayer)((Object)this);
        if(instance.getInventory().getSelectedItem().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE) == LockModeType.NONE) return;
        ci.cancel();
        instance.inventoryMenu.broadcastFullState();
    }

    @Inject(method = "doCloseContainer", at = @At("HEAD"))
    private void lockmyitems$doCloseContainer(CallbackInfo ci) {
        ServerPlayer instance = (ServerPlayer)((Object)this);
        LockModeType lockModeType = (LockModeType) instance.containerMenu.getCarried().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType == LockModeType.NONE) return;
        if(!(instance.containerMenu instanceof InventoryMenu)) {
            // preferred = true
            HashMap<Boolean, Integer> candidateSlots = new HashMap<>(2);
            for (Slot slot : instance.containerMenu.slots) {
                ItemStack stack = slot.getItem();
                if (stack.isEmpty()) candidateSlots.putIfAbsent(false, slot.index);
                else if (!instance.containerMenu.getCarried().isEmpty() && ItemStack.isSameItemSameComponents(stack, instance.containerMenu.getCarried()))
                    candidateSlots.putIfAbsent(true, slot.index);
            }

            int slot = candidateSlots.getOrDefault(true, candidateSlots.getOrDefault(false, -1));

            if(lockModeType != LockModeType.CONTAINER) instance.getInventory().placeItemBackInInventory(instance.containerMenu.getCarried(), Prediction.SERVER_ONLY);
            else instance.containerMenu.getSlot(slot).safeInsert(instance.containerMenu.getCarried());
            instance.containerMenu.setCarried(ItemStack.EMPTY);
        }

        instance.containerMenu.sendAllDataToRemote();
        instance.inventoryMenu.sendAllDataToRemote();
    }
}

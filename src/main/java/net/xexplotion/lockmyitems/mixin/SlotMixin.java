package net.xexplotion.lockmyitems.mixin;

import net.fabricmc.fabric.api.transfer.v1.item.PlayerInventoryStorage;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public abstract int getContainerSlot();

    @Inject(method = "mayPickup", at = @At("RETURN"), cancellable = true)
    private void lockmyitems$mayPickup(Player player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = getItem();
        LockModeType lockModeType = (LockModeType) stack.getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType == LockModeType.NONE || cir.getReturnValue() == false) return;
        if(lockModeType == LockModeType.SLOT) cir.setReturnValue(false);
    }

    @Inject(method = "mayPlace", at = @At("RETURN"), cancellable = true)
    private void lockmyitems$mayPlace(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        LockModeType lockModeType = (LockModeType) itemStack.getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType == LockModeType.NONE || cir.getReturnValue() == false) return;
        if(lockModeType == LockModeType.HOTBAR) cir.setReturnValue(getContainerSlot() >= 0 && getContainerSlot() <= 8);
        if(lockModeType == LockModeType.INVENTORY) cir.setReturnValue(true); // <--- fix (this was not specific enough for my one-week break, no idea what is wrong here)
    }
}

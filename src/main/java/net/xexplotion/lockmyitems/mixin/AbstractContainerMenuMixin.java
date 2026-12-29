package net.xexplotion.lockmyitems.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Shadow
    public abstract ItemStack getCarried();
    @Shadow
    @Final
    public static int SLOT_CLICKED_OUTSIDE;
    @Shadow
    public abstract Slot getSlot(int index);

    @Shadow
    private @Nullable ContainerSynchronizer synchronizer;

    @Shadow
    public abstract void broadcastFullState();

    @Shadow
    @Final
    public NonNullList<Slot> slots;

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void lockmyitems$preClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        if(getCarried().isEmpty() && slotIndex == SLOT_CLICKED_OUTSIDE) return;

        LockModeType lockModeType = (LockModeType) getCarried().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType != LockModeType.NONE && slotIndex == SLOT_CLICKED_OUTSIDE && containerInput != ContainerInput.QUICK_CRAFT) ci.cancel();
        if(slotIndex < 0) return;

        LockModeType swapLockModeType = (LockModeType) getSlot(slotIndex).getItem().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);

        if (!((swapLockModeType != LockModeType.CONTAINER && !(getSlot(slotIndex).container instanceof Inventory))
                || ((swapLockModeType == LockModeType.INVENTORY || swapLockModeType == LockModeType.NONE) && (getSlot(slotIndex).container instanceof Inventory)))
                && containerInput == ContainerInput.SWAP) ci.cancel();
    }

    @Inject(method = "clicked", at = @At("TAIL"))
    private void lockmyitems$postClick(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        if(slotIndex < 0) return;
        LockModeType swapLockModeType = (LockModeType) getCarried().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);

        AbstractContainerMenu instance = (AbstractContainerMenu)(Object)this;

        ItemStack barrier = Items.BARRIER.getDefaultInstance();

        if (this.synchronizer == null) return;
        switch (swapLockModeType) {
            case NONE -> {
                broadcastFullState();
            }
            case HOTBAR -> {
                int size = InventoryMenu.INV_SLOT_END;
                if(!(instance instanceof InventoryMenu)) {
                    size = slots.size() - InventoryMenu.INV_SLOT_START;
                }
                for (int i = 0; i < size; i++) {
                    this.synchronizer.sendSlotChange(instance, i, barrier);
                }
            }
            case INVENTORY -> {
                for (int i = 0; i < slots.size(); i++) {
                    if(!(slots.get(i).container instanceof Inventory)) this.synchronizer.sendSlotChange(instance, i, barrier);
                }
            }
            case CONTAINER -> {
                for (int i = 0; i < slots.size(); i++) {
                    if(slots.get(i).container instanceof Inventory) this.synchronizer.sendSlotChange(instance, i, barrier);
                }
            }
        }
    }

    @WrapOperation(method = {"doClick", "moveItemStackTo"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean lockmyitems$mayPlace(Slot instance, ItemStack itemStack, Operation<Boolean> original) {
        LockModeType lockModeType = (LockModeType) itemStack.getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType == LockModeType.NONE) return original.call(instance, itemStack);
        if(lockModeType == LockModeType.SLOT) return false;
        return (lockModeType == LockModeType.CONTAINER) != (instance.container instanceof Inventory) && original.call(instance, itemStack);
    }

    @WrapOperation(method = "doClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;safeInsert(Lnet/minecraft/world/item/ItemStack;I)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack lockmyitems$safeInsert(Slot instance, ItemStack inputStack, int inputAmount, Operation<ItemStack> original) {
        LockModeType lockModeType = (LockModeType) getCarried().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType == LockModeType.NONE) return original.call(instance, inputStack, inputAmount);
        return (lockModeType == LockModeType.CONTAINER) == (instance.container instanceof Inventory) ? inputStack : original.call(instance, inputStack, inputAmount);
    }
}


package net.xexplotion.lockmyitems.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin {
    @WrapOperation(method = {"ejectItems"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private static boolean lockmyitems$ejectItems(ItemStack instance, Operation<Boolean> original) {
        LockModeType lockModeType = (LockModeType) instance.getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE);
        if(lockModeType == LockModeType.CONTAINER || lockModeType == LockModeType.SLOT) return true;
        return original.call(instance);
    }
}

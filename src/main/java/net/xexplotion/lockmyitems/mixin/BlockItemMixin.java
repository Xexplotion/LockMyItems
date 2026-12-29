package net.xexplotion.lockmyitems.mixin;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.xexplotion.lockmyitems.component.LockModeType;
import net.xexplotion.lockmyitems.component.ModComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @Inject(method = "canPlace", at = @At("RETURN"), cancellable = true)
    private void lockmyitems$canPlace(BlockPlaceContext context, BlockState stateForPlacement, CallbackInfoReturnable<Boolean> cir) {
        if(context.getItemInHand().getOrDefault(ModComponents.LOCK_MODE, LockModeType.NONE) != LockModeType.NONE) cir.setReturnValue(false);
    }
}

package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BoneMealItem.class)
public class BoneMealItemMixin {
    // BoneMeal can work on a moss carpet if below Moss Block
    @WrapMethod(method = "growCrop")
    private static boolean nbp$carpetToMoss(ItemStack stack, Level level, BlockPos pos, Operation<Boolean> original) {
        if (original.call(stack, level, pos)) return true; // vanilla first for Pale Moss Carpet mechanic

        if (!ModConfig.get().tweaks.bonemealThroughMossCarpets) return false;

        // now mod mechanic
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.MOSS_CARPET) || state.is(Blocks.PALE_MOSS_CARPET)) {
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            if (belowState.is(Blocks.MOSS_BLOCK) || belowState.is(Blocks.PALE_MOSS_BLOCK)) {
                return original.call(stack, level, below);
            }
        }
        return false;
    }
}

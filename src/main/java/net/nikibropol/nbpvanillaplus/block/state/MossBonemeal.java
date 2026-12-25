package net.nikibropol.nbpvanillaplus.block.state;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;

public class MossBonemeal {
    public static final ScopedValue<Boolean> ACTIVE = ScopedValue.newInstance();

    public static boolean isActive() {
        return ACTIVE.orElse(false);
    }

    public static boolean isPlant(BlockState state) {
        return state.getBlock() instanceof VegetationBlock
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.PALE_MOSS_CARPET)
                || state.is(Blocks.SNOW)
                && state.getFluidState().isEmpty();
    }
}

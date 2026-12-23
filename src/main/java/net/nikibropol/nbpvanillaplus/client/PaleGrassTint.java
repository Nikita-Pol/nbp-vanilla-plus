package net.nikibropol.nbpvanillaplus.client;

import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.nikibropol.nbpvanillaplus.config.ModConfig;

import java.util.List;

public class PaleGrassTint {
    private static final int PALE_GRASS = 0x7F8A7F;

    public static void register() {
        BlockColorRegistry.register(List.of(new BlockTintSource() {
            @Override
            public int colorInWorld(BlockState blockState, BlockAndTintGetter level, BlockPos blockPos) {
                BlockPos ground = blockPos.below();
                if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                        && blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                    ground = ground.below();
                }
                ModConfig.PaleGarden config = ModConfig.get().paleGarden;
                if (!config.customGrassColor)
                    return BiomeColors.getAverageGrassColor(level, blockPos);
                if (level.getBlockState(ground).is(Blocks.PALE_MOSS_BLOCK)) {
                    return ARGB.opaque(PALE_GRASS);
                }
                return BiomeColors.getAverageGrassColor(level, blockPos);
            }

            @Override
            public int color(BlockState blockState) {
                return ARGB.opaque(0x91BD59);
            }
        }), Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN);
    }
}
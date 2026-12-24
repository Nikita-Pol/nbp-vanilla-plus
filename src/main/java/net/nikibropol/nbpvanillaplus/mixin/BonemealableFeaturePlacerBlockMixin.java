package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.nikibropol.nbpvanillaplus.block.state.MossBonemeal;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BonemealableFeaturePlacerBlock.class)
public class BonemealableFeaturePlacerBlockMixin {
    // VegetationPatchFeatureMixin works only when bonemeal call run
    @WrapMethod(method = "performBonemeal")
    private void nbp$markMossBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state,
                                      BonemealSource source, Operation<Void> original) {
        if (!ModConfig.get().tweaks.bonemealMossUnderPlants) {
            original.call(level, random, pos, state, source); // vanilla
            return;
        }
        ScopedValue.where(MossBonemeal.ACTIVE, true)
                .run(() -> original.call(level, random, pos, state, source));
    }
    // Work Bonemeal on the moss with a plant above
    @ModifyReturnValue(method = "isValidBonemealTarget", at = @At("RETURN"))
    private boolean nbp$allowPlantAbove(boolean original, LevelReader level, BlockPos pos, BlockState state) {
        return original || (ModConfig.get().tweaks.bonemealMossWithPlantAbove
                && MossBonemeal.isPlant(level.getBlockState(pos.above())));
    }
}

package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.VegetationPatchFeature;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.nikibropol.nbpvanillaplus.block.state.MossBonemeal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(VegetationPatchFeature.class)
public class VegetationPatchFeatureMixin {

    // Surface search
    @WrapOperation(method = "placeGroundPatch", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/WorldGenLevel;isStateAtPosition(Lnet/minecraft/core/BlockPos;Ljava/util/function/Predicate;)Z"))
    private boolean nbp$plantsAsAir(WorldGenLevel level, BlockPos pos, Predicate<BlockState> predicate,
                                    Operation<Boolean> original) {
        if (!MossBonemeal.isActive()) return original.call(level, pos, predicate);
        Predicate<BlockState> withPlants = state ->
                predicate.test(MossBonemeal.isPlant(state) ? Blocks.AIR.defaultBlockState() : state);
        return original.call(level, pos, withPlants);
    }

    // a plant counts as free space above
    @WrapOperation(method = "placeGroundPatch", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/WorldGenLevel;isEmptyBlock(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean nbp$plantIsEmpty(WorldGenLevel level, BlockPos pos, Operation<Boolean> original) {
        return original.call(level, pos)
                || (MossBonemeal.isActive() && MossBonemeal.isPlant(level.getBlockState(pos)));
    }

    // replace to moss and check can plant live on the moss
    @WrapOperation(method = "placeGroundPatch", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/feature/VegetationPatchFeature;placeGround(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/levelgen/feature/configurations/VegetationPatchConfiguration;Ljava/util/function/Predicate;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos$MutableBlockPos;I)Z"))
    private boolean nbp$checkPlantAbove(VegetationPatchFeature instance, WorldGenLevel level,
                                        VegetationPatchConfiguration config, Predicate<BlockState> replaceable,
                                        RandomSource random, BlockPos.MutableBlockPos belowPos, int depth,
                                        Operation<Boolean> original) {
        BlockPos plantPos = belowPos.immutable().relative(config.surface().getDirection().getOpposite());
        boolean placed = original.call(instance, level, config, replaceable, random, belowPos, depth);
        if (placed && MossBonemeal.isActive()) {
            BlockState plant = level.getBlockState(plantPos);
            if (!plant.isAir() && !plant.canSurvive(level, plantPos)) {
                level.destroyBlock(plantPos, true);
            }
        }
        return placed;
    }

    // don't replace existing plants
    @Inject(method = "placeVegetation", at = @At("HEAD"), cancellable = true)
    private void nbp$keepExistingPlant(WorldGenLevel level, VegetationPatchConfiguration config,
                                       ChunkGenerator generator, RandomSource random, BlockPos vegetationPos,
                                       CallbackInfoReturnable<Boolean> cir) {
        BlockPos plantPos = vegetationPos.relative(config.surface().getDirection().getOpposite());
        if (MossBonemeal.isActive() && !level.isEmptyBlock(plantPos)) {
            cir.setReturnValue(false);
        }
    }
}

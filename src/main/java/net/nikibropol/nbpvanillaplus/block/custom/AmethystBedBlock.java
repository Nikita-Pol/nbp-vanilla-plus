package net.nikibropol.nbpvanillaplus.block.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.nikibropol.nbpvanillaplus.worldgen.dimension.ModDimensions;

public class AmethystBedBlock extends BedBlock {
    public static final MapCodec<BedBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.fieldOf("color").forGetter(BedBlock::getColor), propertiesCodec()
    ).apply(instance, AmethystBedBlock::new));

    public AmethystBedBlock(DyeColor color, Properties properties) {
        super(color, properties);
    }

    @Override
    public MapCodec<BedBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.dimension().equals(ModDimensions.DREAMSCAPE_LEVEL_KEY)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("block.nbp-vanilla-plus.amethyst_bed.only_dreamscape"));
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}

package net.nikibropol.nbpvanillaplus.registries;

import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.nikibropol.nbpvanillaplus.block.ModBlocks;

public class ModStrippableBlocks {
    public static void registerStrippableBlocks() {
        strip(ModBlocks.DREAM_GREEN_LOG, ModBlocks.STRIPPED_DREAM_GREEN_LOG);
        strip(ModBlocks.DREAM_GREEN_WOOD, ModBlocks.STRIPPED_DREAM_GREEN_WOOD);
        strip(ModBlocks.DREAM_PURPLE_LOG, ModBlocks.STRIPPED_DREAM_PURPLE_LOG);
        strip(ModBlocks.DREAM_PURPLE_WOOD, ModBlocks.STRIPPED_DREAM_PURPLE_WOOD);
        strip(ModBlocks.DREAM_BLUE_LOG, ModBlocks.STRIPPED_DREAM_BLUE_LOG);
        strip(ModBlocks.DREAM_BLUE_WOOD, ModBlocks.STRIPPED_DREAM_BLUE_WOOD);
        strip(ModBlocks.DREAM_LIGHT_BLUE_LOG, ModBlocks.STRIPPED_DREAM_LIGHT_BLUE_LOG);
        strip(ModBlocks.DREAM_LIGHT_BLUE_WOOD, ModBlocks.STRIPPED_DREAM_LIGHT_BLUE_WOOD);
    }

    private static void strip(Block block, Block stripped) {
        // copies the log direction, registerStripping(Block, Block) would always place it upright
        BlockTransformerHelper.registerStripping(block, new CopyPropertiesProvider(stripped));
    }
}

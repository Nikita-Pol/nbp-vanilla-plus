package net.nikibropol.nbpvanillaplus.worldgen.tree;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.nikibropol.nbpvanillaplus.worldgen.ModConfiguredFeatures;

public class ModTreeGrowers {

    public static final TreeGrower DREAM_GREEN_WOOD = single(ModConfiguredFeatures.DREAM_GREEN_WOOD_KEY);
    public static final TreeGrower DREAM_PURPLE_WOOD = single(ModConfiguredFeatures.DREAM_PURPLE_WOOD_KEY);
    public static final TreeGrower DREAM_BLUE_WOOD = single(ModConfiguredFeatures.DREAM_BLUE_WOOD_KEY);
    public static final TreeGrower DREAM_LIGHT_BLUE_WOOD = single(ModConfiguredFeatures.DREAM_LIGHT_BLUE_WOOD_KEY);

    // trees, mega trees (2x2), trees with flowers nearby, shortest tree
    private static TreeGrower single(ResourceKey<Feature> tree) {
        return new TreeGrower(WeightedList.of(tree), WeightedList.of(), WeightedList.of(), tree);
    }
}

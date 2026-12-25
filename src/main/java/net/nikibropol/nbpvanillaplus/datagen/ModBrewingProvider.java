package net.nikibropol.nbpvanillaplus.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricBrewingProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.nikibropol.nbpvanillaplus.block.ModBlocks;
import net.nikibropol.nbpvanillaplus.item.ModItems;
import net.nikibropol.nbpvanillaplus.potion.ModPotions;

public class ModBrewingProvider extends FabricBrewingProvider {
    public ModBrewingProvider(RecipeOutput output) {
        super(output);
    }

    @Override
    protected void buildMixes() {
        buildMix(Potions.AWKWARD, ModItems.ECHOBERRY, ModPotions.WEAK_SILENCE_POTION);
        buildMix(ModPotions.WEAK_SILENCE_POTION, Items.ECHO_SHARD, ModPotions.SHORT_SILENCE_POTION);
        buildMix(ModPotions.SHORT_SILENCE_POTION, ModBlocks.ECHO_MAGMA.asItem(), ModPotions.SILENCE_POTION);
        buildMix(ModPotions.SILENCE_POTION, ModItems.FUSED_ECHO_SHARD, ModPotions.LONG_SILENCE_POTION);
        buildMix(Potions.AWKWARD, ModItems.FUSED_ECHO_SHARD, ModPotions.HASTE_POTION);
        buildMix(ModPotions.HASTE_POTION, Items.REDSTONE, ModPotions.LONG_HASTE_POTION);
        buildMix(ModPotions.HASTE_POTION, ModItems.ECHO_SCRAP, ModPotions.STRONG_HASTE_POTION);
    }
}

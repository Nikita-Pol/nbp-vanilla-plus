package net.nikibropol.nbpvanillaplus.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.block.ModBlocks;
import net.nikibropol.nbpvanillaplus.item.ModItems;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import static net.nikibropol.nbpvanillaplus.datagen.ModLootHelper.*;

public class ModArchaeologyLootProvider extends SimpleFabricLootTableSubProvider {

    public static ResourceKey<LootTable> ruinLoot(String color) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "archaeology/dream_" + color + "_lake"));
    }

    public ModArchaeologyLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, LootContextParamSets.ARCHAEOLOGY);
    }

    private static LootPoolSingletonContainer.Builder<?> single(ItemLike item, int weight) {
        return entry(item, weight, 1, 1);
    }
    // brushable block gives only ONE item, so everything must be in one pool (total weight ~1000)
    private static LootPool.Builder fullPool(Color color) {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(single(color.petals(), 150))
                .add(single(color.sapling(), 125))
                .add(single(color.disc_fragment(), 50))
                .add(single(color.dye(), 125))
                .add(single(color.candle(), 100))
                .add(single(ModItems.ECHO_FRAGMENT, 75))
                .add(single(ModBlocks.DREAMED_OBSIDIAN, 50))
                .add(single(Items.AMETHYST_SHARD, 75))
                .add(single(ModItems.DREAM_SEEDS, 125))
                .add(single(ModItems.FUSED_ECHO_SHARD, 50))
                .add(single(Items.ECHO_SHARD, 25))
                .add(single(ModItems.JUST_A_MEMORY_MUSIC_DISC, 25))
                .add(single(ModItems.DROWNED_DREAM_ARMOR_TRIM, 25))
                // very rare
                .add(single(ModItems.ECHO_SCRAP, 10))   // ~1%
                .add(single(ModItems.ECHO_INGOT, 1));  // ~0.1%
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        for (Color color : COLORS) {
            output.accept(ruinLoot(color.name()), LootTable.lootTable().withPool(fullPool(color)));
        }
    }
}

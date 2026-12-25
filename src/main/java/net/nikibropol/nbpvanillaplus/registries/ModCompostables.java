package net.nikibropol.nbpvanillaplus.registries;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.nikibropol.nbpvanillaplus.block.ModBlocks;
import net.nikibropol.nbpvanillaplus.item.ModItems;

public class ModCompostables {
    public static void registerCompostables() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            compostable(context, ContextIntProviders.COMPOSTABLE_LOW, // 30%
                    ModItems.ECHOBERRY, ModItems.AMETHYST_SWEET_BERRIES, ModItems.FLOWTAREM_SEEDS, ModItems.DREAM_SEEDS,
                    ModBlocks.DREAM_PETALS_GREEN, ModBlocks.DREAM_PETALS_BLUE,
                    ModBlocks.DREAM_PETALS_PURPLE, ModBlocks.DREAM_PETALS_LIGHT_BLUE);
            compostable(context, ContextIntProviders.COMPOSTABLE_LOW_MEDIUM, ModItems.STRANGE_BEETROOT_SEEDS); // 50%
            compostable(context, ContextIntProviders.COMPOSTABLE_MEDIUM, ModItems.FLOWTAREM); // 65%
            compostable(context, ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE, ModItems.STRANGE_BEETROOT); // 100%
        });
    }

    private static void compostable(DefaultItemComponentEvents.ModifyContext context, ResourceKey<ContextIntProvider> chance, ItemLike... items) {
        for (ItemLike item : items) {
            context.modify(item.asItem(), builder -> builder.set(DataComponents.COMPOSTABLE, new Compostable(chance)));
        }
    }
}

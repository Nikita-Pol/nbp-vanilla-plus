package net.nikibropol.nbpvanillaplus.registries;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;

import java.util.List;

public class ModFuels {
    public static void registerFuels() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            for (String color : List.of("green", "purple", "blue", "light_blue")) {
                String dream = "dream_" + color;

                fuel(context, ContextIntProviders.COOKING_TIME_WOOD_BLOCKS,
                        dream + "_log", dream + "_wood", "stripped_" + dream + "_log", "stripped_" + dream + "_wood",
                        dream + "_planks", dream + "_wood_stairs", dream + "_wood_fence", dream + "_wood_fence_gate",
                        dream + "_wood_trapdoor", dream + "_wood_pressure_plate");
                fuel(context, ContextIntProviders.COOKING_TIME_WOOD_SLABS, dream + "_wood_slab");
                fuel(context, ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE, dream + "_wood_door", dream + "_wood_sign");
                fuel(context, ContextIntProviders.COOKING_TIME_HANGING_SIGNS, dream + "_wood_hanging_sign");
                fuel(context, ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL, dream + "_wood_button");
                fuel(context, ContextIntProviders.COOKING_TIME_DRY_PLANTS, dream + "_sapling");
            }
        });
    }

    private static void fuel(DefaultItemComponentEvents.ModifyContext context, ResourceKey<ContextIntProvider> burnTime, String... names) {
        for (String name : names) {
            Item item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, name)).orElseThrow();
            context.modify(item, builder -> builder.set(DataComponents.COOKING_FUEL,
                    new CookingFuel(burnTime, ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)));
        }
    }
}

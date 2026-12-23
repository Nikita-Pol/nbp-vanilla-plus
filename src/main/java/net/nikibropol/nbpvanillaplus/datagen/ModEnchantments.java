package net.nikibropol.nbpvanillaplus.datagen;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.MultiplyValue;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.tags.ModTags;

public class ModEnchantments {
    public static final ResourceKey<Enchantment> MOB_XP_BOOST = createKey("mob_xp_boost");
    public static final ResourceKey<Enchantment> BLOCK_XP_BOOST = createKey("block_xp_boost");

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);

        // Weapons --> more XP from mobs
        register(context, MOB_XP_BOOST, Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.Items.MOB_XP_BOOST_ENCHANTABLE),
                                1, 3,
                                Enchantment.dynamicCost(15, 9), Enchantment.dynamicCost(65, 9),
                                4, EquipmentSlotGroup.HAND))
                .withEffect(EnchantmentEffectComponents.MOB_EXPERIENCE,
                        new MultiplyValue(LevelBasedValue.perLevel(1.5F, 0.5F))));

        // Pickaxes, hoes --> more XP from blocks, not with Silk Touch
        register(context, BLOCK_XP_BOOST, Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.Items.BLOCK_XP_BOOST_ENCHANTABLE),
                                1, 3,
                                Enchantment.dynamicCost(15, 9), Enchantment.dynamicCost(65, 9),
                                4, EquipmentSlotGroup.MAINHAND))
                .exclusiveWith(HolderSet.direct(enchantments.getOrThrow(Enchantments.SILK_TOUCH)))
                .withEffect(EnchantmentEffectComponents.BLOCK_EXPERIENCE,
                        new MultiplyValue(LevelBasedValue.perLevel(1.5F, 0.5F))));
    }

    private static ResourceKey<Enchantment> createKey(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, name));
    }

    private static void register(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> key,
                                 Enchantment.Builder builder) {
        context.register(key, builder.build(key.identifier()));
    }
}

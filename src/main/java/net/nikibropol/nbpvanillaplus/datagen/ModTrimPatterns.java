package net.nikibropol.nbpvanillaplus.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;

import java.util.List;

public class ModTrimPatterns {
    public static final ResourceKey<TrimPattern> DREAM = createKey("dream");
    public static final ResourceKey<TrimPattern> DROWNED_DREAM= createKey("drowned_dream"); //dreamscape lakes trim
    public static final ResourceKey<TrimPattern> CREAKED = createKey("creaked");
    public static final ResourceKey<TrimPattern> SCULKED = createKey("sculked");

    public static final List<ResourceKey<TrimPattern>> ALL = List.of(DREAM, DROWNED_DREAM, CREAKED, SCULKED);

    public static void bootstrap(BootstrapContext<TrimPattern> context) {
        TrimPatterns.register(context, DREAM);
        TrimPatterns.register(context, DROWNED_DREAM);
        TrimPatterns.register(context, CREAKED);
        TrimPatterns.register(context, SCULKED);
    }

    private static ResourceKey<TrimPattern> createKey(String name) {
        return ResourceKey.create(Registries.TRIM_PATTERN, Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, name));
    }
}
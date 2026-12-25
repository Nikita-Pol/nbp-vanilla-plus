package net.nikibropol.nbpvanillaplus.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.equipment.trim.MaterialAssetGroup;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

public class ModAtlasProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModAtlasProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> completableFuture) {
        this.pathProvider = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "atlases");
    }

    @Override
    public CompletableFuture<?> run(final CachedOutput cache) {
        JsonArray sources = new JsonArray();
        JsonObject nullEntry = new JsonObject();
        nullEntry.addProperty("type", "single");
        nullEntry.addProperty("resource", NBPVanillaPlus.MOD_ID + ":entity/shulker/reinforced_shulker");
        sources.add(nullEntry);
        JsonObject root = new JsonObject();
        root.add("sources", sources);
        for (DyeColor color : DyeColor.values()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("type", "single");
            entry.addProperty("resource", NBPVanillaPlus.MOD_ID + ":entity/shulker/reinforced_shulker_" + color.getSerializedName());
            sources.add(entry);

        }

        return CompletableFuture.allOf(
                DataProvider.saveStable(cache, root, this.pathProvider.file(Identifier.withDefaultNamespace("shulker_boxes"), "json")),
                DataProvider.saveStable(cache, SpriteSources.FILE_CODEC, armorTrims(), this.pathProvider.json(AtlasIds.ARMOR_TRIMS)));
    }

    private static List<SpriteSource> armorTrims() {
        List<Identifier> textures = new ArrayList<>();
        for (ResourceKey<TrimPattern> pattern : ModTrimPatterns.ALL) {
            for (EquipmentClientInfo.LayerType layer : List.of(
                    EquipmentClientInfo.LayerType.HUMANOID, EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS)) {
                textures.add(pattern.identifier().withPrefix(layer.trimAssetPrefix() + "/"));
            }
        }

        Map<String, Identifier> palettes = new TreeMap<>();
        for (ItemModelGenerators.TrimMaterialData material : ItemModelGenerators.TRIM_MATERIAL_MODELS) {
            addPalette(palettes, material.assets().base());
            material.assets().overrides().values().forEach(asset -> addPalette(palettes, asset)); // *_darker
        }
        return List.of(new PalettedPermutations(textures, palette("trim_palette"), palettes));
    }

    private static void addPalette(Map<String, Identifier> palettes, MaterialAssetGroup.AssetInfo asset) {
        palettes.put(asset.suffix(), palette(asset.suffix()));
    }

    private static Identifier palette(String name) {
        return Identifier.withDefaultNamespace("trims/color_palettes/" + name);
    }

    @Override
    public String getName() {
        return "NBP Vanilla Plus Atlas Provider";
    }
}
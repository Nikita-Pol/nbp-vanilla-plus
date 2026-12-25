package net.nikibropol.nbpvanillaplus.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import net.minecraft.client.resources.metadata.texture.PaletteMetadataSection;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModAtlasProvider implements DataProvider {
    private static final Identifier TRIM_BASE = Identifier.withDefaultNamespace("trim_base");
    private static final Codec<PaletteMetadataSection> PALETTE_META =
            PaletteMetadataSection.TYPE.codec().fieldOf(PaletteMetadataSection.TYPE.name()).codec();

    private final PackOutput.PathProvider pathProvider;
    private final PackOutput.PathProvider textures;

    public ModAtlasProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> completableFuture) {
        this.pathProvider = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "atlases");
        this.textures = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures");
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

        List<CompletableFuture<?>> files = new ArrayList<>();
        files.add(DataProvider.saveStable(cache, root,
                this.pathProvider.file(Identifier.withDefaultNamespace("shulker_boxes"), "json")));

        // each trim texture tells the game which base palette it is drawn in
        for (Identifier texture : trimTextures()) {
            files.add(DataProvider.saveStable(cache, PALETTE_META, new PaletteMetadataSection(TRIM_BASE),
                    this.textures.file(texture, "png.mcmeta")));
        }
        return CompletableFuture.allOf(files.toArray(CompletableFuture[]::new));
    }

    private static List<Identifier> trimTextures() {
        List<Identifier> textures = new ArrayList<>();
        for (ResourceKey<TrimPattern> pattern : ModTrimPatterns.ALL) {
            for (EquipmentClientInfo.LayerType layer : List.of(
                    EquipmentClientInfo.LayerType.HUMANOID, EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS)) {
                textures.add(pattern.identifier().withPrefix(layer.trimAssetPrefix() + "/"));
            }
        }
        return textures;
    }

    @Override
    public String getName() {
        return "NBP Vanilla Plus Atlas Provider";
    }
}
package net.nikibropol.nbpvanillaplus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.config.ModConfig;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ModPanorama {
    public static final Identifier VANILLA = Identifier.withDefaultNamespace("textures/gui/title/background/panorama");
    private static final List<String> FOLDERS = List.of("echo", "dreamscape", "pale");
    // chosen once per game launch
    private static final String RANDOM = FOLDERS.get(ThreadLocalRandom.current().nextInt(FOLDERS.size()));

    private static Identifier choose(Identifier original) {
        return switch (ModConfig.get().panorama) {
            case OFF -> original;
            case RANDOM -> panorama(RANDOM);
            case PANORAMA_ECHO -> panorama("echo");
            case PANORAMA_DREAMSCAPE -> panorama("dreamscape");
            case PANORAMA_PALE -> panorama("pale");
        };
    }

    private static Identifier panorama(String folder) {
        return NBPVanillaPlus.id("textures/gui/panorama/" + folder + "/panorama");
    }

    // without all 6 images the game doesn't start, so the vanilla panorama is used
    public static Identifier chooseExisting(Identifier original, ResourceManager resourceManager) {
        Identifier chosen = choose(original);
        for (int side = 0; side < 6; side++) {
            if (resourceManager.getResource(chosen.withSuffix("_" + side + ".png")).isEmpty()) return original;
        }
        return chosen;
    }

    public static void reload() {
        Minecraft.getInstance().getTextureManager().registerAndLoad(VANILLA, new CubeMapTexture(VANILLA));
    }
}

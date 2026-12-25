package net.nikibropol.nbpvanillaplus.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import net.nikibropol.nbpvanillaplus.item.ModItems;
import net.nikibropol.nbpvanillaplus.item.custom.BiomeTrackerItem;

public class BiomeTrackerHUD {

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "biome_tracker_hud"),
                BiomeTrackerHUD::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden())
            return;

        if (!UtilHUD.hasItem(mc.player, itemStack ->
                        itemStack.is(ModItems.BIOME_TRACKER), ModConfig.get().hud.biomeTrackerMode))
            return;

        Component biomeName = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                .map(key -> Component.translatable(Util.makeDescriptionId("biome", key.identifier())))
                .orElse(Component.literal("?"));
        Component text = Component.translatable("hud.nbp-vanilla-plus.biome_tracker", biomeName);

        int x = (graphics.guiWidth() - mc.font.width(text)) / 2;
        int y = graphics.guiHeight() - ModConfig.get().hud.biomeTrackerOffsetY;
        graphics.text(mc.font, text, x, y, 0xFFFFFFFF, true);
    }
}

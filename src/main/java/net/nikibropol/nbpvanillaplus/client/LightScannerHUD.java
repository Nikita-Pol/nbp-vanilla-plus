package net.nikibropol.nbpvanillaplus.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import net.nikibropol.nbpvanillaplus.item.ModItems;
import net.nikibropol.nbpvanillaplus.item.custom.LightScannerItem;

public class LightScannerHUD {

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "light_scanner_hud"),
                LightScannerHUD::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.hud.isHidden()) {
            return;
        }

        if (!UtilHUD.hasItem(mc.player, itemStack ->
                        itemStack.is(ModItems.LIGHT_SCANNER) && LightScannerItem.isHudEnabled(itemStack),
                ModConfig.get().hud.lightScannerMode))
            return;

        BlockPos position = mc.player.blockPosition();
        int blockLight = mc.level.getBrightness(LightLayer.BLOCK, position);

        Component text = Component.translatable("hud.nbp-vanilla-plus.light_scanner", blockLight);
        int color = blockLight == 0 ? 0xFFFF5555 : 0xFFFFFFFF;

        int textWidth = mc.font.width(text);
        int x = (graphics.guiWidth() - textWidth) / 2;
        int y = graphics.guiHeight() - ModConfig.get().hud.lightScannerOffsetY;

        graphics.text(mc.font, text, x, y, color, true);
    }
}

package net.nikibropol.nbpvanillaplus;

import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.nikibropol.nbpvanillaplus.block.ModBlocks;
import net.nikibropol.nbpvanillaplus.block.entity.ModBlockEntities;
import net.nikibropol.nbpvanillaplus.block.entity.renderer.ReinforceShulkerBoxBlockEntityRenderer;
import net.nikibropol.nbpvanillaplus.client.*;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import net.nikibropol.nbpvanillaplus.entity.ModEntities;
import net.nikibropol.nbpvanillaplus.entity.client.EchoArrowRenderer;
import net.nikibropol.nbpvanillaplus.entity.client.EchoCreakingRenderer;
import net.nikibropol.nbpvanillaplus.menu.ModMenuTypes;
import net.nikibropol.nbpvanillaplus.menu.custom.ReinforcedShulkerBoxScreen;

import java.util.List;

public class NBPVanillaPlusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoConfig.getConfigHolder(ModConfig.class).registerSaveListener((holder, config) -> {
            ModPanorama.reload();
            return InteractionResult.SUCCESS;
        });

        leavesTint(0xFF4CAF50, ModBlocks.DREAM_GREEN_LEAVES);
        leavesTint(0xFF9C6BFF, ModBlocks.DREAM_PURPLE_LEAVES);
        leavesTint(0xFF3F6BFF, ModBlocks.DREAM_BLUE_LEAVES);
        leavesTint(0xFF7FD4FF, ModBlocks.DREAM_LIGHT_BLUE_LEAVES);

        CoordinatesHUD.register();
        ClockHUD.register();
        LightScannerHUD.register();
        BiomeTrackerHUD.register();

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ECHO_ARROW, EchoArrowRenderer::new);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                ModBlockEntities.REINFORCED_SHULKER_BOX_BE, ReinforceShulkerBoxBlockEntityRenderer::new);

        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
                ModMenuTypes.REINFORCED_SHULKER_BOX_MENU, ReinforcedShulkerBoxScreen::new);

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ECHO_CREAKING, EchoCreakingRenderer::new);

    }
    private static void leavesTint(int color, Block block) {
        BlockColorRegistry.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return color;
            }
        }), block);
    }
}

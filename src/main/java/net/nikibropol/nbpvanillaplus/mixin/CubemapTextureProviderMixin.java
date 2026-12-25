package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.texture.CubemapTextureProvider;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.nikibropol.nbpvanillaplus.client.ModPanorama;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CubemapTextureProvider.class)
public class CubemapTextureProviderMixin {
    // wraps the whole method, so the panorama is chosen here before Better Pale Garden changes it
    @WrapMethod(method = "prepareState(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureContents;")
    private TextureContents nbp$panorama(ResourceManager resourceManager, Identifier id, Operation<TextureContents> original) {
        Identifier chosen = id.equals(ModPanorama.VANILLA) ? ModPanorama.chooseExisting(id, resourceManager) : id;
        return original.call(resourceManager, chosen);
    }
}

package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.nikibropol.nbpvanillaplus.client.ModPanorama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CubeMapTexture.class)
public class CubeMapTextureMixin {
    // checks the texture itself, because Better Pale Garden may have already changed the original
    @ModifyExpressionValue(method = "loadContents", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/CubeMapTexture;resourceId()Lnet/minecraft/resources/Identifier;"))
    private Identifier nbp$panorama(Identifier original, ResourceManager resourceManager) {
        boolean isPanorama = ((CubeMapTexture) (Object) this).resourceId().equals(ModPanorama.VANILLA);
        return isPanorama ? ModPanorama.chooseExisting(original, resourceManager) : original;
    }
}

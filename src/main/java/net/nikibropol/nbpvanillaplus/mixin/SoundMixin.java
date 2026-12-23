package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.Identifier;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Sound.class)
public class SoundMixin {
    @Shadow
    @Final
    private Identifier location;

    // how often the mod tracks are chosen among vanilla music
    @ModifyReturnValue(method = "getWeight", at = @At("RETURN"))
    private int nbp$trackWeight(int original) {
        return this.location.getNamespace().equals(NBPVanillaPlus.MOD_ID)
                ? ModConfig.get().music.modTrackWeight : original;
    }
}

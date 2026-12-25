package net.nikibropol.nbpvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.client.StereoJukeboxSound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelEventHandler.class)
public class LevelEventHandlerMixin {

    // only for discs in the mod, vanilla discs stay the same
    @WrapOperation(method = "playJukeboxSong", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;forJukeboxSong(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;"))
    private SimpleSoundInstance nbp$stereoDisc(SoundEvent sound, Vec3 pos, Operation<SimpleSoundInstance> original) {
        if (sound.location().getNamespace().equals(NBPVanillaPlus.MOD_ID)) {
            return new StereoJukeboxSound(sound, pos);
        }
        return original.call(sound, pos);
    }
}

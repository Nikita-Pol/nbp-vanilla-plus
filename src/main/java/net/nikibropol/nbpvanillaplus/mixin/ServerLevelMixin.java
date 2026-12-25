package net.nikibropol.nbpvanillaplus.mixin;

import net.minecraft.server.level.ServerLevel;
import net.nikibropol.nbpvanillaplus.event.DreamscapeSleep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    // vanilla counts only players in the Dreamscape but the Overworld players matter too
    @Inject(method = "announceSleepStatus", at = @At("HEAD"), cancellable = true)
    private void announceDreamscapeSleep(CallbackInfo callbackInfo) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (DreamscapeSleep.isDreamscape(level)) {
            DreamscapeSleep.announce(level);
            callbackInfo.cancel();
        }
    }
}

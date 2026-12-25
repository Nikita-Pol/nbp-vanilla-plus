package net.nikibropol.nbpvanillaplus.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The game makes only mono sounds quieter with distance
// Discs in the mod are stereo so try to imitate quieter with distance
public class StereoJukeboxSound extends SimpleSoundInstance implements TickableSoundInstance {
    private static final float MAX_DISTANCE = 64.0F; // same as vanilla discs

    private final Vec3 jukebox;

    public StereoJukeboxSound(SoundEvent sound, Vec3 jukebox) {
        super(sound.location(), SoundSource.RECORDS, 1.0F, 1.0F, SoundInstance.createUnseededRandom(),
                false, 0, SoundInstance.Attenuation.NONE, jukebox.x, jukebox.y, jukebox.z, false);
        this.jukebox = jukebox;
        this.tick();
    }

    @Override
    public void tick() {
        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
        if (camera.isInitialized()) {
            this.volume = volumeAt(camera.position().distanceTo(this.jukebox));
        }
    }

    static float volumeAt(double distance) {
        return Mth.clamp(1.0F - (float) distance / MAX_DISTANCE, 0.0F, 1.0F);
    }

    // a disc started far away must be heard when the player comes closer
    @Override
    public boolean canStartSilent() {
        return true;
    }

    // LevelEventHandler stops the sound when the disc is taken out
    @Override
    public boolean isStopped() {
        return false;
    }
}

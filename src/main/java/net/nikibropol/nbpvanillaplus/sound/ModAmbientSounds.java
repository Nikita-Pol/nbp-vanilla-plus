package net.nikibropol.nbpvanillaplus.sound;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.worldgen.biome.ModBiomes;

import java.util.*;

public class ModAmbientSounds {

    public record Playlist(Holder.Reference<SoundEvent> event, List<String> files) {}

    private static final Map<ResourceKey<Biome>, List<String>> TRACKS = new LinkedHashMap<>();
    private static final Map<ResourceKey<Biome>, Holder.Reference<SoundEvent>> EVENTS = new LinkedHashMap<>();

    public static void registerAmbientSounds() {
        defineMusic();

        for (ResourceKey<Biome> biome : TRACKS.keySet()) {
            String name = "music_" + biome.identifier().getPath();
            Holder.Reference<SoundEvent> event = ModSounds.registerSoundEventAsHolder(name);
            EVENTS.put(biome, event);
            register(name, event, biome);
        }
    }

    private static void defineMusic() {
        track("break_time", ModBiomes.DREAM_BLUE);
        track("lets_be_happy", ModBiomes.DREAM_PURPLE);
        track("after_all", ModBiomes.DREAM_LIGHT_BLUE);
        track("breathe_blur", ModBiomes.DREAM_LIGHT_BLUE);
        track("evening", ModBiomes.DREAM_PURPLE);
        track("informated", ModBiomes.DREAM_LIGHT_BLUE);
        track("memories", ModBiomes.DREAM_GREEN);
        track("nebula", ModBiomes.DREAM_BLUE);
        track("restart", ModBiomes.DREAM_GREEN);
        track("still_there", ModBiomes.DREAM_BLUE);
        track("times_up", ModBiomes.DREAM_PURPLE);
        track("nameless_echoes", ModBiomes.DREAM_GREEN);
        track("ambient_broken_eternity",
                ModBiomes.DREAM_BLUE, ModBiomes.DREAM_GREEN, ModBiomes.DREAM_PURPLE, ModBiomes.DREAM_LIGHT_BLUE);

        // this track is in NikiBroPol Enhanced Music
        track("nbp-enhanced-music:ambient_sleeping_forest",
                ModBiomes.DREAM_GREEN, ModBiomes.DREAM_PURPLE, ModBiomes.DREAM_BLUE, ModBiomes.DREAM_LIGHT_BLUE);
    }

    public static List<Playlist> playlists() {
        List<Playlist> result = new ArrayList<>();
        EVENTS.forEach((biome, event) -> result.add(new Playlist(event, TRACKS.get(biome))));
        return result;
    }

    @SafeVarargs
    private static void track(String file, ResourceKey<Biome>... biomes) {
        for (ResourceKey<Biome> biome : biomes) {
            TRACKS.computeIfAbsent(biome, resourceKey -> new ArrayList<>()).add(file);
        }
    }

    @SafeVarargs
    private static void register(String id, Holder.Reference<SoundEvent> soundEvent,
                                 ResourceKey<Biome>... biomes) {
        BiomeModifications.create(Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, id))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.includeByKey(biomes),
                        context -> context.getAttributes().set(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(soundEvent)));
    }
}
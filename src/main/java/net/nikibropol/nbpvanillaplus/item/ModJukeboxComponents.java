package net.nikibropol.nbpvanillaplus.item;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;
import net.nikibropol.nbpvanillaplus.datagen.ModJukeboxSongs;

import java.util.Map;

public class ModJukeboxComponents {
    // Music Disc --> Jukebox Song
    // New disc = new Map.entry() here + new item in ModItems (without jukeboxPlayable!)
    private static final Map<Item, ResourceKey<JukeboxSong>> MUSIC_DISCS = Map.ofEntries(
            Map.entry(ModItems.ONLY_ONCE_MORE_MUSIC_DISC, ModJukeboxSongs.ONLY_ONCE_MORE_KEY),
            Map.entry(ModItems.DUSK_TO_DAWN_MUSIC_DISC, ModJukeboxSongs.DUSK_TO_DAWN_KEY),
            Map.entry(ModItems.BROKEN_ETERNITY_MUSIC_DISC, ModJukeboxSongs.BROKEN_ETERNITY_KEY),
            Map.entry(ModItems.SLEEPING_FOREST_MUSIC_DISC, ModJukeboxSongs.SLEEPING_FOREST_KEY),
            Map.entry(ModItems.DREAMS_MUSIC_DISC, ModJukeboxSongs.DREAMS_KEY),
            Map.entry(ModItems.INTO_SILENCE_MUSIC_DISC, ModJukeboxSongs.INTO_SILENCE_KEY),
            Map.entry(ModItems.JUST_A_MEMORY_MUSIC_DISC, ModJukeboxSongs.JUST_A_MEMORY_KEY),
            Map.entry(ModItems.MUSIC_BOXY_MUSIC_DISC, ModJukeboxSongs.MUSIC_BOXY_KEY));

    public static void registerJukeboxComponents(){
        // Runs on every world/server join, after item components are rebuilt
        DefaultItemComponentEvents.MODIFY.register(context ->
                context.modify(MUSIC_DISCS::containsKey, (builder, lookup, item) -> {
                    ResourceKey<JukeboxSong> key = MUSIC_DISCS.get(item);

                    // Song exists only if the world has mod datapack (singleplayer / server with mod)
                    // Server without mod --> no song --> no component --> no crash on join
                    lookup.lookup(Registries.JUKEBOX_SONG)
                            .flatMap(songs -> songs.get(key))
                            .ifPresent(song -> builder.set(DataComponents.JUKEBOX_PLAYABLE, new JukeboxPlayable(song)));
                }));
    }
}

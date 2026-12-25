package net.nikibropol.nbpvanillaplus.event;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.nikibropol.nbpvanillaplus.block.custom.AmethystBedBlock;
import net.nikibropol.nbpvanillaplus.worldgen.dimension.ModDimensions;

import java.util.List;

public class DreamscapeSleep {
    private static final int SLEEP_TICKS = 100;

    private static final Player.BedSleepingProblem ORDINARY_BED = new Player.BedSleepingProblem(
            Component.translatable("block.nbp-vanilla-plus.amethyst_bed.need_amethyst"));
    private static final Player.BedSleepingProblem WRONG_TIME = new Player.BedSleepingProblem(
            Component.translatable("block.nbp-vanilla-plus.amethyst_bed.no_sleep"));

    public static void register() {
        EntitySleepEvents.ALLOW_SLEEPING.register((player, pos) -> {
            if (!(player.level() instanceof ServerLevel level) || !isDreamscape(level)) return null;
            if (!isAmethystBed(level, pos)) return ORDINARY_BED;
            return canSleep(level.getServer().overworld()) ? null : WRONG_TIME;
        });

        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((player, pos) ->
                !isDreamscape(player.level()) || isAmethystBed(player.level(), pos));

        EntitySleepEvents.ALLOW_RESETTING_TIME.register(player -> !isDreamscape(player.level()));

        ServerTickEvents.START_LEVEL_TICK.register(DreamscapeSleep::tick);
    }

    private static void tick(ServerLevel level) {
        if (!isDreamscape(level)) return;
        List<ServerPlayer> sleeping = level.players().stream().filter(LivingEntity::isSleeping).toList();
        if (sleeping.isEmpty()) return;

        ServerLevel overworld = level.getServer().overworld();
        if (!canSleep(overworld)) {
            // the day ended or a thunderstorm started
            sleeping.forEach(player -> player.stopSleepInBed(false, true));
            return;
        }

        long longEnough = sleeping.stream().filter(player -> player.getSleepTimer() >= SLEEP_TICKS).count();
        if (longEnough < sleepersNeeded(level)) return;

        skipDayOrRain(overworld);
        sleeping.forEach(player -> player.stopSleepInBed(false, true));
    }

    // opposite of a usual bed
    private static boolean canSleep(ServerLevel overworld) {
        return !overworld.isThundering() && (overworld.isBrightOutside() || overworld.isRaining());
    }

    private static void skipDayOrRain(ServerLevel overworld) {
        if (overworld.isBrightOutside() && overworld.getGameRules().get(GameRules.ADVANCE_TIME)) {
            overworld.dimensionType().defaultClock().ifPresent(clock ->
                    overworld.clockManager().moveToTimeMarker(clock, ClockTimeMarkers.NIGHT));
        }
        if (overworld.isRaining() && overworld.getGameRules().get(GameRules.ADVANCE_WEATHER)) {
            overworld.resetWeatherCycle();
        }
    }

    // players in the overworld also need to count
    private static int sleepersNeeded(ServerLevel dreamscape) {
        long active = dreamscape.getServer().getPlayerList().getPlayers().stream()
                .filter(player -> !player.isSpectator())
                .filter(player -> isDreamscape(player.level()) || player.level().dimension().equals(Level.OVERWORLD))
                .count();
        int percentage = dreamscape.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE);
        return Math.max(1, Mth.ceil(active * percentage / 100.0F));
    }

    public static void announce(ServerLevel dreamscape) {
        if (!dreamscape.canSleepThroughNights()) return;
        if (dreamscape.getServer().isSingleplayer() && !dreamscape.getServer().isPublished()) return;

        long sleeping = dreamscape.players().stream().filter(LivingEntity::isSleeping).count();
        int needed = sleepersNeeded(dreamscape);
        Component message = sleeping >= needed
                ? Component.translatable("sleep.nbp-vanilla-plus.skipping_day")
                : Component.translatable("sleep.players_sleeping", sleeping, needed);
        dreamscape.players().forEach(player -> player.sendOverlayMessage(message));
    }

    public static boolean isDreamscape(Level level) {
        return level.dimension().equals(ModDimensions.DREAMSCAPE_LEVEL_KEY);
    }

    private static boolean isAmethystBed(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof AmethystBedBlock;
    }
}

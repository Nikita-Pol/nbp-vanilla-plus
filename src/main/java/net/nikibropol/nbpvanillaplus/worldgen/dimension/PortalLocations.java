package net.nikibropol.nbpvanillaplus.worldgen.dimension;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.block.ModBlocks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class PortalLocations {
    // saved with the dimension, one position per portal
    private static final AttachmentType<List<BlockPos>> PORTALS = AttachmentRegistry.createPersistent(
            Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "active_portals"), BlockPos.CODEC.listOf());

    public static void add(ServerLevel serverLevel, BlockPos blockPos) {
        List<BlockPos> portals = new ArrayList<>(serverLevel.getAttachedOrElse(PORTALS, List.of()));
        if (portals.contains(blockPos)) return;
        portals.add(blockPos.immutable());
        serverLevel.setAttached(PORTALS, List.copyOf(portals));
    }

    public static Optional<BlockPos> nearest(ServerLevel serverLevel, BlockPos from) {
        List<BlockPos> portals = new ArrayList<>(serverLevel.getAttachedOrElse(PORTALS, List.of()));
        // forget broken portals, check only loaded chunks
        if (portals.removeIf(blockPos -> serverLevel.isLoaded(blockPos) && !serverLevel.getBlockState(blockPos).is(ModBlocks.DREAM_PORTAL))) {
            serverLevel.setAttached(PORTALS, List.copyOf(portals));
        }
        return portals.stream().min(Comparator.comparingDouble(blockPos -> blockPos.distSqr(from)));
    }

    public static void registerPortalLocations() {
        NBPVanillaPlus.LOGGER.info("Registering portal locations for " + NBPVanillaPlus.MOD_ID);
    }
}

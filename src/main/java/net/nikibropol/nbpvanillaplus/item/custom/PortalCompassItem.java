package net.nikibropol.nbpvanillaplus.item.custom;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.nikibropol.nbpvanillaplus.worldgen.dimension.ModDimensions;
import net.nikibropol.nbpvanillaplus.worldgen.dimension.PortalLocations;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class PortalCompassItem extends BiomeTrackerItem {
    // dimensions where the compass works, NOT the Overworld
    private static final Set<ResourceKey<Level>> DIMENSIONS = Set.of(ModDimensions.DREAMSCAPE_LEVEL_KEY);

    public PortalCompassItem(Properties properties, Component... tooltips) {
        super(properties, tooltips);
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel serverLevel, Entity entity, EquipmentSlot equipmentSlot) {
        if (entity.tickCount % 20 != 0)
            return;

        LodestoneTracker target = null;
        if (DIMENSIONS.contains(serverLevel.dimension())) {
            target = PortalLocations.nearest(serverLevel, entity.blockPosition())
                    .map(pos -> new LodestoneTracker(Optional.of(GlobalPos.of(serverLevel.dimension(), pos)), false))
                    .orElse(null);
        }

        if (Objects.equals(target, itemStack.get(DataComponents.LODESTONE_TRACKER)))
            return;
        if (target == null)
            itemStack.remove(DataComponents.LODESTONE_TRACKER);
        else
            itemStack.set(DataComponents.LODESTONE_TRACKER, target);
    }
}

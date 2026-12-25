package net.nikibropol.nbpvanillaplus.item.custom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class BiomeTrackerItem extends Item {

    private final Component[] tooltips;

    public BiomeTrackerItem(Properties properties, Component... tooltips) {
        super(properties);
        this.tooltips = tooltips;
    }
    @Override
    public void appendHoverText(ItemStack itemStack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag tooltipFlag) {
        for (Component tooltip : tooltips) {
            builder.accept(tooltip);
        }
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
    }
}

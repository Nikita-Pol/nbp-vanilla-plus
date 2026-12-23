package net.nikibropol.nbpvanillaplus.client;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.nikibropol.nbpvanillaplus.config.ModeHUD;

import java.util.function.Predicate;

public class UtilHUD {
    public static boolean hasItem(Player player, Predicate<ItemStack> isItem, ModeHUD mode) {
        return switch (mode) {
            case INVENTORY -> player.getInventory().contains(isItem);
            case HANDS -> isItem.test(player.getMainHandItem()) || isItem.test(player.getOffhandItem());
            case OFF -> false;
        };
    }
}

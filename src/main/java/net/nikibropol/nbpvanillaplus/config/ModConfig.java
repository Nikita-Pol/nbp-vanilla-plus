package net.nikibropol.nbpvanillaplus.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "nbp-vanilla-plus")
public class ModConfig implements ConfigData {

    @ConfigEntry.Category("general")
    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
    public PanoramaMode panorama = PanoramaMode.RANDOM;

    @ConfigEntry.Category("HUD")
    @ConfigEntry.Gui.TransitiveObject
    public HUD hud = new HUD();

    public static class HUD {
        @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
        public ModeHUD compassMode = ModeHUD.HANDS;
        @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
        public ModeHUD clockMode = ModeHUD.HANDS;
        @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
        public ModeHUD biomeTrackerMode = ModeHUD.HANDS;
        @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
        public ModeHUD lightScannerMode = ModeHUD.INVENTORY;
        public int clockOffsetY = 70;
        public int compassCoordinatesOffsetY = 81;
        public int lightScannerOffsetY = 93;
        public int biomeTrackerOffsetY = 104;
    }

    @ConfigEntry.Category("tweaks")
    @ConfigEntry.Gui.TransitiveObject
    public Tweaks tweaks = new Tweaks();

    public static class Tweaks {
        @ConfigEntry.Gui.Tooltip
        public boolean bonemealMossWithPlantAbove = true;
        @ConfigEntry.Gui.Tooltip
        public boolean bonemealMossUnderPlants = true;
        @ConfigEntry.Gui.Tooltip
        public boolean bonemealThroughMossCarpets = true;
        public boolean pathSpeedBoost = true;
    }

    public static ModConfig get() {
        return AutoConfig.getConfigHolder(ModConfig.class).getConfig();
    }
}

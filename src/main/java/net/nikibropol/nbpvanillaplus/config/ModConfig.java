package net.nikibropol.nbpvanillaplus.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "nbp-vanilla-plus")
public class ModConfig implements ConfigData {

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

    @ConfigEntry.Category("pale_garden")
    @ConfigEntry.Gui.TransitiveObject
    public PaleGarden paleGarden = new PaleGarden();
    public static class PaleGarden {
        public boolean customGrassColor = true;

        public boolean customPaleGarden = true;
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 16)
        public int radius = 8;
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 16)
        public int scanDown = 4;
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 16)
        public int scanUp = 6;
        public int blocksForFullEffect = 480;
        @ConfigEntry.BoundedDiscrete(min = 8, max = 256)
        public int fogDistance = 48;

        public boolean nightGreyMode = true;
    }

    @ConfigEntry.Category("music")
    @ConfigEntry.Gui.TransitiveObject
    public MusicSettings music = new MusicSettings();

    public static class MusicSettings {
        public boolean modMusicInVanillaBiomes = true;
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 50)
        public int modTrackWeight = 2;
        public boolean paleGardenMusic = true;
        public boolean stopMusicOnPaleGardenEnter = true;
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

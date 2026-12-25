package net.nikibropol.nbpvanillaplus.worldgen.dimension;

import com.mojang.datafixers.util.Pair;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.worldgen.biome.ModBiomes;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.attribute.*;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import java.util.List;
import java.util.Optional;

public class ModDimensions {
    public static final ResourceKey<LevelStem> DREAMSCAPE_KEY = ResourceKey.create(Registries.LEVEL_STEM,
            Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "dreamscape"));
    public static final ResourceKey<Level> DREAMSCAPE_LEVEL_KEY = ResourceKey.create(Registries.DIMENSION,
            Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "dreamscape"));
    public static final ResourceKey<DimensionType> DREAMSCAPE_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE,
            Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "dreamscape_type"));
    public static final ResourceKey<NoiseGeneratorSettings> DREAMSCAPE_NOISE = ResourceKey.create(Registries.NOISE_SETTINGS,
            Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "dreamscape"));

    public static void bootstrapType(BootstrapContext<DimensionType> context) {
        var blocks = context.lookup(Registries.BLOCK);

        context.register(DREAMSCAPE_TYPE, new DimensionType(
                false,
                false,
                false,
                false,
                0.5f,
                0,
                256,
                256,
                blocks.getOrThrow(BlockTags.INFINIBURN_OVERWORLD),
                0.2f,
                new DimensionType.MonsterSettings(ConstantInt.of(0), 0),
                DimensionType.Skybox.OVERWORLD,
                CardinalLighting.Type.DEFAULT,
                EnvironmentAttributeMap.builder().set(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0x27386B))
                        .set(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(0x0E1533))
                        .set(EnvironmentAttributes.SKY_LIGHT_FACTOR, 0.1f)
                        .set(EnvironmentAttributes.SKY_LIGHT_COLOR, ARGB.vector3fFromRGB24(0x6C78C8))
                        .set(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, ARGB.vector3fFromRGB24(0x6C78C8))
                        .set(EnvironmentAttributes.CLOUD_COLOR, ARGB.vector4fFromARGB32(0xFF2E3350))
                        .set(EnvironmentAttributes.CLOUD_HEIGHT, 320F)
                        .set(EnvironmentAttributes.STAR_BRIGHTNESS, 0.8f)
                        .set(EnvironmentAttributes.SUN_ANGLE, 180.0f)
                        .set(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD)
                        .set(EnvironmentAttributes.BED_RULE, new BedRule(BedRule.Rule.ALWAYS, BedRule.Rule.ALWAYS, false, false, Optional.empty()))
                        .set(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, false)
                        .set(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLINS, false)
                        .build(),
                HolderSet.empty(),
                Optional.empty()));
    }

    public static void bootstrapNoise(BootstrapContext<NoiseGeneratorSettings> context) {
        var noises = context.lookup(Registries.NOISE);

        DensityFunction gradient = DensityFunctions.yClampedGradient(0, 128, 1.0f, -1.0f); // поверхня ~Y64
        DensityFunction hills = DensityFunctions.mul(
                DensityFunctions.noise(noises.getOrThrow(Noises.SURFACE), 0.5, 0.0),
                DensityFunctions.constant(0.12f));
        DensityFunction mountains = DensityFunctions.mul(
                DensityFunctions.max(DensityFunctions.zero(),
                        DensityFunctions.add(
                                DensityFunctions.noise(noises.getOrThrow(Noises.CONTINENTALNESS), 2.0, 0.0),
                                DensityFunctions.constant(-0.25f))),
                DensityFunctions.constant(1.2f));

        DensityFunction finalDensity = DensityFunctions.add(
                DensityFunctions.linearUpscale( // cells 4x8x4, like NoiseSettings (1, 2) before
                        DensityFunctions.add(gradient, DensityFunctions.add(hills, mountains)), 4, 8),
                DensityFunctions.beardifier()); // smooths the ground under structures

        DensityFunction temperature = DensityFunctions.noise(noises.getOrThrow(Noises.TEMPERATURE), 1.0, 0.0);
        DensityFunction zero = DensityFunctions.zero();

        NoiseRouter router = new NoiseRouter(
                temperature,
                zero, zero, zero, zero, zero, // vegetation, continents, erosion, depth, ridges
                zero,                         // chunk surface level
                finalDensity);

        MaterialCondition onFloor = MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR);
        MaterialCondition underFloor = MaterialRules.stoneDepthCheck(0, true, CaveSurface.FLOOR);
        MaterialRule surface = MaterialRules.sequence(
                MaterialRules.ifTrue(
                        MaterialRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                        MaterialRules.state(Blocks.BEDROCK.defaultBlockState())),
                MaterialRules.ifTrue(onFloor, MaterialRules.state(Blocks.GRASS_BLOCK.defaultBlockState())),
                MaterialRules.ifTrue(underFloor, MaterialRules.state(Blocks.DIRT.defaultBlockState())),
                MaterialRules.state(Blocks.STONE.defaultBlockState())); // everything else

        context.register(DREAMSCAPE_NOISE, new NoiseGeneratorSettings(
                NoiseSettings.create(0, 256),
                Blocks.WATER.defaultBlockState(),
                router,
                Holder.direct(surface),
                List.of(),
                0,
                true,                 // no mobs from world generation
                Optional.empty(),     // no aquifers
                false,
                NoiseGeneratorSettings.DebugFunctions.EMPTY));
    }


    public static void bootstrapStem(BootstrapContext<LevelStem> context) {
        var biomes = context.lookup(Registries.BIOME);
        var dimTypes = context.lookup(Registries.DIMENSION_TYPE);
        var noiseSettings = context.lookup(Registries.NOISE_SETTINGS);

        Climate.Parameter full = Climate.Parameter.span(-2f, 2f);

        Climate.Parameter t1 = Climate.Parameter.span(-2f, -0.2f);
        Climate.Parameter t2 = Climate.Parameter.span(-0.2f, 0.0f);
        Climate.Parameter t3 = Climate.Parameter.span(0.0f, 0.2f);
        Climate.Parameter t4 = Climate.Parameter.span(0.2f, 2f);

        NoiseBasedChunkGenerator generator = new NoiseBasedChunkGenerator(
                MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(List.of(
                        Pair.of(Climate.parameters(t1, full, full, full, full, full, 0f), biomes.getOrThrow(ModBiomes.DREAM_PURPLE)),
                        Pair.of(Climate.parameters(t2, full, full, full, full, full, 0f), biomes.getOrThrow(ModBiomes.DREAM_BLUE)),
                        Pair.of(Climate.parameters(t3, full, full, full, full, full, 0f), biomes.getOrThrow(ModBiomes.DREAM_LIGHT_BLUE)),
                        Pair.of(Climate.parameters(t4, full, full, full, full, full, 0f), biomes.getOrThrow(ModBiomes.DREAM_GREEN))
                ))),
                noiseSettings.getOrThrow(DREAMSCAPE_NOISE));

        context.register(DREAMSCAPE_KEY, new LevelStem(dimTypes.getOrThrow(DREAMSCAPE_TYPE), generator));
    }
}

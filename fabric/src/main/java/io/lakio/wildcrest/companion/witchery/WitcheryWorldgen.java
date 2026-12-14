package io.lakio.wildcrest.companion.witchery;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Adds Witchery's trees and witch circles to the world's biomes, when Witchery is loaded (ADR-008). */
public final class WitcheryWorldgen {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private WitcheryWorldgen() {
    }

    public static void start() {
        // Without Witchery, its trees do not exist: placing them would stop the world's load.
        if (!FabricLoader.getInstance().isModLoaded(WitcheryTrees.MOD_ID)) {
            LOG.info("Witchery is not loaded: no Witchery tree to place");
            return;
        }
        for (WitcheryTrees.Placement placement : WitcheryTrees.PLACEMENTS) {
            BiomeModifications.addFeature(
                    BiomeSelectors.tag(TagKey.create(Registries.BIOME, ResourceLocation.parse(placement.biomeTag()))),
                    GenerationStep.Decoration.VEGETAL_DECORATION,
                    ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.parse(placement.placedFeature())));
        }
        // Fabric applies them when a world loads: the bench proves the trees, this line only the registration.
        LOG.info("Witchery's trees and witch circles registered for {} biome tags", WitcheryTrees.PLACEMENTS.size());
    }
}

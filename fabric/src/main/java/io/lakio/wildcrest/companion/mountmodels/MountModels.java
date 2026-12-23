package io.lakio.wildcrest.companion.mountmodels;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gives Cobblemon's loader, for each faulty model of Cobblemon Journey Mounts, the model that mod replaces with the
 * mod's seat on it (ADR-010). A model another resource pack puts above the mod's is left alone.
 */
public final class MountModels {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private MountModels() {
    }

    /** The model files as the loader listed them, the faulty ones repaired. */
    public static Map<ResourceLocation, Resource> repair(ResourceManager resources, Map<ResourceLocation, Resource> models) {
        Map<ResourceLocation, Resource> repaired = new LinkedHashMap<>(models);
        int count = 0;
        for (Map.Entry<ResourceLocation, Resource> model : repaired.entrySet()) {
            ResourceLocation location = model.getKey();
            Resource mount = model.getValue();
            if (!location.getNamespace().equals("cobblemon") || !MountModelsContract.isFaulty(location.getPath())
                    || !mount.sourcePackId().equals(MountModelsContract.MOD_ID)) {
                continue;
            }
            Resource original = below(resources.getResourceStack(location));
            if (original == null) {
                // Without Mega Showdown, its models have no original and no Pokémon uses them.
                continue;
            }
            model.setValue(MountModelsContract.keepsItsSeats(location.getPath()) ? original : grafted(location, original, mount));
            count++;
        }
        if (count > 0) {
            LOG.info("repaired {} models of Cobblemon Journey Mounts", count);
        }
        return repaired;
    }

    /** The file the mod's own replaces: the next one down in the stack, whose last is the highest. */
    private static Resource below(List<Resource> stack) {
        Resource original = null;
        for (Resource candidate : stack) {
            if (candidate.sourcePackId().equals(MountModelsContract.MOD_ID)) {
                return original;
            }
            original = candidate;
        }
        return null;
    }

    private static Resource grafted(ResourceLocation location, Resource original, Resource mount) {
        try {
            byte[] model = SeatGraft.graft(read(original), read(mount)).getBytes(StandardCharsets.UTF_8);
            return new Resource(original.source(), () -> new ByteArrayInputStream(model));
        } catch (IOException | IllegalArgumentException unfit) {
            LOG.warn("Cobblemon Journey Mounts' seat does not fit {} from {}: that model is used without it",
                    location, original.sourcePackId(), unfit);
            return original;
        }
    }

    private static String read(Resource resource) throws IOException {
        try (InputStream bytes = resource.open()) {
            return new String(bytes.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}

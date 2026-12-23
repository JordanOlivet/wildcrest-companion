package io.lakio.wildcrest.companion.mixin;

import io.lakio.wildcrest.companion.mountmodels.MountModels;
import io.lakio.wildcrest.companion.mountmodels.MountModelsContract;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cobblemon's loader reads the faulty models of Cobblemon Journey Mounts repaired (ADR-010).
 * Applied only where it fits ({@code MountModelsMixinPlugin}).
 */
@Pseudo
@Mixin(targets = MountModelsContract.MODEL_LOADER, remap = false)
abstract class CobblemonModelLoaderMixin {

    @Redirect(method = MountModelsContract.REGISTER_MODELS,
            at = @At(value = "INVOKE", target = MountModelsContract.LIST_MODELS),
            require = 1, allow = 1)
    private Map<ResourceLocation, Resource> wildcrest$repairMountModels(ResourceManager resources, String folder,
            Predicate<ResourceLocation> filter) {
        return MountModels.repair(resources, resources.listResources(folder, filter));
    }
}

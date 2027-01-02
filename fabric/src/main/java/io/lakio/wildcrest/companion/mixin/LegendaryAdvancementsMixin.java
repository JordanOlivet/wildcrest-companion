package io.lakio.wildcrest.companion.mixin;

import com.google.gson.JsonElement;
import io.lakio.wildcrest.companion.legendarytexts.AdvancementTexts;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Legendary Monuments' advancements, English in its data, get their translation keys as the game loads them (ADR-016). */
@Mixin(ServerAdvancementManager.class)
abstract class LegendaryAdvancementsMixin {

    @Unique
    private static final Logger WILDCREST_LOG = LoggerFactory.getLogger("Wildcrest Companion");

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"))
    private void wildcrest$makeTranslatable(Map<ResourceLocation, JsonElement> advancements, ResourceManager resources,
                                            ProfilerFiller profiler, CallbackInfo callback) {
        int changed = 0;
        for (Map.Entry<ResourceLocation, JsonElement> advancement : advancements.entrySet()) {
            if (advancement.getKey().getNamespace().equals(AdvancementTexts.NAMESPACE)) {
                changed += AdvancementTexts.makeTranslatable(advancement.getValue());
            }
        }
        WILDCREST_LOG.info("Legendary Monuments: {} texts of its advancements can be translated", changed);
    }
}

package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.lakio.wildcrest.companion.languagemix.LanguageMixResources;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Mixes languages by family when the game has loaded its texts and before it freezes them (ADR-004): the one
 * place every text passes, whatever mod or resource pack it comes from.
 */
@Mixin(ClientLanguage.class)
abstract class ClientLanguageMixin {

    @ModifyArg(method = "loadFrom",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap;copyOf(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;", remap = false),
            require = 1, allow = 1)
    private static Map<String, String> wildcrest$mixed(Map<String, String> table, @Local(argsOnly = true) ResourceManager resources,
                                                       @Local(argsOnly = true) List<String> languages) {
        return LanguageMixResources.mixed(table, resources, languages);
    }
}

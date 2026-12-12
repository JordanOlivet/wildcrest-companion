package io.lakio.wildcrest.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.lakio.wildcrest.companion.starterkit.GameTexts;
import io.lakio.wildcrest.companion.starterkit.StarterKitContract;
import io.lakio.wildcrest.companion.starterkit.StarterKitTexts;
import java.util.HashMap;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Starter Kit's chooser draws the server's kit texts and its own button in one language (ADR-006): each of the
 * four texts goes through {@link StarterKitTexts}, which takes the player's language where a resource pack
 * translates it. Applied only where the chooser still fits ({@code StarterKitMixinPlugin}).
 */
@Pseudo
@Mixin(targets = StarterKitContract.CHOOSER, remap = false)
abstract class StarterKitChooserMixin {

    @ModifyExpressionValue(method = StarterKitContract.RENDER_LABELS,
            at = @At(value = "FIELD", target = StarterKitContract.CHOOSE_TEXT, opcode = Opcodes.GETSTATIC),
            require = 1, allow = 1)
    private String wildcrest$chooseText(String shown) {
        return StarterKitTexts.chooseText(shown, GameTexts.INSTANCE);
    }

    @WrapOperation(method = StarterKitContract.RENDER_LABELS,
            at = @At(value = "INVOKE", target = StarterKitContract.FORMAT_KIT_NAME), require = 1, allow = 1)
    private String wildcrest$kitName(String kitName, Operation<String> format) {
        return StarterKitTexts.name(kitName, format.call(kitName), GameTexts.INSTANCE);
    }

    @WrapOperation(method = StarterKitContract.RENDER_LABELS,
            at = @At(value = "INVOKE", target = StarterKitContract.DESCRIPTION_LOOKUP), require = 1, allow = 1)
    private Object wildcrest$description(HashMap<String, String> descriptions, Object kitName, Operation<Object> lookup) {
        // The chooser asks for the description only once it knows the server sent one for this kit.
        return StarterKitTexts.description((String) kitName, (String) lookup.call(descriptions, kitName), GameTexts.INSTANCE);
    }

    @ModifyExpressionValue(method = StarterKitContract.SETUP_BUTTONS,
            at = @At(value = "CONSTANT", args = "stringValue=" + StarterKitContract.BUTTON_TEXT), require = 1, allow = 1)
    private String wildcrest$button(String shown) {
        return StarterKitTexts.button(shown, GameTexts.INSTANCE);
    }
}

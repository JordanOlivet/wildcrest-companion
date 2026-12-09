package io.lakio.wildcrest.companion.mixin;

import com.cobbletracker.common.tracker.SpawnRecord;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.lakio.wildcrest.companion.cobbletracker.CobbleTrackerContract;
import io.lakio.wildcrest.companion.cobbletracker.TranslatedAnnouncement;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * CobbleTracker writes its spawn announcements in the server's text only (ADR-003): each parse of a filled
 * template goes through {@link TranslatedAnnouncement}, which leaves a template without a token as it is and
 * turns one with a token into a message each player reads in their own language. All six calls must be
 * wrapped, or the game stops at launch: a partial patch would mix languages unseen.
 */
@Pseudo
@Mixin(targets = CobbleTrackerContract.ANNOUNCEMENTS, remap = false)
abstract class CobbleTrackerAnnouncementMixin {

    @WrapOperation(method = {CobbleTrackerContract.ANNOUNCE, CobbleTrackerContract.BUILD_CHAT},
            at = @At(value = "INVOKE", target = CobbleTrackerContract.PARSE_ANY),
            require = CobbleTrackerContract.PARSE_CALLS, allow = CobbleTrackerContract.PARSE_CALLS)
    private static MutableComponent wildcrest$translated(String template, Operation<MutableComponent> parse,
                                                         @Local(argsOnly = true) SpawnRecord spawn) {
        return TranslatedAnnouncement.parse(template, filled -> parse.call(filled),
                spawn.speciesId(), spawn.species(), spawn.biome());
    }
}

package io.lakio.wildcrest.companion.mixin;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.lakio.wildcrest.companion.cobbletracker.CobbleTrackerContract;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

/**
 * The launch check looks for the mixin's handler by name in the patched class: the handler must keep the
 * name {@link CobbleTrackerContract#HANDLER} gives. Read from the compiled class, which is never loaded here.
 */
class MixinMatchesContractTest {

    @Test
    void theHandlerHasTheNameTheLaunchCheckLooksFor() throws IOException {
        ClassNode mixin = new ClassNode();
        try (InputStream bytes = MixinMatchesContractTest.class.getResourceAsStream("CobbleTrackerAnnouncementMixin.class")) {
            assertTrue(bytes != null, "the compiled mixin class");
            new ClassReader(bytes).accept(mixin, ClassReader.SKIP_CODE);
        }
        assertTrue(mixin.methods.stream().anyMatch(method -> method.name.equals(CobbleTrackerContract.HANDLER)),
                "a method named " + CobbleTrackerContract.HANDLER);
    }
}

package io.lakio.wildcrest.companion.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Holds what {@link ClientLanguageMixin} relies on against the game the build compiles with (ADR-004): one
 * {@code loadFrom}, which takes the resource manager and the languages, and freezes its table of texts once.
 * A game version that changes it fails here, at build time, before the mixin fails at launch.
 */
class ClientLanguageShapeTest {

    @Test
    void theLoaderFreezesItsTableOnce() throws IOException {
        ClassNode language = new ClassNode();
        try (InputStream bytes = ClientLanguageShapeTest.class.getResourceAsStream("/net/minecraft/client/resources/language/ClientLanguage.class")) {
            assertTrue(bytes != null, "the game's ClientLanguage class");
            new ClassReader(bytes).accept(language, 0);
        }
        List<MethodNode> loaders = language.methods.stream().filter(method -> method.name.equals("loadFrom")).toList();
        assertEquals(1, loaders.size(), "loadFrom is one method, as the mixin names it without a descriptor");
        assertEquals("(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/List;Z)Lnet/minecraft/client/resources/language/ClientLanguage;",
                loaders.get(0).desc, "one resource manager and one list, for @Local(argsOnly = true)");
        assertTrue((loaders.get(0).access & Opcodes.ACC_STATIC) != 0, "loadFrom is static, as the mixin's handler is");
        int frozen = 0;
        for (AbstractInsnNode instruction : loaders.get(0).instructions) {
            if (instruction instanceof MethodInsnNode call && call.owner.equals("com/google/common/collect/ImmutableMap")
                    && call.name.equals("copyOf") && call.desc.equals("(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;")) {
                frozen++;
            }
        }
        assertEquals(1, frozen, "ImmutableMap.copyOf calls in loadFrom");
    }
}

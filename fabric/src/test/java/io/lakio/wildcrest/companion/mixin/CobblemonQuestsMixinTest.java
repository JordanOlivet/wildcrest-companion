package io.lakio.wildcrest.companion.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract;
import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract.Site;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * The patch of Cobblemon Quests as compiled (ADR-009): each redirect gives the new name of the state its target
 * reads, and the mixins replace every read the contract counts. Read from the compiled classes, never loaded here.
 */
class CobblemonQuestsMixinTest {

    private static final Map<String, String> MIXIN_OF_TARGET = Map.of(
            CobblemonQuestsContract.EVENT_HANDLER, "CobblemonQuestsDexEventMixin",
            CobblemonQuestsContract.TASK, "CobblemonQuestsTaskMixin");

    @Test
    void eachRedirectGivesTheNewNameOfTheStateItReplaces() throws IOException {
        for (Site site : CobblemonQuestsContract.SITES) {
            for (Redirect redirect : redirects(MIXIN_OF_TARGET.get(site.owner()))) {
                String oldName = redirect.target().substring(redirect.target().indexOf(';') + 1, redirect.target().indexOf(':'));
                assertEquals(CobblemonQuestsContract.RENAMED.get(oldName), redirect.gives(), redirect.handler());
            }
        }
    }

    @Test
    void theRedirectsReplaceEveryReadTheContractCounts() throws IOException {
        for (Site site : CobblemonQuestsContract.SITES) {
            Map<String, Integer> replaced = new HashMap<>();
            for (Redirect redirect : redirects(MIXIN_OF_TARGET.get(site.owner()))) {
                assertEquals(site.method(), redirect.method(), redirect.handler());
                String oldName = redirect.target().substring(redirect.target().indexOf(';') + 1, redirect.target().indexOf(':'));
                assertEquals(redirect.require(), redirect.allow(), redirect.handler() + ": require and allow");
                replaced.merge(oldName, redirect.require(), Integer::sum);
            }
            assertEquals(site.reads(), replaced, site.owner());
        }
    }

    @Test
    void eachRedirectReplacesAStaticReadInAnUnmappedInstanceMethod() throws IOException {
        // The targets are instance methods of a mod's own classes: the handler is an instance method, and the
        // descriptors are the jar's own, which remapping would rewrite: the class-wide remap = false covers each redirect.
        for (Site site : CobblemonQuestsContract.SITES) {
            String mixinName = MIXIN_OF_TARGET.get(site.owner());
            assertEquals(Boolean.FALSE, annotationValue(mixinClass(mixinName).invisibleAnnotations, "remap"), mixinName + " @Mixin remap");
            for (Redirect redirect : redirects(mixinName)) {
                assertEquals(Opcodes.GETSTATIC, redirect.opcode(), redirect.handler());
                assertEquals(0, redirect.access() & Opcodes.ACC_STATIC, redirect.handler() + " is an instance method");
            }
        }
    }

    private record Redirect(String handler, String method, String target, int require, int allow, String gives,
            int opcode, Boolean remap, int access) {
    }

    private static ClassNode mixinClass(String mixinName) throws IOException {
        ClassNode mixin = new ClassNode();
        try (InputStream bytes = CobblemonQuestsMixinTest.class.getResourceAsStream(mixinName + ".class")) {
            assertTrue(bytes != null, "the compiled mixin " + mixinName);
            new ClassReader(bytes).accept(mixin, 0);
        }
        return mixin;
    }

    /** A value of the first annotation that holds the key, among a class's annotations of the given kind. */
    private static Object annotationValue(List<AnnotationNode> annotations, String key) {
        for (AnnotationNode annotation : annotations == null ? List.<AnnotationNode>of() : annotations) {
            for (int index = 0; annotation.values != null && index < annotation.values.size(); index += 2) {
                if (annotation.values.get(index).equals(key)) {
                    return annotation.values.get(index + 1);
                }
            }
        }
        return null;
    }

    private static List<Redirect> redirects(String mixinName) throws IOException {
        ClassNode mixin = mixinClass(mixinName);
        return mixin.methods.stream().filter(method -> annotation(method) != null).map(method -> {
            AnnotationNode redirect = annotation(method);
            String target = null;
            int require = -1;
            int allow = -1;
            String selector = null;
            Boolean remap = null;
            int opcode = -1;
            for (int index = 0; index < redirect.values.size(); index += 2) {
                Object value = redirect.values.get(index + 1);
                switch ((String) redirect.values.get(index)) {
                    case "method" -> selector = ((List<?>) value).get(0).toString();
                    case "require" -> require = (Integer) value;
                    case "allow" -> allow = (Integer) value;
                    case "at" -> {
                        target = atTarget((AnnotationNode) value);
                        Object atOpcode = annotationValue(List.of((AnnotationNode) value), "opcode");
                        opcode = atOpcode == null ? -1 : (Integer) atOpcode;
                    }
                    case "remap" -> remap = (Boolean) value;
                    default -> {
                    }
                }
            }
            return new Redirect(method.name, selector, target, require, allow, stateRead(method), opcode, remap, method.access);
        }).toList();
    }

    private static AnnotationNode annotation(MethodNode method) {
        if (method.visibleAnnotations == null) {
            return null;
        }
        String descriptor = Type.getDescriptor(org.spongepowered.asm.mixin.injection.Redirect.class);
        return method.visibleAnnotations.stream().filter(annotation -> annotation.desc.equals(descriptor)).findFirst().orElse(null);
    }

    private static String atTarget(AnnotationNode at) {
        for (int index = 0; index < at.values.size(); index += 2) {
            if (at.values.get(index).equals("target")) {
                return (String) at.values.get(index + 1);
            }
        }
        return null;
    }

    /** The one state the handler reads and returns. */
    private static String stateRead(MethodNode handler) {
        String read = null;
        for (AbstractInsnNode instruction : handler.instructions) {
            if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC
                    && field.owner.equals(CobblemonQuestsContract.PROGRESS)) {
                assertEquals(null, read, handler.name + " reads one state");
                read = field.name;
            }
        }
        return read;
    }
}

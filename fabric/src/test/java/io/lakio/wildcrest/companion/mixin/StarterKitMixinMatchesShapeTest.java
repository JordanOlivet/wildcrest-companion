package io.lakio.wildcrest.companion.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.lakio.wildcrest.companion.starterkit.StarterKitContract;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * The plugin applies the mixin only where {@code ChooserShape} finds each place once (ADR-006): the mixin's
 * injectors must aim at those same places, or a chooser the check accepts could still fail a required injection
 * and stop the game. Read from the compiled mixin's annotations, which Mixin keeps in the class file.
 */
class StarterKitMixinMatchesShapeTest {

    @Test
    void eachInjectorAimsAtAPlaceTheShapeCheckCounts() throws IOException {
        ClassNode mixin = new ClassNode();
        try (InputStream bytes = StarterKitMixinMatchesShapeTest.class.getResourceAsStream("StarterKitChooserMixin.class")) {
            assertTrue(bytes != null, "the compiled mixin class");
            new ClassReader(bytes).accept(mixin, ClassReader.SKIP_CODE);
        }
        Map<String, String> aims = new TreeMap<>();
        for (MethodNode handler : mixin.methods) {
            List<AnnotationNode> annotations = new ArrayList<>();
            // Mixin's and MixinExtras' injectors are kept at run time, so they are among the visible ones.
            for (List<AnnotationNode> kept : List.of(nullToEmpty(handler.visibleAnnotations), nullToEmpty(handler.invisibleAnnotations))) {
                annotations.addAll(kept);
            }
            for (AnnotationNode injector : annotations) {
                Map<String, Object> values = values(injector);
                if (!values.containsKey("at")) {
                    continue;
                }
                assertEquals(1, values.get("require"), handler.name + " is required once");
                assertEquals(1, values.get("allow"), handler.name + " applies once");
                // MixinExtras' injectors take an array of points, Mixin's one point.
                List<?> points = values.get("at") instanceof List<?> list ? list : List.of(values.get("at"));
                assertEquals(1, points.size(), handler.name + " aims at one point");
                aims.put(handler.name, values.get("method") + " " + describe(values((AnnotationNode) points.get(0))));
            }
        }
        assertEquals(Map.of(
                "wildcrest$chooseText", List.of(StarterKitContract.RENDER_LABELS) + " FIELD " + StarterKitContract.CHOOSE_TEXT + " opcode " + Opcodes.GETSTATIC,
                "wildcrest$kitName", List.of(StarterKitContract.RENDER_LABELS) + " INVOKE " + StarterKitContract.FORMAT_KIT_NAME,
                "wildcrest$description", List.of(StarterKitContract.RENDER_LABELS) + " INVOKE " + StarterKitContract.DESCRIPTION_LOOKUP,
                "wildcrest$button", List.of(StarterKitContract.SETUP_BUTTONS) + " CONSTANT [stringValue=" + StarterKitContract.BUTTON_TEXT + "]"),
                aims);
    }

    private static List<AnnotationNode> nullToEmpty(List<AnnotationNode> annotations) {
        return annotations == null ? List.of() : annotations;
    }

    private static String describe(Map<String, Object> at) {
        StringBuilder text = new StringBuilder(String.valueOf(at.get("value")));
        if (at.containsKey("target")) {
            text.append(' ').append(at.get("target"));
        }
        if (at.containsKey("args")) {
            text.append(' ').append(at.get("args"));
        }
        if (at.containsKey("opcode")) {
            text.append(" opcode ").append(at.get("opcode"));
        }
        return text.toString();
    }

    private static Map<String, Object> values(AnnotationNode annotation) {
        Map<String, Object> values = new TreeMap<>();
        List<Object> pairs = annotation.values == null ? List.of() : annotation.values;
        for (int index = 0; index + 1 < pairs.size(); index += 2) {
            Object value = pairs.get(index + 1);
            values.put((String) pairs.get(index), value instanceof List<?> list ? new ArrayList<>(list) : value);
        }
        return values;
    }
}

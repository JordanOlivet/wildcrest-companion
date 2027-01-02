package io.lakio.wildcrest.companion.legendarytexts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

/**
 * Holds the classes the mixins of Legendary Monuments' texts name, and {@link LegendaryTextsContract}, against the jars of
 * a modpack's mods folder, named by {@code WILDCREST_MODS_DIR} (ADR-016). Skipped without it: CI has no such jar.
 */
class LegendaryTextsJarTest {

    private static final String ROOT = "com/jorgaomc/legendarymonuments/";

    /** Left in English on purpose: the settings screen and the commands, for a server's owner; the mod's own mixins, which no mixin can reach. */
    private static final List<String> LEFT_OUT = List.of(ROOT + "client/screen/", ROOT + "commands/", ROOT + "mixin/");

    @Test
    void everyClassThatWritesEnglishIsPatchedOrLeftOutOnPurpose() throws IOException {
        assertEquals(callers(LegendaryTextsContract.LITERAL), targets("LegendaryLiteralsMixin", "LegendaryClientLiteralsMixin"));
    }

    @Test
    void everyScreenThatDrawsEnglishIsPatched() throws IOException {
        assertEquals(callers(LegendaryTextsContract.DRAW), targets("LegendaryDrawnTextsMixin"));
        for (String other : List.of(LegendaryTextsContract.DRAW_CENTERED, LegendaryTextsContract.WIDTH, LegendaryTextsContract.CUT_TO_WIDTH)) {
            Set<String> callers = callers(other);
            assertTrue(!callers.isEmpty() && targets("LegendaryDrawnTextsMixin").containsAll(callers), other + " in " + callers);
        }
    }

    @Test
    void everyPatchedClassHoldsWhatItsMixinChanges() throws IOException {
        try (ZipFile jar = jar("legendarymonuments-*.jar")) {
            for (Map.Entry<String, List<String>> mixin : LegendaryTextsMixinPlugin.CALLS.entrySet()) {
                for (String target : targets(mixin.getKey())) {
                    assertTrue(LegendaryTextsShape.callsOneOf(read(jar, target), mixin.getValue()), mixin.getKey() + " on " + target);
                }
            }
        }
    }

    @Test
    void thePacksCobblemonFits() throws IOException {
        try (ZipFile jar = jar("Cobblemon-fabric-*.jar")) {
            assertTrue(LegendaryTextsShape.hasMethod(read(jar, LegendaryTextsContract.DIALOGUE_TEXT), LegendaryTextsContract.DIALOGUE_LINE));
        }
    }

    private static Set<String> callers(String call) throws IOException {
        Set<String> callers = new TreeSet<>();
        try (ZipFile jar = jar("legendarymonuments-*.jar")) {
            for (ZipEntry entry : jar.stream().toList()) {
                String path = entry.getName();
                if (path.startsWith(ROOT) && path.endsWith(".class") && LEFT_OUT.stream().noneMatch(path::startsWith)) {
                    String name = path.substring(0, path.length() - ".class".length()).replace('/', '.');
                    if (LegendaryTextsShape.callsOneOf(read(jar, name), List.of(call))) {
                        callers.add(name);
                    }
                }
            }
        }
        return callers;
    }

    private static Set<String> targets(String... mixins) throws IOException {
        Set<String> targets = new TreeSet<>();
        for (String mixin : mixins) {
            ClassNode node = new ClassNode();
            try (InputStream bytes = LegendaryTextsJarTest.class.getResourceAsStream("/io/lakio/wildcrest/companion/mixin/" + mixin + ".class")) {
                new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
            }
            for (AnnotationNode annotation : node.invisibleAnnotations) {
                int at = annotation.values == null ? -1 : annotation.values.indexOf("targets");
                if (at >= 0) {
                    ((List<?>) annotation.values.get(at + 1)).forEach(target -> targets.add((String) target));
                }
            }
        }
        return targets;
    }

    private static ClassNode read(ZipFile jar, String className) throws IOException {
        ZipEntry entry = jar.getEntry(className.replace('.', '/') + ".class");
        assertTrue(entry != null, className + " in " + jar.getName());
        ClassNode node = new ClassNode();
        try (InputStream bytes = jar.getInputStream(entry)) {
            new ClassReader(bytes).accept(node, 0);
        }
        return node;
    }

    private static ZipFile jar(String name) throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), name)) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), name + " in " + modsDirectory);
        return new ZipFile(found.get(0).toFile());
    }
}

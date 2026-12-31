package io.lakio.wildcrest.companion.endfreeze;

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
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Holds {@link EndFreezeContract} against the Better End and Cobbleloots jars of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-014). Skipped without it: CI has no such jars.
 */
class EndFreezeJarTest {

    private static final String STRUCTURES = "org/betterx/betterend/world/structures/";

    private static final String FEATURES = "org/betterx/betterend/world/features/";

    /** BCLib's shapes: a feature that keeps one in a static field sets it up again at each place. */
    private static final String SHAPES = "Lorg/betterx/bclib/sdf/";

    private static final List<String> COLLECTIONS = List.of("Ljava/util/Map;", "Ljava/util/HashMap;", "Ljava/util/List;",
            "Ljava/util/ArrayList;", "Ljava/util/Set;", "Ljava/util/HashSet;");

    @Test
    void thePacksBetterEndFits() throws IOException {
        try (ZipFile jar = jar("better-end-*.jar")) {
            for (String feature : EndFreezeContract.UNGUARDED_FEATURES) {
                assertEquals(List.of(), EndFreezeShape.featureMisfits(read(jar, feature.replace('.', '/'))), feature);
            }
            for (String piece : EndFreezeContract.PIECES_WITH_HEIGHTS) {
                assertEquals(List.of(), EndFreezeShape.pieceMisfits(read(jar, piece.replace('.', '/'))), piece);
            }
        }
    }

    /** What the shape check does not see: a feature that keeps state between calls, in a field or in a shared shape, and that neither Better End nor the patch guards. */
    @Test
    void everyBetterEndFeatureThatKeepsStateIsGuarded() throws IOException {
        Map<String, ClassNode> features = new TreeMap<>();
        try (ZipFile jar = jar("better-end-*.jar")) {
            for (ZipEntry entry : jar.stream().filter(file -> file.getName().startsWith(FEATURES) && file.getName().endsWith(".class")).toList()) {
                String name = entry.getName().substring(0, entry.getName().length() - ".class".length());
                features.put(name, read(jar, name));
            }
        }
        TreeSet<String> unguarded = new TreeSet<>();
        TreeSet<String> keepers = new TreeSet<>();
        for (ClassNode feature : features.values()) {
            ClassNode placer = placer(features, feature);
            if (placer != null && (writesAField(feature) || keepsAShape(feature))) {
                keepers.add(feature.name.substring(FEATURES.length()));
                boolean patched = EndFreezeContract.UNGUARDED_FEATURES.contains(placer.name.replace('/', '.'));
                if (!patched && EndFreezeShape.featureMisfits(placer).isEmpty()) {
                    unguarded.add(feature.name.substring(FEATURES.length()));
                }
            }
        }
        assertTrue(keepers.containsAll(List.of("WallPlantFeature", "terrain/OreLayerFeature")), "the search sees a field and a shape; found " + keepers);
        // Nothing to guard: the ship keeps the one structure it reads, the caves count the errors they log.
        assertEquals(new TreeSet<>(List.of("CrashedShipFeature", "terrain/caves/EndCaveFeatures", "terrain/caves/TunelCaveFeature")), unguarded);
    }

    /** One structure piece is placed by the threads of all the chunks it spans: a collection it keeps may be filled by several at once. */
    @Test
    void everyBetterEndStructureThatKeepsACollectionIsPatched() throws IOException {
        TreeSet<String> keepers = new TreeSet<>();
        try (ZipFile jar = jar("better-end-*.jar")) {
            for (ZipEntry entry : jar.stream().filter(file -> file.getName().startsWith(STRUCTURES) && file.getName().endsWith(".class")).toList()) {
                ClassNode structure = read(jar, entry.getName().substring(0, entry.getName().length() - ".class".length()));
                if (structure.fields.stream().anyMatch(field -> COLLECTIONS.contains(field.desc))) {
                    keepers.add(structure.name.replace('/', '.'));
                }
            }
        }
        assertEquals(new TreeSet<>(EndFreezeContract.PIECES_WITH_HEIGHTS), keepers);
    }

    @Test
    void thePacksCobblelootsFits() throws IOException {
        try (ZipFile jar = jar("cobbleloots-fabric-*.jar")) {
            assertEquals(List.of(), EndFreezeShape.filterMisfits(read(jar, EndFreezeContract.FILTERS.replace('.', '/'))));
        }
    }

    /** The class whose {@code place} a feature runs, itself or the nearest of its bases in the same mod. */
    private static ClassNode placer(Map<String, ClassNode> features, ClassNode feature) {
        for (ClassNode owner = feature; owner != null; owner = features.get(owner.superName)) {
            if (!EndFreezeShape.featureMisfits(owner).contains("no method " + EndFreezeContract.PLACE)) {
                return owner;
            }
        }
        return null;
    }

    private static boolean keepsAShape(ClassNode owner) {
        return owner.fields.stream().anyMatch(field -> (field.access & Opcodes.ACC_STATIC) != 0 && field.desc.startsWith(SHAPES));
    }

    private static boolean writesAField(ClassNode owner) {
        for (MethodNode method : owner.methods) {
            if (method.name.startsWith("<")) {
                continue;
            }
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof FieldInsnNode field && field.owner.equals(owner.name)
                        && (field.getOpcode() == Opcodes.PUTFIELD || field.getOpcode() == Opcodes.PUTSTATIC)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static ZipFile jar(String pattern) throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), pattern)) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one " + pattern + " in " + modsDirectory + ": " + found);
        return new ZipFile(found.get(0).toFile());
    }

    private static ClassNode read(ZipFile jar, String internalName) throws IOException {
        ZipEntry entry = jar.getEntry(internalName + ".class");
        assertTrue(entry != null, internalName + " in " + jar.getName());
        ClassNode node = new ClassNode();
        try (InputStream bytes = jar.getInputStream(entry)) {
            new ClassReader(bytes).accept(node, 0);
        }
        return node;
    }
}

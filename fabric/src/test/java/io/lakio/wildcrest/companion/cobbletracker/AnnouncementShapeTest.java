package io.lakio.wildcrest.companion.cobbletracker;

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
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Holds {@link CobbleTrackerContract} against the CobbleTracker jar of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-003). Skipped without it: CI has no CobbleTracker jar.
 */
class AnnouncementShapeTest {

    @Test
    void theContractFitsTheModsJar() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        try (ZipFile jar = new ZipFile(cobbleTrackerJar(Path.of(modsDirectory)).toFile())) {
            ClassNode announcements = read(jar, CobbleTrackerContract.ANNOUNCEMENTS.replace('.', '/'));
            int calls = 0;
            for (String method : List.of(CobbleTrackerContract.ANNOUNCE, CobbleTrackerContract.BUILD_CHAT)) {
                MethodNode code = method(announcements, method);
                long records = List.of(Type.getArgumentTypes(code.desc)).stream()
                        .filter(type -> type.getInternalName().equals(CobbleTrackerContract.SPAWN_RECORD)).count();
                assertEquals(1, records, method + " takes one spawn record, for @Local(argsOnly = true)");
                calls += parseCalls(code);
            }
            assertEquals(CobbleTrackerContract.PARSE_CALLS, calls);

            ClassNode record = read(jar, CobbleTrackerContract.SPAWN_RECORD);
            for (String accessor : List.of("species", "speciesId", "biome")) {
                assertTrue(record.methods.stream().anyMatch(candidate -> candidate.name.equals(accessor)
                        && candidate.desc.equals("()Ljava/lang/String;")), "SpawnRecord." + accessor + "()");
            }
        }
    }

    private static int parseCalls(MethodNode code) {
        String owner = CobbleTrackerContract.PARSE_ANY.substring(1, CobbleTrackerContract.PARSE_ANY.indexOf(';'));
        String rest = CobbleTrackerContract.PARSE_ANY.substring(owner.length() + 2);
        String name = rest.substring(0, rest.indexOf('('));
        String descriptor = rest.substring(name.length());
        int calls = 0;
        for (AbstractInsnNode instruction : code.instructions) {
            if (instruction instanceof MethodInsnNode call && call.owner.equals(owner) && call.name.equals(name)
                    && call.desc.equals(descriptor)) {
                calls++;
            }
        }
        return calls;
    }

    private static Path cobbleTrackerJar(Path modsDirectory) throws IOException {
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(modsDirectory, "cobbletracker-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one CobbleTracker jar in " + modsDirectory + ": " + found);
        return found.get(0);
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

    private static MethodNode method(ClassNode owner, String name) {
        List<MethodNode> matches = owner.methods.stream().filter(candidate -> candidate.name.equals(name)).toList();
        assertEquals(1, matches.size(), name + " is one method, as the mixin names it without a descriptor");
        return matches.get(0);
    }
}

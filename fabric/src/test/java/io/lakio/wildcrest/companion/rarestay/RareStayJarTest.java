package io.lakio.wildcrest.companion.rarestay;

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
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

/**
 * Holds {@link RareStayContract} and the labels of {@link RareStay} against the Cobblemon jar of a modpack's mods
 * folder, named by {@code WILDCREST_MODS_DIR} (ADR-015). Skipped without it: CI has no such jar.
 */
class RareStayJarTest {

    private static final String LABELS = "com.cobblemon.mod.common.api.pokemon.labels.CobblemonPokemonLabels";

    @Test
    void thePacksCobblemonFits() throws IOException {
        try (ZipFile jar = cobblemon()) {
            assertEquals(List.of(), RareStayShape.misfits(read(jar, RareStayContract.DESPAWNER),
                    read(jar, RareStayContract.POKEMON_ENTITY), read(jar, RareStayContract.POKEMON)));
        }
    }

    @Test
    void cobblemonHasTheLabels() throws IOException {
        try (ZipFile jar = cobblemon()) {
            Set<Object> labels = read(jar, LABELS).fields.stream().map(field -> field.value).collect(Collectors.toSet());
            assertTrue(labels.containsAll(RareStay.LABELS), RareStay.LABELS + " among " + labels);
        }
    }

    private static ZipFile cobblemon() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "Cobblemon-fabric-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Cobblemon jar in " + modsDirectory + ": " + found);
        return new ZipFile(found.get(0).toFile());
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
}

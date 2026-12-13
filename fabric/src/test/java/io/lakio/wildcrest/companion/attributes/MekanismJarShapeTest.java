package io.lakio.wildcrest.companion.attributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

/**
 * Holds {@link MekanismShape} against the Mekanism Fabricated jar of a modpack's mods folder, named by
 * {@code WILDCREST_MODS_DIR} (ADR-007). Skipped without it: CI has no Mekanism jar.
 */
class MekanismJarShapeTest {

    @Test
    void theMixinOfThePacksMekanismFits() throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), "MekanismFabricated-Core-*.jar")) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one Mekanism Fabricated jar in " + modsDirectory + ": " + found);
        try (ZipFile jar = new ZipFile(found.get(0).toFile())) {
            ZipEntry mixinEntry = jar.getEntry(MekanismContract.MIXIN_CLASS + ".class");
            ZipEntry configEntry = jar.getEntry(MekanismContract.MIXIN_CONFIG);
            assertTrue(mixinEntry != null && configEntry != null, MekanismContract.MIXIN_CLASS + " and its configuration in " + jar.getName());
            ClassNode mixin = new ClassNode();
            try (InputStream bytes = jar.getInputStream(mixinEntry)) {
                new ClassReader(bytes).accept(mixin, 0);
            }
            String config;
            try (InputStream bytes = jar.getInputStream(configEntry)) {
                config = new String(bytes.readAllBytes(), StandardCharsets.UTF_8);
            }
            assertEquals(List.of(), MekanismShape.misfits(mixin, config));
        }
    }
}

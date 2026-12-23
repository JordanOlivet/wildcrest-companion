package io.lakio.wildcrest.companion.mountmodels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

/**
 * Holds {@link MountModelsContract} against the jars of a modpack's mods folder, named by {@code WILDCREST_MODS_DIR}
 * (ADR-010). Skipped without it: CI has none of them.
 */
class MountModelsJarTest {

    private static final String ASSETS = "assets/cobblemon/" + MountModelsContract.FOLDER;

    @Test
    void thePacksModelLoaderFits() throws IOException {
        try (ZipFile cobblemon = onlyJar("Cobblemon-fabric-*.jar")) {
            ClassNode loader = new ClassNode();
            try (InputStream bytes = cobblemon.getInputStream(cobblemon.getEntry(MountModelsContract.MODEL_LOADER.replace('.', '/') + ".class"))) {
                new ClassReader(bytes).accept(loader, 0);
            }
            assertEquals(List.of(), ModelLoaderShape.misfits(loader));
        }
    }

    @Test
    void everyFaultyModelTakesTheModsSeat() throws IOException {
        try (ZipFile mounts = onlyJar("cobblemon-journey-mounts-*.jar"); ZipFile cobblemon = onlyJar("Cobblemon-fabric-*.jar");
                ZipFile megaShowdown = onlyJar("mega_showdown-*.jar")) {
            Set<String> faulty = new TreeSet<>(MountModelsContract.MISNAMED);
            faulty.addAll(MountModelsContract.OUTDATED);
            assertEquals(56, faulty.size());
            for (String model : faulty) {
                String mount = read(mounts, model);
                String original = read(megaShowdown, model) != null ? read(megaShowdown, model) : read(cobblemon, model);
                assertTrue(mount != null && original != null, model + " is in the mod and below it");
                if (MountModelsContract.KEEPS_ITS_SEATS.contains(model)) {
                    assertTrue(seats(original) > 0, model + " has seats of its own");
                } else {
                    assertEquals(1, seats(SeatGraft.graft(original, mount)), model);
                }
            }
        }
    }

    @Test
    void theOutdatedModelsAreThoseDrawnOtherwiseToday() throws IOException {
        Set<String> outdated = new TreeSet<>();
        try (ZipFile mounts = onlyJar("cobblemon-journey-mounts-*.jar"); ZipFile cobblemon = onlyJar("Cobblemon-fabric-*.jar");
                ZipFile megaShowdown = onlyJar("mega_showdown-*.jar")) {
            for (ZipEntry entry : (Iterable<ZipEntry>) mounts.stream().map(ZipEntry.class::cast)::iterator) {
                if (entry.getName().startsWith(ASSETS) && entry.getName().endsWith(".geo.json")) {
                    String model = entry.getName().substring(ASSETS.length());
                    String original = read(megaShowdown, model) != null ? read(megaShowdown, model) : read(cobblemon, model);
                    if (original != null && !cubes(original).equals(cubes(read(mounts, model)))) {
                        outdated.add(model);
                    }
                }
            }
        }
        // The mod ships Lucario's texture with its model: the two fit each other.
        assertTrue(outdated.remove("0448_lucario/lucario.geo.json"), "Lucario's model is drawn otherwise today: " + outdated);
        assertEquals(new TreeSet<>(MountModelsContract.OUTDATED), outdated);
    }

    /** Each cube's size and place in the texture, sorted: what a texture is drawn for. */
    private static List<String> cubes(String model) {
        List<String> cubes = new ArrayList<>();
        for (JsonElement bone : SeatGraftTest.bones(model)) {
            JsonArray drawn = bone.getAsJsonObject().getAsJsonArray("cubes");
            for (JsonElement cube : drawn == null ? new JsonArray() : drawn) {
                cubes.add(cube.getAsJsonObject().get("size") + " " + cube.getAsJsonObject().get("uv"));
            }
        }
        Collections.sort(cubes);
        return cubes;
    }

    private static long seats(String model) {
        JsonArray bones = SeatGraftTest.bones(model);
        long seats = 0;
        for (JsonElement bone : bones) {
            JsonObject locators = bone.getAsJsonObject().getAsJsonObject("locators");
            seats += locators == null ? 0 : locators.keySet().stream().filter(name -> name.startsWith("seat_")).count();
        }
        return seats;
    }

    private static String read(ZipFile jar, String model) throws IOException {
        ZipEntry entry = jar.getEntry(ASSETS + model);
        if (entry == null) {
            return null;
        }
        try (InputStream bytes = jar.getInputStream(entry)) {
            return new String(bytes.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static ZipFile onlyJar(String pattern) throws IOException {
        String modsDirectory = System.getenv("WILDCREST_MODS_DIR");
        assumeTrue(modsDirectory != null && !modsDirectory.isBlank(), "WILDCREST_MODS_DIR is not set");
        List<Path> found = new ArrayList<>();
        try (DirectoryStream<Path> jars = Files.newDirectoryStream(Path.of(modsDirectory), pattern)) {
            jars.forEach(found::add);
        }
        assertEquals(1, found.size(), "one " + pattern + " in " + modsDirectory + ": " + found);
        return new ZipFile(found.get(0).toFile());
    }
}

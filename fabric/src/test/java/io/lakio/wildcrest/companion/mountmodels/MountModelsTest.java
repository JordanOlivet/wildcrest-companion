package io.lakio.wildcrest.companion.mountmodels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import io.lakio.wildcrest.companion.languagemix.FakeResources;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.junit.jupiter.api.Test;

/** Which model Cobblemon's loader gets, over resource packs held in memory. */
class MountModelsTest {

    private static final String PERSIAN = "cobblemon:bedrock/pokemon/models/0053_persian/persian_alolan.geo.json";
    private static final String SWAMPERT = "cobblemon:bedrock/pokemon/models/0260_swampert/swampert_mega.geo.json";
    private static final String HEALTHY = "cobblemon:bedrock/pokemon/models/0053_persian/persian.geo.json";
    private static final String SEAT = "{\"name\":\"seat\",\"parent\":\"body\",\"locators\":{\"seat_1\":[0,1,0]}}";
    private static final String ORIGINAL = SeatGraftTest.model("{\"name\":\"body\"}");
    private static final String MOUNT = SeatGraftTest.model("{\"name\":\"body\"}", SEAT);

    @Test
    void aFaultyModelBecomesTheOriginalWithTheSeat() throws IOException {
        FakeResources packs = new FakeResources().file("cobblemon", PERSIAN, ORIGINAL).file(MountModelsContract.MOD_ID, PERSIAN, MOUNT);
        Resource given = repaired(packs, PERSIAN);
        assertEquals("cobblemon", given.sourcePackId());
        assertEquals(SeatGraftTest.bones(MOUNT), SeatGraftTest.bones(read(given)));
        assertEquals(read(given), read(given), "a resource is read more than once");
    }

    @Test
    void theOriginalIsTheNextOneDownInTheStack() throws IOException {
        FakeResources packs = new FakeResources().file("cobblemon", PERSIAN, "{}").file("mega_showdown", PERSIAN, ORIGINAL)
                .file(MountModelsContract.MOD_ID, PERSIAN, MOUNT);
        assertEquals("mega_showdown", repaired(packs, PERSIAN).sourcePackId());
    }

    @Test
    void anOriginalWithSeatsOfItsOwnKeepsThem() throws IOException {
        FakeResources packs = new FakeResources().file("mega_showdown", SWAMPERT, ORIGINAL).file(MountModelsContract.MOD_ID, SWAMPERT, MOUNT);
        assertEquals(ORIGINAL, read(repaired(packs, SWAMPERT)));
    }

    @Test
    void aModelThatIsNotFaultyStaysTheMods() throws IOException {
        FakeResources packs = new FakeResources().file("cobblemon", HEALTHY, ORIGINAL).file(MountModelsContract.MOD_ID, HEALTHY, MOUNT);
        assertEquals(MountModelsContract.MOD_ID, repaired(packs, HEALTHY).sourcePackId());
    }

    @Test
    void aPackAboveTheModWins() throws IOException {
        FakeResources packs = new FakeResources().file("cobblemon", PERSIAN, ORIGINAL).file(MountModelsContract.MOD_ID, PERSIAN, MOUNT)
                .file("a player's pack", PERSIAN, "theirs");
        assertEquals("theirs", read(repaired(packs, PERSIAN)));
    }

    @Test
    void aModelThatReplacesNothingStays() throws IOException {
        FakeResources packs = new FakeResources().file(MountModelsContract.MOD_ID, SWAMPERT, MOUNT);
        assertEquals(MOUNT, read(repaired(packs, SWAMPERT)));
    }

    @Test
    void aSeatThatDoesNotFitLeavesTheOriginalAlone() throws IOException {
        String torso = SeatGraftTest.model("{\"name\":\"torso\"}");
        FakeResources packs = new FakeResources().file("cobblemon", PERSIAN, torso).file(MountModelsContract.MOD_ID, PERSIAN, MOUNT);
        assertEquals(torso, read(repaired(packs, PERSIAN)));
    }

    @Test
    void theOtherFilesAreGivenAsListed() {
        ResourceLocation other = ResourceLocation.parse("cobblemon:bedrock/npcs/models/trainer.geo.json");
        Resource listed = new FakeResources().file(MountModelsContract.MOD_ID, other.toString(), "{}").getResource(other).orElseThrow();
        Map<ResourceLocation, Resource> models = MountModels.repair(new FakeResources(), Map.of(other, listed));
        assertEquals(List.of(other), List.copyOf(models.keySet()));
        assertSame(listed, models.get(other));
    }

    private static Resource repaired(FakeResources packs, String model) {
        ResourceLocation location = ResourceLocation.parse(model);
        return MountModels.repair(packs, Map.of(location, packs.getResource(location).orElseThrow())).get(location);
    }

    private static String read(Resource resource) throws IOException {
        try (InputStream bytes = resource.open()) {
            return new String(bytes.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}

package io.lakio.wildcrest.companion.mountmodels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

/** The graft on small models written here: what the original keeps, and where the seat lands. */
class SeatGraftTest {

    private static final String SEAT = "{\"name\":\"locator_seat_1\",\"parent\":\"body\",\"pivot\":[0,17,1],\"locators\":{\"seat_1\":[0,17,1]}}";

    @Test
    void theOriginalKeepsItsBonesAndGetsTheSeat() {
        String original = model("{\"name\":\"persian\"}", "{\"name\":\"body\",\"parent\":\"persian\",\"locators\":{\"middle\":[0,1,2]}}");
        String mount = model("{\"name\":\"persian_alolan\"}", "{\"name\":\"body\",\"parent\":\"persian_alolan\"}", SEAT);
        assertEquals(bones(model("{\"name\":\"persian\"}", "{\"name\":\"body\",\"parent\":\"persian\",\"locators\":{\"middle\":[0,1,2]}}", SEAT)),
                bones(SeatGraft.graft(original, mount)));
    }

    @Test
    void theMountsSeatTakesThePlaceOfTheOriginals() {
        String original = model("{\"name\":\"body\"}",
                "{\"name\":\"locator_seat_1\",\"parent\":\"body\",\"locators\":{\"seat_1\":[9,9,9],\"seat_2\":[8,8,8],\"root\":[0,0,0]}}");
        JsonArray bones = bones(SeatGraft.graft(original, model("{\"name\":\"body\"}", SEAT)));
        assertEquals("{\"root\":[0,0,0]}", bones.get(1).getAsJsonObject().get("locators").toString());
        // A second bone of the same name would take the first one's place in the game's model.
        assertEquals("locator_seat_1_mount", bones.get(2).getAsJsonObject().get("name").getAsString());
        assertEquals("{\"seat_1\":[0,17,1]}", bones.get(2).getAsJsonObject().get("locators").toString());
        assertEquals(3, bones.size());
    }

    @Test
    void aSeatWrittenTwiceIsPlacedOnce() {
        assertEquals(2, bones(SeatGraft.graft(model("{\"name\":\"body\"}"), model("{\"name\":\"body\"}", SEAT, SEAT))).size());
    }

    @Test
    void aSeatBoneBringsNeitherCubesNorOtherLocators() {
        String drawn = "{\"name\":\"saddle\",\"parent\":\"body\",\"cubes\":[{\"size\":[1,1,1]}],\"locators\":{\"seat_1\":[0,1,0],\"head\":[0,2,0]}}";
        JsonArray bones = bones(SeatGraft.graft(model("{\"name\":\"body\"}"), model("{\"name\":\"body\"}", drawn)));
        assertEquals("{\"name\":\"saddle\",\"parent\":\"body\",\"locators\":{\"seat_1\":[0,1,0]}}", bones.get(1).toString());
    }

    @Test
    void aSeatWithNoPlaceIsRefused() {
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> SeatGraft.graft(model("{\"name\":\"torso\"}"), model("{\"name\":\"body\"}", SEAT)));
        assertTrue(refused.getMessage().contains("no bone \"body\""), refused.getMessage());
    }

    @Test
    void aFileThatIsNoModelIsRefused() {
        String fine = model("{\"name\":\"body\"}", SEAT);
        for (String broken : new String[] {"", "[]", "{}", "{\"minecraft:geometry\":[]}", "{\"minecraft:geometry\":[{}]}", "{\"minecraft"}) {
            assertThrows(IllegalArgumentException.class, () -> SeatGraft.graft(broken, fine), broken);
            assertThrows(IllegalArgumentException.class, () -> SeatGraft.graft(fine, broken), broken);
        }
        assertThrows(IllegalArgumentException.class, () -> SeatGraft.graft(fine, model("{\"name\":\"body\"}")));
    }

    @Test
    void aMalformedBoneIsRefused() {
        String fine = model("{\"name\":\"body\"}", SEAT);
        for (String bone : new String[] {"5", "{}", "{\"name\":null}", "{\"name\":{}}", "{\"name\":\"tail\",\"locators\":null}", "{\"name\":\"tail\",\"locators\":[]}"}) {
            assertThrows(IllegalArgumentException.class, () -> SeatGraft.graft(model("{\"name\":\"body\"}", bone), fine), bone);
        }
    }

    static String model(String... bones) {
        return "{\"format_version\":\"1.12.0\",\"minecraft:geometry\":[{\"bones\":[" + String.join(",", bones) + "]}]}";
    }

    static JsonArray bones(String model) {
        return JsonParser.parseString(model).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject()
                .getAsJsonArray("bones");
    }
}

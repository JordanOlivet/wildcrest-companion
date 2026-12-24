package io.lakio.wildcrest.companion.mountmodels;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Puts the seats of one Bedrock model on another: plain JSON in, plain JSON out (ADR-010). */
final class SeatGraft {

    private static final String SEAT_PREFIX = "seat_";

    private SeatGraft() {
    }

    /**
     * The original model with the mount model's seats in place of its own.
     *
     * @throws IllegalArgumentException when either file is no Bedrock model, or a seat has no place on the original
     */
    static String graft(String original, String mount) {
        try {
            return grafted(original, mount);
        } catch (IllegalStateException | NullPointerException | ClassCastException | UnsupportedOperationException malformed) {
            // Gson's answers to a bone, a name or a list of locators of another kind than the format's.
            throw new IllegalArgumentException("a bone is malformed", malformed);
        }
    }

    private static String grafted(String original, String mount) {
        JsonObject model = parse(original, "the original");
        JsonArray bones = bones(model, "the original");
        List<JsonObject> seats = seatBones(bones(parse(mount, "the mount model"), "the mount model"));
        if (seats.isEmpty()) {
            throw new IllegalArgumentException("the mount model has no seat");
        }
        Set<String> names = new HashSet<>();
        for (JsonElement bone : bones) {
            removeSeats(bone.getAsJsonObject());
            names.add(name(bone.getAsJsonObject()));
        }
        Set<String> placed = new HashSet<>();
        for (JsonObject seat : seats) {
            String parent = seat.has("parent") ? seat.get("parent").getAsString() : "";
            if (!names.contains(parent)) {
                throw new IllegalArgumentException("the original has no bone \"" + parent + "\" for the seat " + name(seat));
            }
            // A mount model can hold the same seat bone twice: the first one counts.
            if (!placed.add(name(seat))) {
                continue;
            }
            if (names.contains(name(seat))) {
                // The original's own seat bone, emptied above: the seat goes under a name of its own.
                seat.addProperty("name", name(seat) + "_mount");
            }
            bones.add(seat);
        }
        return model.toString();
    }

    private static JsonObject parse(String json, String which) {
        try {
            return JsonParser.parseString(json).getAsJsonObject();
        } catch (RuntimeException unreadable) {
            throw new IllegalArgumentException(which + " is not a JSON object", unreadable);
        }
    }

    private static JsonArray bones(JsonObject model, String which) {
        try {
            JsonArray bones = model.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            if (bones != null) {
                return bones;
            }
        } catch (RuntimeException shapeless) {
            throw new IllegalArgumentException(which + " is not a Bedrock model", shapeless);
        }
        throw new IllegalArgumentException(which + " has no bones");
    }

    /** Copies of the bones that hold a seat, with their seats and nothing else a bone can draw. */
    private static List<JsonObject> seatBones(JsonArray bones) {
        List<JsonObject> seats = new ArrayList<>();
        for (JsonElement element : bones) {
            JsonObject bone = element.getAsJsonObject().deepCopy();
            if (bone.has("locators") && bone.getAsJsonObject("locators").keySet().stream().anyMatch(SeatGraft::isSeat)) {
                bone.getAsJsonObject("locators").keySet().removeIf(locator -> !isSeat(locator));
                bone.remove("cubes");
                seats.add(bone);
            }
        }
        return seats;
    }

    private static void removeSeats(JsonObject bone) {
        if (bone.has("locators")) {
            bone.getAsJsonObject("locators").keySet().removeIf(SeatGraft::isSeat);
        }
    }

    private static boolean isSeat(String locator) {
        return locator.startsWith(SEAT_PREFIX);
    }

    private static String name(JsonObject bone) {
        return bone.get("name").getAsString();
    }
}

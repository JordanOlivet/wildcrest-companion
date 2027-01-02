package io.lakio.wildcrest.companion.witcheryfaults;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape checks of the patches of Witchery's faults, on classes built here. */
class WitcheryFaultsShapeTest {

    private static final int INSTANCE = Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL;

    @Test
    void witcherysShapeFitsEveryMixin() throws Exception {
        for (String mixin : listedMixins()) {
            assertEquals(List.of(), WitcheryFaultsShape.misfits(mixin, witchery()::get), mixin);
        }
    }

    /** A mixin the check does not know would throw at launch, and stop the game. */
    @Test
    void everyListedMixinIsCheckedAgainstSomething() throws Exception {
        for (String mixin : listedMixins()) {
            assertFalse(WitcheryFaultsShape.misfits(mixin, name -> named(name)).isEmpty(), mixin + " on empty classes");
        }
        assertThrows(IllegalArgumentException.class, () -> WitcheryFaultsShape.misfits("AnotherMixin", witchery()::get));
    }

    @Test
    void aMandrakeThatReadsTheTimeOnceDoesNotFit() throws Exception {
        Map<String, ClassNode> classes = witchery();
        classes.put(WitcheryFaultsContract.MANDRAKE, type(WitcheryFaultsContract.MANDRAKE,
                method(0, WitcheryFaultsContract.RANDOM_TICK, WitcheryFaultsContract.GET_DAY_TIME)));
        assertEquals(1, WitcheryFaultsShape.misfits(WitcheryFaultsShape.MANDRAKE_MIXIN, classes::get).size());
    }

    @Test
    void withoutTheKeyThatGetsTheRiderOffTheBroomStaysAsItShips() throws Exception {
        Map<String, ClassNode> classes = witchery();
        classes.put(WitcheryFaultsContract.KEYS, withInstance(type(WitcheryFaultsContract.KEYS)));
        List<String> misfits = List.of("no method " + WitcheryFaultsContract.DISMOUNT_KEY + " on " + WitcheryFaultsContract.KEYS.replace('.', '/'));
        assertEquals(misfits, WitcheryFaultsShape.misfits(WitcheryFaultsShape.RIDER_MIXIN, classes::get));
        assertEquals(misfits, WitcheryFaultsShape.misfits(WitcheryFaultsShape.HINT_MIXIN, classes::get));
    }

    @Test
    void aRuleWithoutItsInstanceDoesNotFit() throws Exception {
        Map<String, ClassNode> classes = witchery();
        classes.get(WitcheryFaultsContract.RIDER_LOGIC).fields.clear();
        assertEquals(1, WitcheryFaultsShape.misfits(WitcheryFaultsShape.RIDER_MIXIN, classes::get).size());
    }

    /** Left in its slot with nothing to stop it, a poppet would call itself without end: the armor one's last save, the vampiric one's blow. */
    @Test
    void thePoppetsThreePatchesApplyTogetherOrNotAtAll() throws Exception {
        for (String changed : List.of(WitcheryFaultsContract.POPPETS, WitcheryFaultsContract.ACCESSORIES, WitcheryFaultsContract.VAMPIRIC_POPPET)) {
            Map<String, ClassNode> classes = witchery();
            classes.put(changed, type(changed));
            assertFalse(WitcheryFaultsShape.misfits(WitcheryFaultsShape.SAVE_MIXIN, classes::get).isEmpty(), changed);
            assertFalse(WitcheryFaultsShape.misfits(WitcheryFaultsShape.WORN_MIXIN, classes::get).isEmpty(), changed);
            assertFalse(WitcheryFaultsShape.misfits(WitcheryFaultsShape.VAMPIRIC_MIXIN, classes::get).isEmpty(), changed);
        }
    }

    /** The handlers are static or not as their targets are: Mixin stops the game on the other kind. */
    @Test
    void aMethodOfTheOtherKindDoesNotFit() throws Exception {
        Map<String, ClassNode> classes = witchery();
        for (ClassNode type : classes.values()) {
            type.methods.forEach(method -> method.access ^= Opcodes.ACC_STATIC);
        }
        for (String mixin : listedMixins()) {
            assertFalse(WitcheryFaultsShape.misfits(mixin, classes::get).isEmpty(), mixin);
        }
    }

    @Test
    void aMethodOurCodeCallsIsPublic() throws Exception {
        Map<String, ClassNode> classes = witchery();
        for (ClassNode type : classes.values()) {
            type.methods.forEach(method -> method.access &= ~Opcodes.ACC_PUBLIC);
        }
        assertEquals(2, WitcheryFaultsShape.misfits(WitcheryFaultsShape.RIDER_MIXIN, classes::get).size());
        assertEquals(1, WitcheryFaultsShape.misfits(WitcheryFaultsShape.LEVELS_MIXIN, classes::get).size());
    }

    /** A call made twice would be changed twice, one that is gone would stop the game. */
    @Test
    void anotherCountOfTheCallsChangedDoesNotFit() throws Exception {
        for (String calls : List.of("", "twice")) {
            Map<String, ClassNode> classes = witchery();
            for (String changed : List.of(WitcheryFaultsContract.ACCESSORIES, WitcheryFaultsContract.ARMOR_POPPET,
                    WitcheryFaultsContract.VAMPIRE_LEVELS)) {
                var instructions = classes.get(changed).methods.get(0).instructions;
                List<AbstractInsnNode> shipped = List.of(instructions.toArray());
                if (calls.isEmpty()) {
                    instructions.clear();
                } else {
                    shipped.forEach(call -> instructions.add(call.clone(Map.of())));
                }
            }
            assertEquals(2, WitcheryFaultsShape.misfits(WitcheryFaultsShape.WORN_MIXIN, classes::get).size(), calls);
            assertEquals(3, WitcheryFaultsShape.misfits(WitcheryFaultsShape.CURSE_MIXIN, classes::get).size(), calls);
            assertEquals(1, WitcheryFaultsShape.misfits(WitcheryFaultsShape.LEVELS_MIXIN, classes::get).size(), calls);
        }
    }

    private static List<String> listedMixins() throws IOException {
        List<String> mixins = new ArrayList<>();
        try (InputStream bytes = WitcheryFaultsShapeTest.class.getResourceAsStream("/wildcrest_companion.witcheryfaults.mixins.json")) {
            assertTrue(bytes != null, "the mixin configuration among the resources");
            JsonObject configuration = JsonParser.parseReader(new InputStreamReader(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            for (String side : List.of("mixins", "client")) {
                for (JsonElement name : configuration.getAsJsonArray(side)) {
                    mixins.add(name.getAsString());
                }
            }
        }
        assertEquals(8, mixins.size());
        return mixins;
    }

    private static Map<String, ClassNode> witchery() {
        Map<String, ClassNode> classes = new HashMap<>();
        for (ClassNode node : List.of(
                type(WitcheryFaultsContract.MANDRAKE, method(0, WitcheryFaultsContract.RANDOM_TICK,
                        WitcheryFaultsContract.GET_DAY_TIME, WitcheryFaultsContract.GET_DAY_TIME)),
                type(WitcheryFaultsContract.BROOM),
                withInstance(type(WitcheryFaultsContract.RIDER_LOGIC, method(0, WitcheryFaultsContract.WANTS_STOP_RIDING))),
                withInstance(type(WitcheryFaultsContract.KEYS, method(0, WitcheryFaultsContract.DISMOUNT_KEY))),
                type(WitcheryFaultsContract.POPPETS, method(0, WitcheryFaultsContract.WEAR_POPPET)),
                type(WitcheryFaultsContract.ACCESSORIES, method(0, WitcheryFaultsContract.CHECK_POPPET,
                        WitcheryFaultsContract.COPY, WitcheryFaultsContract.SHRINK)),
                type(WitcheryFaultsContract.VAMPIRIC_POPPET, method(0, WitcheryFaultsContract.SHARE_DAMAGE)),
                type(WitcheryFaultsContract.ARMOR_POPPET, method(0, WitcheryFaultsContract.CORRUPTED_SAVE,
                        WitcheryFaultsContract.IS_EMPTY, WitcheryFaultsContract.HURT_EQUIPPED, WitcheryFaultsContract.ITEM_NAME)),
                type(WitcheryFaultsContract.VAMPIRE_LEVELS, method(Opcodes.ACC_STATIC, WitcheryFaultsContract.STATIC_INITIALIZER,
                        WitcheryFaultsContract.MAP_OF)),
                type(WitcheryFaultsContract.REQUIREMENT, method(0, WitcheryFaultsContract.NEW_REQUIREMENT)))) {
            classes.put(node.name.replace('/', '.'), node);
        }
        return classes;
    }

    private static ClassNode named(String className) {
        ClassNode type = new ClassNode();
        type.name = className.replace('.', '/');
        return type;
    }

    private static ClassNode type(String className, MethodNode... methods) {
        ClassNode type = named(className);
        type.methods.addAll(List.of(methods));
        return type;
    }

    private static ClassNode withInstance(ClassNode type) {
        type.fields.add(new FieldNode(INSTANCE, WitcheryFaultsContract.INSTANCE, "L" + type.name + ";", null, null));
        return type;
    }

    private static MethodNode method(int access, String selector, String... calls) {
        int descriptor = selector.indexOf('(');
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC | access, selector.substring(0, descriptor), selector.substring(descriptor), null, null);
        for (String call : calls) {
            int owner = call.indexOf(';');
            int arguments = call.indexOf('(');
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, call.substring(1, owner),
                    call.substring(owner + 1, arguments), call.substring(arguments), false));
        }
        return method;
    }
}

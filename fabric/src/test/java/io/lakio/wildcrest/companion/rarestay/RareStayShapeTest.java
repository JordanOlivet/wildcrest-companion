package io.lakio.wildcrest.companion.rarestay;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check of Cobblemon's despawn rule, on classes built here. */
class RareStayShapeTest {

    @Test
    void cobblemonsShapeFits() {
        assertEquals(List.of(), RareStayShape.misfits(
                type(Opcodes.ACC_PUBLIC, RareStayContract.SHOULD_DESPAWN),
                type(Opcodes.ACC_PUBLIC, RareStayContract.GET_POKEMON, RareStayContract.GET_TICKS_LIVED),
                type(Opcodes.ACC_PUBLIC, RareStayContract.IS_WILD, RareStayContract.GET_SHINY, RareStayContract.HAS_LABELS)));
    }

    @Test
    void otherClassesDoNotFit() {
        assertEquals(List.of(
                "no method " + RareStayContract.SHOULD_DESPAWN + " on the despawn rule",
                "no method " + RareStayContract.GET_POKEMON + " on a Pokémon's entity",
                "no method " + RareStayContract.GET_TICKS_LIVED + " on a Pokémon's entity",
                "no method " + RareStayContract.IS_WILD + " on a Pokémon",
                "no method " + RareStayContract.GET_SHINY + " on a Pokémon",
                "no method " + RareStayContract.HAS_LABELS + " on a Pokémon"),
                RareStayShape.misfits(new ClassNode(), new ClassNode(), new ClassNode()));
    }

    @Test
    void aStaticRuleDoesNotFit() {
        // The mixin's handler is an instance method: on a static target, Mixin would stop the game.
        assertEquals(List.of("no method " + RareStayContract.SHOULD_DESPAWN + " on the despawn rule"), RareStayShape.misfits(
                type(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, RareStayContract.SHOULD_DESPAWN),
                type(Opcodes.ACC_PUBLIC, RareStayContract.GET_POKEMON, RareStayContract.GET_TICKS_LIVED),
                type(Opcodes.ACC_PUBLIC, RareStayContract.IS_WILD, RareStayContract.GET_SHINY, RareStayContract.HAS_LABELS)));
    }

    @Test
    void aRuleWithoutABodyDoesNotFit() {
        // The injection would find no return in it, and a required one that finds nothing stops the game.
        assertEquals(List.of("no method " + RareStayContract.SHOULD_DESPAWN + " on the despawn rule"), RareStayShape.misfits(
                type(Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT, RareStayContract.SHOULD_DESPAWN),
                type(Opcodes.ACC_PUBLIC, RareStayContract.GET_POKEMON, RareStayContract.GET_TICKS_LIVED),
                type(Opcodes.ACC_PUBLIC, RareStayContract.IS_WILD, RareStayContract.GET_SHINY, RareStayContract.HAS_LABELS)));
    }

    @Test
    void aMethodThePatchCannotCallDoesNotFit() {
        assertEquals(List.of("no method " + RareStayContract.GET_TICKS_LIVED + " on a Pokémon's entity"), RareStayShape.misfits(
                type(Opcodes.ACC_PUBLIC, RareStayContract.SHOULD_DESPAWN),
                merged(type(Opcodes.ACC_PUBLIC, RareStayContract.GET_POKEMON), type(Opcodes.ACC_PRIVATE, RareStayContract.GET_TICKS_LIVED)),
                type(Opcodes.ACC_PUBLIC, RareStayContract.IS_WILD, RareStayContract.GET_SHINY, RareStayContract.HAS_LABELS)));
    }

    private static ClassNode merged(ClassNode type, ClassNode other) {
        type.methods.addAll(other.methods);
        return type;
    }

    private static ClassNode type(int access, String... selectors) {
        ClassNode type = new ClassNode();
        for (String selector : selectors) {
            int descriptor = selector.indexOf('(');
            type.methods.add(new MethodNode(access, selector.substring(0, descriptor), selector.substring(descriptor), null, null));
        }
        return type;
    }
}

package io.lakio.wildcrest.companion.rarestay;

import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether Cobblemon's despawn rule and its Pokémon have the shape the patch was written against (ADR-015), read from their bytecode. */
final class RareStayShape {

    /** Public, with a body and on an instance: what the injection needs of the rule, and the patch of the methods it calls. */
    private static final int ACCESS = Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT;

    private RareStayShape() {
    }

    /** What does not fit, one line each; empty when the mixin can apply. */
    static List<String> misfits(ClassNode despawner, ClassNode entity, ClassNode pokemon) {
        List<String> misfits = new ArrayList<>();
        require(despawner, "the despawn rule", RareStayContract.SHOULD_DESPAWN, misfits);
        require(entity, "a Pokémon's entity", RareStayContract.GET_POKEMON, misfits);
        require(entity, "a Pokémon's entity", RareStayContract.GET_TICKS_LIVED, misfits);
        require(pokemon, "a Pokémon", RareStayContract.IS_WILD, misfits);
        require(pokemon, "a Pokémon", RareStayContract.GET_SHINY, misfits);
        require(pokemon, "a Pokémon", RareStayContract.HAS_LABELS, misfits);
        return misfits;
    }

    private static void require(ClassNode owner, String what, String selector, List<String> misfits) {
        for (MethodNode method : owner.methods) {
            if ((method.name + method.desc).equals(selector) && (method.access & ACCESS) == Opcodes.ACC_PUBLIC) {
                return;
            }
        }
        misfits.add("no method " + selector + " on " + what);
    }
}

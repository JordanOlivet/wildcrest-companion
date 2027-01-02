package io.lakio.wildcrest.companion.legendarytexts;

import java.util.List;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether a class still holds what a mixin of its texts changes (ADR-016), read from its bytecode. */
final class LegendaryTextsShape {

    private LegendaryTextsShape() {
    }

    /** Whether the class makes one of these calls, each written as {@code Lowner;name(descriptor)}. */
    static boolean callsOneOf(ClassNode owner, List<String> calls) {
        for (MethodNode method : owner.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && calls.contains("L" + call.owner + ";" + call.name + call.desc)) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean hasMethod(ClassNode owner, String selector) {
        return owner.methods.stream().anyMatch(method -> (method.name + method.desc).equals(selector));
    }
}

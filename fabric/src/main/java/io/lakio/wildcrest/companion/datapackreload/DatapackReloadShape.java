package io.lakio.wildcrest.companion.datapackreload;

import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether WorldWeaver's biome tags have the shape the patch was written against (ADR-018), read from their bytecode. */
final class DatapackReloadShape {

    private DatapackReloadShape() {
    }

    /** What does not fit, one line each; empty when the mixin can apply. */
    static List<String> misfits(ClassNode biomeManager) {
        for (MethodNode method : biomeManager.methods) {
            if ((method.name + method.desc).equals(DatapackReloadContract.ON_BOOTSTRAP_TAGS)) {
                if ((method.access & Opcodes.ACC_STATIC) == 0) {
                    return List.of(DatapackReloadContract.ON_BOOTSTRAP_TAGS + " is not static");
                }
                int calls = invalidations(method);
                return calls == 1 ? List.of() : List.of(calls + " calls that forget the biomes, 1 expected");
            }
        }
        return List.of("no method " + DatapackReloadContract.ON_BOOTSTRAP_TAGS);
    }

    private static int invalidations(MethodNode method) {
        int calls = 0;
        for (AbstractInsnNode instruction : method.instructions) {
            if (instruction instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                    && call.owner.equals(DatapackReloadContract.BOOTSTRAP_CONTEXT)
                    && (call.name + call.desc).equals(DatapackReloadContract.INVALIDATE)) {
                calls++;
            }
        }
        return calls;
    }
}

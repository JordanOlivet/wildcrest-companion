package io.lakio.wildcrest.companion.endfreeze;

import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether Better End's features and structure pieces, and Cobbleloots' filter have the shape the patches were written against (ADR-014), read from their bytecode. */
final class EndFreezeShape {

    private EndFreezeShape() {
    }

    /** What keeps a feature from being guarded, one line each; empty when the mixin can apply. */
    static List<String> featureMisfits(ClassNode feature) {
        MethodNode place = method(feature, EndFreezeContract.PLACE);
        if (place == null) {
            return List.of("no method " + EndFreezeContract.PLACE);
        }
        if (isGuarded(place)) {
            return List.of("it takes a lock of its own");
        }
        return List.of();
    }

    /** What keeps a structure piece's map of heights from being replaced, one line each; empty when the mixin can apply. */
    static List<String> pieceMisfits(ClassNode piece) {
        if (piece.fields.stream().noneMatch(field -> field.name.equals(EndFreezeContract.HEIGHTS) && field.desc.equals("Ljava/util/Map;"))) {
            return List.of("no map " + EndFreezeContract.HEIGHTS);
        }
        long constructors = piece.methods.stream().filter(method -> method.name.equals("<init>")).count();
        long plainMaps = piece.methods.stream().filter(method -> method.name.equals("<init>") && keepsAHashMap(method)).count();
        if (constructors != 2 || plainMaps != 2) {
            return List.of(plainMaps + " of its " + constructors + " constructors keep a HashMap, not 2 of 2");
        }
        return List.of();
    }

    /** What keeps the block filter from being patched, one line each; empty when the mixin can apply. */
    static List<String> filterMisfits(ClassNode filters) {
        MethodNode filter = method(filters, EndFreezeContract.BLOCK_FILTER);
        if (filter == null) {
            return List.of("no method " + EndFreezeContract.BLOCK_FILTER);
        }
        List<String> misfits = new ArrayList<>();
        int reads = blockReads(filter);
        if (reads != EndFreezeContract.BLOCK_READS) {
            misfits.add("the block filter reads the level " + reads + " times, not " + EndFreezeContract.BLOCK_READS);
        }
        return misfits;
    }

    private static boolean isGuarded(MethodNode method) {
        if ((method.access & Opcodes.ACC_SYNCHRONIZED) != 0) {
            return true;
        }
        for (AbstractInsnNode instruction : method.instructions) {
            if (instruction.getOpcode() == Opcodes.MONITORENTER) {
                return true;
            }
        }
        return false;
    }

    private static boolean keepsAHashMap(MethodNode constructor) {
        for (AbstractInsnNode instruction : constructor.instructions) {
            if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.PUTFIELD && field.name.equals(EndFreezeContract.HEIGHTS)) {
                return field.getPrevious() instanceof MethodInsnNode made && made.desc.equals("()Ljava/util/HashMap;");
            }
        }
        return false;
    }

    private static int blockReads(MethodNode method) {
        int reads = 0;
        for (AbstractInsnNode instruction : method.instructions) {
            if (instruction instanceof MethodInsnNode call
                    && ("L" + call.owner + ";" + call.name + call.desc).equals(EndFreezeContract.READ_BLOCK)) {
                reads++;
            }
        }
        return reads;
    }

    private static MethodNode method(ClassNode owner, String selector) {
        for (MethodNode method : owner.methods) {
            if ((method.name + method.desc).equals(selector)) {
                return method;
            }
        }
        return null;
    }
}

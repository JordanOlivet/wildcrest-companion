package io.lakio.wildcrest.companion.mountseats;

import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether Cobblemon's riding properties and seats have the shape the patch was written against (ADR-011), read from their bytecode. */
final class MountSeatsShape {

    private MountSeatsShape() {
    }

    /** What does not fit, one line each; empty when the mixin can apply. */
    static List<String> misfits(ClassNode riding, ClassNode seat) {
        List<String> misfits = new ArrayList<>();
        requireField(riding, "seats", "Ljava/util/List;", misfits);
        requireField(riding, "conditions", "Ljava/util/List;", misfits);
        requireField(riding, "behaviours", "Ljava/util/Map;", misfits);
        if (method(riding, MountSeatsContract.GET_SEATS) == null) {
            misfits.add("no method " + MountSeatsContract.GET_SEATS);
        }
        MethodNode constructor = method(riding, MountSeatsContract.CONSTRUCTOR);
        if (constructor == null) {
            misfits.add("no constructor " + MountSeatsContract.CONSTRUCTOR);
        } else if (!namesSeats(constructor)) {
            misfits.add("the constructor names no seat " + MountSeatsContract.NAME_PREFIX + "<rank>");
        }
        if (method(seat, MountSeatsContract.GET_LOCATOR) == null) {
            misfits.add("no method " + MountSeatsContract.GET_LOCATOR + " on a seat");
        }
        return misfits;
    }

    private static void requireField(ClassNode riding, String name, String descriptor, List<String> misfits) {
        for (FieldNode field : riding.fields) {
            if (field.name.equals(name) && field.desc.equals(descriptor) && (field.access & Opcodes.ACC_STATIC) == 0) {
                return;
            }
        }
        misfits.add("no field " + name + " " + descriptor);
    }

    private static MethodNode method(ClassNode owner, String selector) {
        for (MethodNode method : owner.methods) {
            if ((method.name + method.desc).equals(selector)) {
                return method;
            }
        }
        return null;
    }

    /** The name is a string concatenation: its recipe, the call's first argument, starts with the prefix. */
    private static boolean namesSeats(MethodNode constructor) {
        for (AbstractInsnNode instruction : constructor.instructions) {
            if (instruction instanceof InvokeDynamicInsnNode call && call.bsmArgs.length > 0
                    && call.bsmArgs[0] instanceof String recipe && recipe.startsWith(MountSeatsContract.NAME_PREFIX)) {
                return true;
            }
        }
        return false;
    }
}

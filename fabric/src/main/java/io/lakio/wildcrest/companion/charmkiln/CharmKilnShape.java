package io.lakio.wildcrest.companion.charmkiln;

import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether Charm's registry and kiln menu have the shape the patches were written against (ADR-013), read from their bytecode. */
final class CharmKilnShape {

    private CharmKilnShape() {
    }

    /** What keeps the kiln's type from being added, one line each; empty when the mixin can apply. */
    static List<String> registryMisfits(ClassNode registry, ClassNode menu) {
        List<String> misfits = new ArrayList<>();
        MethodNode names = method(registry, CharmKilnContract.TYPE_NAMES);
        if (names == null || (names.access & Opcodes.ACC_STATIC) == 0) {
            misfits.add("no static method " + CharmKilnContract.TYPE_NAMES);
        }
        if (!asksForTheType(menu)) {
            misfits.add("the kiln's menu asks for no recipe book type " + CharmKilnContract.TYPE);
        }
        return misfits;
    }

    /** What keeps a shift-click from being counted, one line each; empty when the mixin can apply. */
    static List<String> menuMisfits(ClassNode menu) {
        List<String> misfits = new ArrayList<>();
        if (!hasFeatureField(menu)) {
            misfits.add("no static field " + CharmKilnContract.FEATURE_FIELD + " " + CharmKilnContract.FEATURE_DESCRIPTOR);
        }
        MethodNode clicked = method(menu, CharmKilnContract.CLICKED);
        if (clicked == null) {
            misfits.add("no method " + CharmKilnContract.CLICKED);
        } else if (!givesTheAdvancement(clicked)) {
            misfits.add("a click no longer calls " + CharmKilnContract.FIRED_ITEM + " on the feature's " + CharmKilnContract.ADVANCEMENTS_FIELD);
        }
        return misfits;
    }

    private static boolean asksForTheType(ClassNode menu) {
        for (MethodNode method : menu.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof LdcInsnNode constant && CharmKilnContract.TYPE.equals(constant.cst)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasFeatureField(ClassNode menu) {
        for (FieldNode field : menu.fields) {
            if (field.name.equals(CharmKilnContract.FEATURE_FIELD) && field.desc.equals(CharmKilnContract.FEATURE_DESCRIPTOR)
                    && (field.access & Opcodes.ACC_STATIC) != 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean givesTheAdvancement(MethodNode clicked) {
        boolean readsTheField = false;
        for (AbstractInsnNode instruction : clicked.instructions) {
            if (instruction instanceof FieldInsnNode read && read.getOpcode() == Opcodes.GETFIELD && read.owner.equals(CharmKilnContract.FEATURE)
                    && read.name.equals(CharmKilnContract.ADVANCEMENTS_FIELD) && read.desc.equals("L" + CharmKilnContract.ADVANCEMENTS + ";")) {
                readsTheField = true;
            }
            if (readsTheField && instruction instanceof MethodInsnNode call && call.owner.equals(CharmKilnContract.ADVANCEMENTS)
                    && (call.name + call.desc).equals(CharmKilnContract.FIRED_ITEM)) {
                return true;
            }
        }
        return false;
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

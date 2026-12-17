package io.lakio.wildcrest.companion.cobblemonquests;

import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract.Site;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Whether the patch of Cobblemon Quests fits (ADR-009), read from the bytecode before the mixins apply: Cobblemon's
 * progress states carry the new names and not the old ones, and each patched method reads each old state as many
 * times as the mixin replaces. Anything else leaves the patch out instead of stopping the game.
 */
public final class DexShape {

    private DexShape() {
    }

    /** What does not fit in Cobblemon's progress states, one line each; empty when they are Cobblemon 1.8's. */
    public static List<String> progressMisfits(ClassNode progress) {
        List<String> misfits = new ArrayList<>();
        for (Map.Entry<String, String> rename : new TreeMap<>(CobblemonQuestsContract.RENAMED).entrySet()) {
            if (hasState(progress, rename.getKey())) {
                misfits.add(progress.name + " still has " + rename.getKey());
            }
            if (!hasState(progress, rename.getValue())) {
                misfits.add(progress.name + " has no " + rename.getValue());
            }
        }
        return misfits;
    }

    /** What does not fit in one patched method, one line each; empty when the mixin can apply. */
    public static List<String> siteMisfits(ClassNode owner, Site site) {
        MethodNode method = method(owner, site.method());
        if (method == null) {
            return List.of("no method " + site.method());
        }
        List<String> misfits = new ArrayList<>();
        for (Map.Entry<String, Integer> expected : new TreeMap<>(site.reads()).entrySet()) {
            int found = 0;
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC
                        && field.owner.equals(CobblemonQuestsContract.PROGRESS) && field.name.equals(expected.getKey())
                        && field.desc.equals("L" + CobblemonQuestsContract.PROGRESS + ";")) {
                    found++;
                }
            }
            if (found != expected.getValue()) {
                misfits.add(site.method() + " reads " + expected.getKey() + " " + found + " times, not " + expected.getValue());
            }
        }
        return misfits;
    }

    private static boolean hasState(ClassNode progress, String name) {
        for (FieldNode field : progress.fields) {
            if (field.name.equals(name) && (field.access & Opcodes.ACC_ENUM) != 0) {
                return true;
            }
        }
        return false;
    }

    private static MethodNode method(ClassNode owner, String selector) {
        String name = selector.substring(0, selector.indexOf('('));
        String descriptor = selector.substring(name.length());
        for (MethodNode candidate : owner.methods) {
            if (candidate.name.equals(name) && candidate.desc.equals(descriptor)) {
                return candidate;
            }
        }
        return null;
    }
}

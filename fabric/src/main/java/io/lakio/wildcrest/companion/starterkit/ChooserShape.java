package io.lakio.wildcrest.companion.starterkit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Whether Starter Kit's chooser still has the shape the patch was written against (ADR-006): each of the four
 * places the mixin changes, once in its method. Read from the class's bytecode before the mixin applies, so a
 * chooser that changed leaves the patch out instead of stopping the game.
 */
public final class ChooserShape {

    private record Site(String method, String what, Predicate<AbstractInsnNode> matches) {
    }

    private static final List<Site> SITES = List.of(
            new Site(StarterKitContract.RENDER_LABELS, "a read of ConfigHandler.chooseKitText",
                    field(StarterKitContract.CHOOSE_TEXT)),
            new Site(StarterKitContract.RENDER_LABELS, "a call to Util.formatKitName",
                    call(StarterKitContract.FORMAT_KIT_NAME)),
            new Site(StarterKitContract.RENDER_LABELS, "a call to HashMap.get",
                    call(StarterKitContract.DESCRIPTION_LOOKUP)),
            new Site(StarterKitContract.SETUP_BUTTONS, "the text \"" + StarterKitContract.BUTTON_TEXT + "\"",
                    instruction -> instruction instanceof LdcInsnNode constant && StarterKitContract.BUTTON_TEXT.equals(constant.cst)));

    private ChooserShape() {
    }

    /** What does not fit, one line each; empty when the patch can apply. */
    public static List<String> misfits(ClassNode chooser) {
        List<String> misfits = new ArrayList<>();
        for (Site site : SITES) {
            MethodNode method = method(chooser, site.method());
            if (method == null) {
                misfits.add("no method " + site.method());
                continue;
            }
            int found = 0;
            for (AbstractInsnNode instruction : method.instructions) {
                if (site.matches().test(instruction)) {
                    found++;
                }
            }
            if (found != 1) {
                misfits.add(site.method() + " has " + found + " of " + site.what() + ", not one");
            }
        }
        return misfits;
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

    /** {@code Lowner;name(descriptor)}, as a mixin's target names a call. */
    private static Predicate<AbstractInsnNode> call(String target) {
        String owner = target.substring(1, target.indexOf(';'));
        String rest = target.substring(owner.length() + 2);
        String name = rest.substring(0, rest.indexOf('('));
        String descriptor = rest.substring(name.length());
        return instruction -> instruction instanceof MethodInsnNode call && call.owner.equals(owner)
                && call.name.equals(name) && call.desc.equals(descriptor);
    }

    /** {@code Lowner;name:descriptor}, as a mixin's target names a field: a read, as the mixin's injector asks. */
    private static Predicate<AbstractInsnNode> field(String target) {
        String owner = target.substring(1, target.indexOf(';'));
        String rest = target.substring(owner.length() + 2);
        String name = rest.substring(0, rest.indexOf(':'));
        String descriptor = rest.substring(name.length() + 1);
        return instruction -> instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC && field.owner.equals(owner)
                && field.name.equals(name) && field.desc.equals(descriptor);
    }
}

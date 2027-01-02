package io.lakio.wildcrest.companion.witcheryfaults;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether Witchery's classes have the shape each patch was written against (ADR-017), read from their bytecode. */
final class WitcheryFaultsShape {

    static final String MANDRAKE_MIXIN = "WitcheryMandrakeMixin";

    static final String RIDER_MIXIN = "WitcheryBroomRiderMixin";

    static final String HINT_MIXIN = "WitcheryBroomHintMixin";

    static final String SAVE_MIXIN = "WitcheryArmorPoppetMixin";

    static final String WORN_MIXIN = "WitcheryWornPoppetMixin";

    static final String VAMPIRIC_MIXIN = "WitcheryVampiricPoppetMixin";

    static final String CURSE_MIXIN = "WitcheryCursedArmorPoppetMixin";

    static final String LEVELS_MIXIN = "WitcheryVampireLevelsMixin";

    /** Where the classes come from: the game's, or a jar. */
    interface Classes {
        ClassNode read(String className) throws ClassNotFoundException, IOException;
    }

    private WitcheryFaultsShape() {
    }

    /** What does not fit for one mixin, one line each; empty when it can apply. */
    static List<String> misfits(String mixin, Classes classes) throws ClassNotFoundException, IOException {
        List<String> misfits = new ArrayList<>();
        switch (mixin) {
            case MANDRAKE_MIXIN -> requireCalls(classes.read(WitcheryFaultsContract.MANDRAKE), WitcheryFaultsContract.RANDOM_TICK, 0,
                    WitcheryFaultsContract.GET_DAY_TIME, WitcheryFaultsContract.DAY_TIME_READS, misfits);
            case RIDER_MIXIN -> requireRider(classes, misfits);
            // The hint names the key only where the crouch no longer works: it follows the rider's patch.
            case HINT_MIXIN -> {
                requireRider(classes, misfits);
                classes.read(WitcheryFaultsContract.BROOM);
            }
            // Left where it is worn, a poppet is found again by what it does itself: the last save of the armor one and the
            // blow of the vampiric one would call themselves without end. The three patches, or none.
            case SAVE_MIXIN, WORN_MIXIN, VAMPIRIC_MIXIN -> {
                method(classes.read(WitcheryFaultsContract.VAMPIRIC_POPPET), WitcheryFaultsContract.SHARE_DAMAGE, 0, misfits);
                method(classes.read(WitcheryFaultsContract.POPPETS), WitcheryFaultsContract.WEAR_POPPET, 0, misfits);
                ClassNode accessories = classes.read(WitcheryFaultsContract.ACCESSORIES);
                requireCalls(accessories, WitcheryFaultsContract.CHECK_POPPET, 0, WitcheryFaultsContract.COPY, 1, misfits);
                requireCalls(accessories, WitcheryFaultsContract.CHECK_POPPET, 0, WitcheryFaultsContract.SHRINK, 1, misfits);
            }
            case CURSE_MIXIN -> {
                ClassNode poppet = classes.read(WitcheryFaultsContract.ARMOR_POPPET);
                requireCalls(poppet, WitcheryFaultsContract.CORRUPTED_SAVE, 0, WitcheryFaultsContract.IS_EMPTY, 1, misfits);
                requireCalls(poppet, WitcheryFaultsContract.CORRUPTED_SAVE, 0, WitcheryFaultsContract.HURT_EQUIPPED, 1, misfits);
                requireCalls(poppet, WitcheryFaultsContract.CORRUPTED_SAVE, 0, WitcheryFaultsContract.ITEM_NAME, 1, misfits);
            }
            case LEVELS_MIXIN -> {
                requireCalls(classes.read(WitcheryFaultsContract.VAMPIRE_LEVELS), WitcheryFaultsContract.STATIC_INITIALIZER,
                        Opcodes.ACC_STATIC, WitcheryFaultsContract.MAP_OF, 1, misfits);
                requireCallable(classes.read(WitcheryFaultsContract.REQUIREMENT), WitcheryFaultsContract.NEW_REQUIREMENT, misfits);
            }
            default -> throw new IllegalArgumentException("no shape is known for " + mixin);
        }
        return misfits;
    }

    private static void requireRider(Classes classes, List<String> misfits) throws ClassNotFoundException, IOException {
        ClassNode rider = classes.read(WitcheryFaultsContract.RIDER_LOGIC);
        requireCallable(rider, WitcheryFaultsContract.WANTS_STOP_RIDING, misfits);
        requireInstance(rider, misfits);
        // Without Witchery's own key, a rider who cannot crouch off the broom would stay on it.
        ClassNode keys = classes.read(WitcheryFaultsContract.KEYS);
        requireCallable(keys, WitcheryFaultsContract.DISMOUNT_KEY, misfits);
        requireInstance(keys, misfits);
    }

    private static void requireInstance(ClassNode owner, List<String> misfits) {
        int access = Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC;
        for (FieldNode field : owner.fields) {
            if (field.name.equals(WitcheryFaultsContract.INSTANCE) && field.desc.equals("L" + owner.name + ";")
                    && (field.access & access) == access) {
                return;
            }
        }
        misfits.add("no field " + WitcheryFaultsContract.INSTANCE + " on " + owner.name);
    }

    /** A method our code calls itself: one that is not public would throw in the game. */
    private static void requireCallable(ClassNode owner, String selector, List<String> misfits) {
        MethodNode method = method(owner, selector, 0, misfits);
        if (method != null && (method.access & Opcodes.ACC_PUBLIC) == 0) {
            misfits.add(selector + " on " + owner.name + " is not public");
        }
    }

    private static void requireCalls(ClassNode owner, String selector, int staticFlag, String called, int count, List<String> misfits) {
        MethodNode method = method(owner, selector, staticFlag, misfits);
        if (method == null) {
            return;
        }
        int found = 0;
        for (AbstractInsnNode instruction : method.instructions) {
            if (instruction instanceof MethodInsnNode call && ("L" + call.owner + ";" + call.name + call.desc).equals(called)) {
                found++;
            }
        }
        if (found != count) {
            misfits.add(found + " calls of " + called + " in " + selector + " of " + owner.name + ", not " + count);
        }
    }

    /** The method with a body, static or not as asked: a handler of the other kind would stop the game. */
    private static MethodNode method(ClassNode owner, String selector, int staticFlag, List<String> misfits) {
        for (MethodNode method : owner.methods) {
            if ((method.name + method.desc).equals(selector)
                    && (method.access & (Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT)) == staticFlag) {
                return method;
            }
        }
        misfits.add("no method " + selector + " on " + owner.name);
        return null;
    }
}

package io.lakio.wildcrest.companion.attributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.TypeInsnNode;

/** The shape check on Mekanism mixins built here, one part taken out or changed at a time. */
class MekanismShapeTest {

    private static final String CONFIG = "{\"package\": \"mekanism.fabric.mixin\", \"mixins\": [\"ItemStackAttributesMixin\"], \"client\": []}";

    @Test
    void theMixinAsReadFits() {
        assertEquals(List.of(), MekanismShape.misfits(mixin(true, true, false, true), CONFIG));
    }

    @Test
    void aMixinLeftOutOfTheConfigurationDoesNotFit() {
        assertMisfit(mixin(true, true, false, true), "{\"mixins\": [], \"client\": [\"ItemStackAttributesMixin\"]}", "does not list");
        assertMisfit(mixin(true, true, false, true), "not json", "cannot be read");
    }

    @Test
    void aHandlerThatNoLongerCancelsDoesNotFit() {
        // Mekanism fixed upstream: the other mods' own code runs again, so giving their modifiers would double them.
        List<String> misfits = MekanismShape.misfits(mixin(true, false, false, true), CONFIG);
        assertEquals(2, misfits.size(), misfits.toString());
        assertTrue(misfits.stream().allMatch(misfit -> misfit.contains("does not cancel once")), misfits.toString());
    }

    @Test
    void aHandlerThatCancelsOnlySometimesDoesNotFit() {
        List<String> misfits = MekanismShape.misfits(mixin(true, true, true, true), CONFIG);
        assertEquals(2, misfits.size(), misfits.toString());
        assertTrue(misfits.stream().allMatch(misfit -> misfit.contains("does not cancel once")), misfits.toString());
    }

    @Test
    void aHandlerThatIsNotACancellableHeadInjectionDoesNotFit() {
        List<String> misfits = MekanismShape.misfits(mixin(false, true, false, true), CONFIG);
        assertEquals(2, misfits.size(), misfits.toString());
        assertTrue(misfits.stream().allMatch(misfit -> misfit.contains("not a cancellable injection")), misfits.toString());
    }

    @Test
    void aMixinThatNoLongerPostsTheEventDoesNotFit() {
        assertBothHandlers(mixin(true, true, false, false), "makes and posts");
    }

    @Test
    void aHandlerThatNoLongerCallsThePosterDoesNotFit() {
        // A poster left in the class but no longer called: the launch line would say "restoring" with nothing to listen to.
        ClassNode mixin = mixin(true, true, false, true);
        handlers(mixin).forEach(handler -> handler.instructions.remove(handler.instructions.getFirst()));
        assertBothHandlers(mixin, "makes and posts");
    }

    @Test
    void aHandlerThatSwitchesBeforeCancellingDoesNotFit() {
        ClassNode mixin = mixin(true, true, false, true);
        for (MethodNode handler : handlers(mixin)) {
            LabelNode cancel = new LabelNode();
            handler.instructions.insert(cancel);
            handler.instructions.insert(new LookupSwitchInsnNode(cancel, new int[0], new LabelNode[0]));
            handler.instructions.insert(new InsnNode(Opcodes.ICONST_0));
        }
        assertBothHandlers(mixin, "does not cancel once");
        ClassNode tabled = mixin(true, true, false, true);
        for (MethodNode handler : handlers(tabled)) {
            LabelNode cancel = new LabelNode();
            handler.instructions.insert(cancel);
            handler.instructions.insert(new TableSwitchInsnNode(0, 0, cancel, cancel));
        }
        assertBothHandlers(tabled, "does not cancel once");
    }

    @Test
    void aHandlerThatCatchesAroundTheCancelDoesNotFit() {
        ClassNode mixin = mixin(true, true, false, true);
        for (MethodNode handler : handlers(mixin)) {
            LabelNode start = new LabelNode();
            LabelNode end = new LabelNode();
            handler.instructions.insert(start);
            handler.instructions.add(end);
            handler.tryCatchBlocks.add(new TryCatchBlockNode(start, end, end, "java/lang/RuntimeException"));
        }
        assertBothHandlers(mixin, "does not cancel once");
    }

    @Test
    void aMissingHandlerDoesNotFit() {
        ClassNode mixin = mixin(true, true, false, true);
        mixin.methods.removeIf(method -> method.desc.equals(MekanismContract.HANDLER_DESCRIPTORS.get(1)));
        assertMisfit(mixin, CONFIG, "0 handlers");
    }

    private static List<MethodNode> handlers(ClassNode mixin) {
        return mixin.methods.stream().filter(method -> MekanismContract.HANDLER_DESCRIPTORS.contains(method.desc)).toList();
    }

    private static void assertBothHandlers(ClassNode mixin, String named) {
        List<String> misfits = MekanismShape.misfits(mixin, CONFIG);
        assertEquals(2, misfits.size(), misfits.toString());
        assertTrue(misfits.stream().allMatch(misfit -> misfit.contains(named)), misfits.toString());
    }

    private static void assertMisfit(ClassNode mixin, String config, String named) {
        List<String> misfits = MekanismShape.misfits(mixin, config);
        assertEquals(1, misfits.size(), misfits.toString());
        assertTrue(misfits.get(0).contains(named), misfits.get(0));
    }

    private static ClassNode mixin(boolean cancellableAtHead, boolean cancels, boolean branches, boolean posts) {
        ClassNode mixin = new ClassNode();
        mixin.name = MekanismContract.MIXIN_CLASS;
        MethodNode modifiers = new MethodNode(Opcodes.ACC_PRIVATE, "mekanism$attributeModifiers", "()Lnet/minecraft/class_9285;", null, null);
        if (posts) {
            modifiers.instructions.add(new TypeInsnNode(Opcodes.NEW, MekanismContract.EVENT));
            modifiers.instructions.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE, MekanismContract.EVENT_BUS, "post",
                    "(Lmekanism/neoshim/bus/api/Event;)Lmekanism/neoshim/bus/api/Event;", true));
        }
        mixin.methods.add(modifiers);
        for (String descriptor : MekanismContract.HANDLER_DESCRIPTORS) {
            MethodNode handler = new MethodNode(Opcodes.ACC_PRIVATE, "mekanism$forEachModifier", descriptor, null, null);
            handler.visibleAnnotations = new ArrayList<>(List.of(inject(cancellableAtHead)));
            handler.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, MekanismContract.MIXIN_CLASS, "mekanism$attributeModifiers",
                    "()Lnet/minecraft/class_9285;", false));
            LabelNode end = new LabelNode();
            if (branches) {
                handler.instructions.add(new JumpInsnNode(Opcodes.IFNULL, end));
            }
            if (cancels) {
                handler.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, MekanismContract.CALLBACK_INFO, "cancel", "()V", false));
            }
            handler.instructions.add(end);
            handler.instructions.add(new InsnNode(Opcodes.RETURN));
            mixin.methods.add(handler);
        }
        return mixin;
    }

    private static AnnotationNode inject(boolean cancellableAtHead) {
        AnnotationNode at = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/At;");
        at.values = new ArrayList<>(List.of("value", cancellableAtHead ? "HEAD" : "TAIL"));
        AnnotationNode inject = new AnnotationNode(MekanismContract.INJECT);
        inject.values = new ArrayList<>(List.of("method", List.of("forEachModifier"), "at", List.of(at), "cancellable", Boolean.TRUE));
        return inject;
    }
}

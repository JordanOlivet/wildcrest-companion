package io.lakio.wildcrest.companion.starterkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check on chooser classes built here, one site taken out or doubled at a time. */
class ChooserShapeTest {

    @Test
    void theChooserAsReadFits() {
        assertEquals(List.of(), ChooserShape.misfits(chooser(1, 1, 1, 1)));
    }

    @Test
    void eachMissingSiteIsNamed() {
        assertMisfit(chooser(0, 1, 1, 1), "chooseKitText");
        assertMisfit(chooser(1, 0, 1, 1), "formatKitName");
        assertMisfit(chooser(1, 1, 0, 1), "HashMap.get");
        assertMisfit(chooser(1, 1, 1, 0), "\"Choose Starter Kit\"");
    }

    @Test
    void aSiteTheMethodMakesTwiceDoesNotFit() {
        // The mixin wraps exactly one of each: a second one would be left in the server's language unseen.
        assertMisfit(chooser(1, 2, 1, 1), "formatKitName");
    }

    @Test
    void aWriteOfTheSentenceIsNotItsRead() {
        // The mixin changes the value read (GETSTATIC): a chooser that only writes the field would fail it.
        ClassNode chooser = chooser(0, 1, 1, 1);
        chooser.methods.get(0).instructions.add(new FieldInsnNode(Opcodes.PUTSTATIC,
                "com/natamus/starterkit_common_fabric/config/ConfigHandler", "chooseKitText", "Ljava/lang/String;"));
        assertMisfit(chooser, "chooseKitText");
    }

    @Test
    void aMissingMethodDoesNotFit() {
        ClassNode chooser = chooser(1, 1, 1, 1);
        chooser.methods.removeIf(method -> method.name.equals("setupButtons"));
        assertMisfit(chooser, "setupButtons");
    }

    private static void assertMisfit(ClassNode chooser, String named) {
        List<String> misfits = ChooserShape.misfits(chooser);
        assertEquals(1, misfits.size(), misfits.toString());
        assertTrue(misfits.get(0).contains(named), misfits.get(0));
    }

    private static ClassNode chooser(int chooseTextReads, int kitNameCalls, int descriptionLookups, int buttonTexts) {
        MethodNode labels = new MethodNode(Opcodes.ACC_PROTECTED, "renderLabels", "(Lnet/minecraft/class_332;II)V", null, null);
        add(labels, chooseTextReads, () -> new FieldInsnNode(Opcodes.GETSTATIC,
                "com/natamus/starterkit_common_fabric/config/ConfigHandler", "chooseKitText", "Ljava/lang/String;"));
        add(labels, kitNameCalls, () -> new MethodInsnNode(Opcodes.INVOKESTATIC,
                "com/natamus/starterkit_common_fabric/util/Util", "formatKitName", "(Ljava/lang/String;)Ljava/lang/String;", false));
        add(labels, descriptionLookups, () -> new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                "java/util/HashMap", "get", "(Ljava/lang/Object;)Ljava/lang/Object;", false));
        // Calls the patch does not touch are left alone by the check.
        labels.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/util/HashMap", "containsKey", "(Ljava/lang/Object;)Z", false));

        MethodNode buttons = new MethodNode(Opcodes.ACC_PRIVATE, "setupButtons", "()V", null, null);
        buttons.instructions.add(new LdcInsnNode(" <"));
        add(buttons, buttonTexts, () -> new LdcInsnNode("Choose Starter Kit"));

        ClassNode chooser = new ClassNode();
        chooser.name = "com/natamus/starterkit_common_fabric/inventory/StarterKitInventoryScreen";
        chooser.methods.add(labels);
        chooser.methods.add(buttons);
        return chooser;
    }

    private static void add(MethodNode method, int times, java.util.function.Supplier<AbstractInsnNode> instruction) {
        for (int index = 0; index < times; index++) {
            method.instructions.add(instruction.get());
        }
    }
}

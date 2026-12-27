package io.lakio.wildcrest.companion.charmkiln;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check of Charm's kiln, on classes built here. */
class CharmKilnShapeTest {

    @Test
    void charmsShapeFits() {
        assertEquals(List.of(), CharmKilnShape.registryMisfits(registry(Opcodes.ACC_STATIC), menu("KILN", "advancements", "firedItem")));
        assertEquals(List.of(), CharmKilnShape.menuMisfits(menu("KILN", "advancements", "firedItem")));
    }

    @Test
    void aRegistryWithoutItsStaticListDoesNotFit() {
        List<String> misfit = List.of("no static method " + CharmKilnContract.TYPE_NAMES);
        assertEquals(misfit, CharmKilnShape.registryMisfits(new ClassNode(), menu("KILN", "advancements", "firedItem")));
        assertEquals(misfit, CharmKilnShape.registryMisfits(registry(0), menu("KILN", "advancements", "firedItem")));
    }

    @Test
    void aKilnThatAsksForAnotherTypeNeedsNoType() {
        assertEquals(List.of("the kiln's menu asks for no recipe book type KILN"),
                CharmKilnShape.registryMisfits(registry(Opcodes.ACC_STATIC), menu("FURNACE", "advancements", "firedItem")));
    }

    @Test
    void aMenuThatGivesTheAdvancementElsewhereDoesNotFit() {
        List<String> misfit = List.of("a click no longer calls " + CharmKilnContract.FIRED_ITEM + " on the feature's advancements");
        assertEquals(misfit, CharmKilnShape.menuMisfits(menu("KILN", "advancements", "tookItem")));
        assertEquals(misfit, CharmKilnShape.menuMisfits(menu("KILN", "rewards", "firedItem")));
    }

    @Test
    void anotherMenuDoesNotFit() {
        assertEquals(List.of("no static field KILNS " + CharmKilnContract.FEATURE_DESCRIPTOR, "no method " + CharmKilnContract.CLICKED),
                CharmKilnShape.menuMisfits(new ClassNode()));
    }

    private static ClassNode registry(int access) {
        ClassNode registry = new ClassNode();
        registry.methods.add(method(access, CharmKilnContract.TYPE_NAMES));
        return registry;
    }

    private static ClassNode menu(String type, String field, String advancementCall) {
        ClassNode menu = new ClassNode();
        menu.fields.add(new FieldNode(Opcodes.ACC_STATIC, CharmKilnContract.FEATURE_FIELD, CharmKilnContract.FEATURE_DESCRIPTOR, null, null));
        MethodNode constructor = method(0, "<init>()V");
        constructor.visitLdcInsn(type);
        menu.methods.add(constructor);
        MethodNode clicked = method(0, CharmKilnContract.CLICKED);
        clicked.visitFieldInsn(Opcodes.GETFIELD, CharmKilnContract.FEATURE, field, "L" + CharmKilnContract.ADVANCEMENTS + ";");
        clicked.visitMethodInsn(Opcodes.INVOKEVIRTUAL, CharmKilnContract.ADVANCEMENTS, advancementCall, "(Lnet/minecraft/class_1657;)V", false);
        menu.methods.add(clicked);
        return menu;
    }

    private static MethodNode method(int access, String selector) {
        int descriptor = selector.indexOf('(');
        return new MethodNode(access, selector.substring(0, descriptor), selector.substring(descriptor), null, null);
    }
}

package io.lakio.wildcrest.companion.mountseats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check of Cobblemon's riding properties, on classes built here. */
class MountSeatsShapeTest {

    @Test
    void cobblemonsShapeFits() {
        assertEquals(List.of(), MountSeatsShape.misfits(riding("seat_\u0001"), seat()));
    }

    @Test
    void aConstructorThatNamesNoSeatDoesNotFit() {
        // Applied there, the patch would ask for names again at each read and get none.
        assertEquals(List.of("the constructor names no seat seat_<rank>"), MountSeatsShape.misfits(riding("place_\u0001"), seat()));
    }

    @Test
    void anotherClassDoesNotFit() {
        assertEquals(List.of("no field seats Ljava/util/List;", "no field conditions Ljava/util/List;", "no field behaviours Ljava/util/Map;",
                "no method " + MountSeatsContract.GET_SEATS, "no constructor " + MountSeatsContract.CONSTRUCTOR),
                MountSeatsShape.misfits(new ClassNode(), seat()));
    }

    @Test
    void aSeatWithoutItsNameDoesNotFit() {
        assertEquals(List.of("no method getLocator()Ljava/lang/String; on a seat"),
                MountSeatsShape.misfits(riding("seat_\u0001"), new ClassNode()));
    }

    private static ClassNode seat() {
        ClassNode seat = new ClassNode();
        seat.methods.add(method(MountSeatsContract.GET_LOCATOR));
        return seat;
    }

    private static ClassNode riding(String recipe) {
        ClassNode riding = new ClassNode();
        riding.fields.add(new FieldNode(Opcodes.ACC_PRIVATE, "seats", "Ljava/util/List;", null, null));
        riding.fields.add(new FieldNode(Opcodes.ACC_PRIVATE, "conditions", "Ljava/util/List;", null, null));
        riding.fields.add(new FieldNode(Opcodes.ACC_PRIVATE, "behaviours", "Ljava/util/Map;", null, null));
        riding.methods.add(method(MountSeatsContract.GET_SEATS));
        MethodNode constructor = method(MountSeatsContract.CONSTRUCTOR);
        constructor.visitInvokeDynamicInsn("makeConcatWithConstants", "(I)Ljava/lang/String;",
                new Handle(Opcodes.H_INVOKESTATIC, "java/lang/invoke/StringConcatFactory", "makeConcatWithConstants", "()V", false), recipe);
        riding.methods.add(constructor);
        return riding;
    }

    private static MethodNode method(String selector) {
        int descriptor = selector.indexOf('(');
        return new MethodNode(Opcodes.ACC_PUBLIC, selector.substring(0, descriptor), selector.substring(descriptor), null, null);
    }
}

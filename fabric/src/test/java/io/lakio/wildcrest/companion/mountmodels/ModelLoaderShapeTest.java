package io.lakio.wildcrest.companion.mountmodels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check of Cobblemon's model loader, on classes built here. */
class ModelLoaderShapeTest {

    @Test
    void oneListOfTheModelsFits() {
        assertEquals(List.of(), ModelLoaderShape.misfits(loader(1)));
    }

    @Test
    void anotherCountDoesNotFit() {
        assertEquals(List.of("it lists the model files 0 times, not once"), ModelLoaderShape.misfits(loader(0)));
        assertEquals(List.of("it lists the model files 2 times, not once"), ModelLoaderShape.misfits(loader(2)));
    }

    @Test
    void aMissingMethodDoesNotFit() {
        assertEquals(List.of("no method " + MountModelsContract.REGISTER_MODELS), ModelLoaderShape.misfits(new ClassNode()));
    }

    private static ClassNode loader(int lists) {
        String selector = MountModelsContract.REGISTER_MODELS;
        int descriptor = selector.indexOf('(');
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, selector.substring(0, descriptor), selector.substring(descriptor), null, null);
        for (int list = 0; list < lists; list++) {
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE, "net/minecraft/class_3300", "method_14488",
                    "(Ljava/lang/String;Ljava/util/function/Predicate;)Ljava/util/Map;", true));
        }
        ClassNode loader = new ClassNode();
        loader.methods.add(method);
        return loader;
    }
}

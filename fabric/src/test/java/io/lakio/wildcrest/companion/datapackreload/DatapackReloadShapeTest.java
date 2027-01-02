package io.lakio.wildcrest.companion.datapackreload;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check of WorldWeaver's biome tags, on classes built here. */
class DatapackReloadShapeTest {

    private static final String OWNER = "org/betterx/wover/core/api/registry/CustomBootstrapContext";

    @Test
    void worldWeaversShapeFits() {
        assertEquals(List.of(), DatapackReloadShape.misfits(manager(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, forget(OWNER))));
    }

    @Test
    void anotherClassDoesNotFit() {
        assertEquals(List.of("no method " + DatapackReloadContract.ON_BOOTSTRAP_TAGS), DatapackReloadShape.misfits(new ClassNode()));
    }

    @Test
    void aWorldWeaverThatKeepsItsBiomesDoesNotFit() {
        // The required injection would find nothing to wrap and stop the game.
        assertEquals(List.of("0 calls that forget the biomes, 1 expected"),
                DatapackReloadShape.misfits(manager(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)));
        assertEquals(List.of("0 calls that forget the biomes, 1 expected"),
                DatapackReloadShape.misfits(manager(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, forget("another/Context"))));
    }

    @Test
    void twoCallsDoNotFit() {
        assertEquals(List.of("2 calls that forget the biomes, 1 expected"),
                DatapackReloadShape.misfits(manager(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, forget(OWNER), forget(OWNER))));
    }

    @Test
    void anInstanceMethodDoesNotFit() {
        // The mixin's handler is static: on an instance target, Mixin would stop the game.
        assertEquals(List.of(DatapackReloadContract.ON_BOOTSTRAP_TAGS + " is not static"),
                DatapackReloadShape.misfits(manager(Opcodes.ACC_PRIVATE, forget(OWNER))));
    }

    private static MethodInsnNode forget(String owner) {
        return new MethodInsnNode(Opcodes.INVOKESTATIC, owner, "invalidateContext", "(Lnet/minecraft/class_5321;)V");
    }

    private static ClassNode manager(int access, MethodInsnNode... calls) {
        String selector = DatapackReloadContract.ON_BOOTSTRAP_TAGS;
        int descriptor = selector.indexOf('(');
        MethodNode method = new MethodNode(access, selector.substring(0, descriptor), selector.substring(descriptor), null, null);
        for (MethodInsnNode call : calls) {
            method.instructions.add(call);
        }
        ClassNode manager = new ClassNode();
        manager.methods.add(method);
        return manager;
    }
}

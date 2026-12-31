package io.lakio.wildcrest.companion.endfreeze;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check of the End's freezes, on classes built here. */
class EndFreezeShapeTest {

    @Test
    void aFeatureWithoutALockFits() {
        assertEquals(List.of(), EndFreezeShape.featureMisfits(feature(0, Opcodes.ICONST_1)));
    }

    @Test
    void aFeatureThatLocksItselfNeedsNoPatch() {
        List<String> misfit = List.of("it takes a lock of its own");
        assertEquals(misfit, EndFreezeShape.featureMisfits(feature(0, Opcodes.MONITORENTER)));
        assertEquals(misfit, EndFreezeShape.featureMisfits(feature(Opcodes.ACC_SYNCHRONIZED, Opcodes.ICONST_1)));
    }

    @Test
    void aClassThatPlacesNothingDoesNotFit() {
        assertEquals(List.of("no method " + EndFreezeContract.PLACE), EndFreezeShape.featureMisfits(new ClassNode()));
    }

    @Test
    void aPieceWhoseTwoConstructorsKeepAHashMapFits() {
        assertEquals(List.of(), EndFreezeShape.pieceMisfits(piece("()Ljava/util/HashMap;", 2)));
    }

    @Test
    void aPieceThatKeepsItsHeightsOtherwiseDoesNotFit() {
        assertEquals(List.of("no map heightmap"), EndFreezeShape.pieceMisfits(new ClassNode()));
        assertEquals(List.of("0 of its 2 constructors keep a HashMap, not 2 of 2"),
                EndFreezeShape.pieceMisfits(piece("()Ljava/util/concurrent/ConcurrentMap;", 2)));
        assertEquals(List.of("3 of its 3 constructors keep a HashMap, not 2 of 2"),
                EndFreezeShape.pieceMisfits(piece("()Ljava/util/HashMap;", 3)));
    }

    @Test
    void aFilterThatReadsTheLevelFourTimesFits() {
        assertEquals(List.of(), EndFreezeShape.filterMisfits(filters("net/minecraft/class_3218", 4)));
    }

    @Test
    void aFilterThatReadsOtherwiseDoesNotFit() {
        assertEquals(List.of("the block filter reads the level 3 times, not 4"),
                EndFreezeShape.filterMisfits(filters("net/minecraft/class_3218", 3)));
        // The chunk's own read is not the level's: it waits for nothing.
        assertEquals(List.of("the block filter reads the level 0 times, not 4"),
                EndFreezeShape.filterMisfits(filters("net/minecraft/class_2818", 4)));
        assertEquals(List.of("no method " + EndFreezeContract.BLOCK_FILTER), EndFreezeShape.filterMisfits(new ClassNode()));
    }

    private static ClassNode feature(int access, int opcode) {
        ClassNode feature = new ClassNode();
        MethodNode place = method(access, EndFreezeContract.PLACE);
        place.instructions.add(new InsnNode(opcode));
        feature.methods.add(place);
        return feature;
    }

    private static ClassNode piece(String mapMaker, int constructors) {
        ClassNode piece = new ClassNode();
        piece.name = "Piece";
        piece.fields.add(new FieldNode(0, EndFreezeContract.HEIGHTS, "Ljava/util/Map;", null, null));
        for (int added = 0; added < constructors; added++) {
            MethodNode constructor = method(0, "<init>()V");
            constructor.visitMethodInsn(Opcodes.INVOKESTATIC, "com/google/common/collect/Maps", "newMap", mapMaker, false);
            constructor.visitFieldInsn(Opcodes.PUTFIELD, piece.name, EndFreezeContract.HEIGHTS, "Ljava/util/Map;");
            piece.methods.add(constructor);
        }
        return piece;
    }

    private static ClassNode filters(String owner, int reads) {
        ClassNode filters = new ClassNode();
        MethodNode filter = method(Opcodes.ACC_STATIC, EndFreezeContract.BLOCK_FILTER);
        for (int read = 0; read < reads; read++) {
            filter.visitMethodInsn(Opcodes.INVOKEVIRTUAL, owner, "method_8320", "(Lnet/minecraft/class_2338;)Lnet/minecraft/class_2680;", false);
        }
        filters.methods.add(filter);
        return filters;
    }

    private static MethodNode method(int access, String selector) {
        int descriptor = selector.indexOf('(');
        return new MethodNode(access, selector.substring(0, descriptor), selector.substring(descriptor), null, null);
    }
}

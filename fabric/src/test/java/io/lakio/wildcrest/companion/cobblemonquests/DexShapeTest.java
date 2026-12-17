package io.lakio.wildcrest.companion.cobblemonquests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.lakio.wildcrest.companion.cobblemonquests.CobblemonQuestsContract.Site;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

/** The shape check on classes built here: Cobblemon's states under each version's names, and the reads counted. */
class DexShapeTest {

    private static final Site LISTENER = CobblemonQuestsContract.SITES.get(0);
    private static final String STATE = "L" + CobblemonQuestsContract.PROGRESS + ";";

    @Test
    void cobblemon18StatesFit() {
        assertEquals(List.of(), DexShape.progressMisfits(progress("UNREGISTERED", "SEEN", "OWNED")));
    }

    @Test
    void cobblemon17StatesDoNotFit() {
        // Cobblemon Quests reads these names as they are there: the patch would break what works.
        List<String> misfits = DexShape.progressMisfits(progress("NONE", "ENCOUNTERED", "CAUGHT"));
        assertEquals(4, misfits.size(), misfits.toString());
        assertTrue(misfits.contains(CobblemonQuestsContract.PROGRESS + " still has CAUGHT"), misfits.toString());
        assertTrue(misfits.contains(CobblemonQuestsContract.PROGRESS + " has no SEEN"), misfits.toString());
    }

    @Test
    void aStaticFieldThatIsNotAStateDoesNotCount() {
        ClassNode progress = progress("UNREGISTERED", "SEEN");
        progress.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL, "OWNED", STATE, null, null));
        assertEquals(List.of(CobblemonQuestsContract.PROGRESS + " has no OWNED"), DexShape.progressMisfits(progress));
    }

    @Test
    void theListenerAsReadFits() {
        assertEquals(List.of(), DexShape.siteMisfits(listener(1, 2), LISTENER));
    }

    @Test
    void eachCountThatDiffersIsNamed() {
        assertEquals(List.of(LISTENER.method() + " reads CAUGHT 0 times, not 1"), DexShape.siteMisfits(listener(0, 2), LISTENER));
        // A third read would be left unpatched, and stop the server as before.
        assertEquals(List.of(LISTENER.method() + " reads ENCOUNTERED 3 times, not 2"), DexShape.siteMisfits(listener(1, 3), LISTENER));
    }

    @Test
    void aWriteIsNotARead() {
        ClassNode listener = listener(0, 2);
        listener.methods.get(0).instructions.add(new FieldInsnNode(Opcodes.PUTSTATIC, CobblemonQuestsContract.PROGRESS, "CAUGHT", STATE));
        assertEquals(List.of(LISTENER.method() + " reads CAUGHT 0 times, not 1"), DexShape.siteMisfits(listener, LISTENER));
    }

    @Test
    void aMissingMethodDoesNotFit() {
        ClassNode listener = listener(1, 2);
        listener.methods.clear();
        assertEquals(List.of("no method " + LISTENER.method()), DexShape.siteMisfits(listener, LISTENER));
    }

    private static ClassNode progress(String... states) {
        ClassNode progress = new ClassNode();
        progress.name = CobblemonQuestsContract.PROGRESS;
        for (String state : states) {
            progress.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL | Opcodes.ACC_ENUM,
                    state, STATE, null, null));
        }
        return progress;
    }

    private static ClassNode listener(int caughtReads, int encounteredReads) {
        ClassNode listener = new ClassNode();
        listener.name = CobblemonQuestsContract.EVENT_HANDLER.replace('.', '/');
        String selector = LISTENER.method();
        String name = selector.substring(0, selector.indexOf('('));
        MethodNode method = new MethodNode(Opcodes.ACC_PRIVATE, name, selector.substring(name.length()), null, null);
        for (int read = 0; read < caughtReads; read++) {
            method.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC, CobblemonQuestsContract.PROGRESS, "CAUGHT", STATE));
        }
        for (int read = 0; read < encounteredReads; read++) {
            method.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC, CobblemonQuestsContract.PROGRESS, "ENCOUNTERED", STATE));
        }
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        listener.methods.add(method);
        return listener;
    }
}

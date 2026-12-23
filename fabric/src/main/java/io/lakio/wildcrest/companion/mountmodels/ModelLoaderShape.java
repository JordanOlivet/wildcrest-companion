package io.lakio.wildcrest.companion.mountmodels;

import java.util.List;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether Cobblemon's model loader has the shape the repair was written against (ADR-010), read from its bytecode. */
final class ModelLoaderShape {

    private ModelLoaderShape() {
    }

    /** What does not fit, one line each; empty when the mixin can apply. */
    static List<String> misfits(ClassNode loader) {
        for (MethodNode method : loader.methods) {
            if ((method.name + method.desc).equals(MountModelsContract.REGISTER_MODELS)) {
                int lists = 0;
                for (AbstractInsnNode instruction : method.instructions) {
                    if (instruction instanceof MethodInsnNode call
                            && ("L" + call.owner + ";" + call.name + call.desc).equals(MountModelsContract.LIST_MODELS)) {
                        lists++;
                    }
                }
                return lists == 1 ? List.of() : List.of("it lists the model files " + lists + " times, not once");
            }
        }
        return List.of("no method " + MountModelsContract.REGISTER_MODELS);
    }
}

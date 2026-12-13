package io.lakio.wildcrest.companion.attributes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Whether Mekanism Fabricated still cancels vanilla's gathering of an item's attribute modifiers, and still posts
 * its event first (ADR-007). Given back only then: a Mekanism that stopped cancelling runs the other mods' own
 * code again, and giving their modifiers a second time would double them.
 */
public final class MekanismShape {

    private MekanismShape() {
    }

    /** What does not fit, one line each; empty when the modifiers are to be given back. */
    public static List<String> misfits(ClassNode mixin, String mixinConfigJson) {
        List<String> misfits = new ArrayList<>();
        String configMisfit = configMisfit(mixinConfigJson);
        if (configMisfit != null) {
            misfits.add(configMisfit);
        }
        List<MethodNode> posters = mixin.methods.stream()
                .filter(method -> count(method, MekanismShape::isNewEvent) == 1 && count(method, MekanismShape::isPost) == 1).toList();
        for (String descriptor : MekanismContract.HANDLER_DESCRIPTORS) {
            List<MethodNode> handlers = mixin.methods.stream().filter(method -> method.desc.equals(descriptor)).toList();
            if (handlers.size() != 1) {
                misfits.add(handlers.size() + " handlers " + descriptor + ", not one");
                continue;
            }
            MethodNode handler = handlers.get(0);
            if (!cancellableAtHead(handler)) {
                misfits.add(handler.name + descriptor + " is not a cancellable injection at the head");
            }
            if (count(handler, MekanismShape::isCancel) != 1 || count(handler, MekanismShape::branches) != 0
                    || (handler.tryCatchBlocks != null && !handler.tryCatchBlocks.isEmpty())) {
                misfits.add(handler.name + descriptor + " does not cancel once on every path");
            }
            // The event must be posted by the handler itself, before it cancels: else nothing is there to listen to.
            if (count(handler, instruction -> callsOneOf(instruction, mixin.name, posters)) != 1) {
                misfits.add(handler.name + descriptor + " does not call once a method that makes and posts " + MekanismContract.EVENT);
            }
        }
        return misfits;
    }

    /** Why the configuration does not apply the mixin on both sides, or {@code null} when it does. */
    private static String configMisfit(String mixinConfigJson) {
        JsonElement mixins;
        try {
            JsonObject config = JsonParser.parseString(mixinConfigJson).getAsJsonObject();
            mixins = config.get("mixins");
        } catch (RuntimeException unreadable) {
            return MekanismContract.MIXIN_CONFIG + " cannot be read: " + unreadable.getMessage();
        }
        if (mixins instanceof JsonArray names) {
            for (JsonElement name : names) {
                if (name.isJsonPrimitive() && MekanismContract.MIXIN_NAME.equals(name.getAsString())) {
                    return null;
                }
            }
        }
        return MekanismContract.MIXIN_CONFIG + " does not list " + MekanismContract.MIXIN_NAME + " among its common mixins";
    }

    private static boolean cancellableAtHead(MethodNode handler) {
        List<AnnotationNode> annotations = new ArrayList<>();
        if (handler.visibleAnnotations != null) {
            annotations.addAll(handler.visibleAnnotations);
        }
        if (handler.invisibleAnnotations != null) {
            annotations.addAll(handler.invisibleAnnotations);
        }
        for (AnnotationNode annotation : annotations) {
            if (annotation.desc.equals(MekanismContract.INJECT)
                    && Boolean.TRUE.equals(value(annotation, "cancellable")) && atHead(value(annotation, "at"))) {
                return true;
            }
        }
        return false;
    }

    private static boolean atHead(Object at) {
        if (!(at instanceof List<?> points) || points.size() != 1 || !(points.get(0) instanceof AnnotationNode point)) {
            return false;
        }
        return "HEAD".equals(value(point, "value"));
    }

    private static Object value(AnnotationNode annotation, String key) {
        if (annotation.values == null) {
            return null;
        }
        for (int index = 0; index + 1 < annotation.values.size(); index += 2) {
            if (key.equals(annotation.values.get(index))) {
                return annotation.values.get(index + 1);
            }
        }
        return null;
    }

    private static int count(MethodNode method, java.util.function.Predicate<AbstractInsnNode> matches) {
        int found = 0;
        for (AbstractInsnNode instruction : method.instructions) {
            if (matches.test(instruction)) {
                found++;
            }
        }
        return found;
    }

    private static boolean branches(AbstractInsnNode instruction) {
        return instruction instanceof JumpInsnNode || instruction instanceof TableSwitchInsnNode || instruction instanceof LookupSwitchInsnNode;
    }

    private static boolean callsOneOf(AbstractInsnNode instruction, String owner, List<MethodNode> methods) {
        return instruction instanceof MethodInsnNode call && call.owner.equals(owner)
                && methods.stream().anyMatch(method -> method.name.equals(call.name) && method.desc.equals(call.desc));
    }

    private static boolean isCancel(AbstractInsnNode instruction) {
        return instruction instanceof MethodInsnNode call && call.owner.equals(MekanismContract.CALLBACK_INFO)
                && call.name.equals("cancel") && call.desc.equals("()V");
    }

    private static boolean isNewEvent(AbstractInsnNode instruction) {
        return instruction instanceof TypeInsnNode type && type.getOpcode() == Opcodes.NEW && type.desc.equals(MekanismContract.EVENT);
    }

    private static boolean isPost(AbstractInsnNode instruction) {
        return instruction instanceof MethodInsnNode call && call.owner.equals(MekanismContract.EVENT_BUS) && call.name.equals("post");
    }
}

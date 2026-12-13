package io.lakio.wildcrest.companion.attributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import mekanism.neoshim.neoforge.common.NeoForge;
import mekanism.neoshim.neoforge.event.ItemAttributeModifierEvent;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gives back the attribute modifiers Mekanism Fabricated's mixin cancels (ADR-007), by listening to the event it
 * posts before cancelling. Started at launch; does nothing without Mekanism, or once Mekanism no longer cancels.
 */
public final class AttributeRestoration {

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private AttributeRestoration() {
    }

    public static void start() {
        FabricLoader.getInstance().getModContainer(MekanismContract.MOD_ID).ifPresentOrElse(
                AttributeRestoration::startUnder,
                () -> LOG.info("Mekanism Fabricated is not loaded: no attribute modifier to give back"));
    }

    private static void startUnder(ModContainer mekanism) {
        String version = mekanism.getMetadata().getVersion().getFriendlyString();
        List<String> misfits;
        try {
            misfits = MekanismShape.misfits(readClass(mekanism, MekanismContract.MIXIN_CLASS + ".class"),
                    readText(mekanism, MekanismContract.MIXIN_CONFIG));
        } catch (IOException | RuntimeException unreadable) {
            LOG.warn("Mekanism Fabricated {}: cannot read its {}: no attribute modifier given back", version, MekanismContract.MIXIN_NAME, unreadable);
            return;
        }
        if (!misfits.isEmpty()) {
            LOG.warn("Mekanism Fabricated {} no longer has the shape this fix was written against ({}): no attribute modifier given back",
                    version, String.join("; ", misfits));
            return;
        }
        RestoredModifiers restored = new RestoredModifiers(sources());
        if (restored.sources().isEmpty()) {
            LOG.info("Mekanism Fabricated {} cancels attribute modifiers, but none of the mods this fix gives back is loaded", version);
            return;
        }
        GuardedListener<ItemAttributeModifierEvent> listener = new GuardedListener<>("Mekanism Fabricated " + version,
                event -> restored.addTo(event.getItemStack(), event::addModifier));
        try {
            NeoForge.EVENT_BUS.addListener(ItemAttributeModifierEvent.class, listener);
        } catch (LinkageError mismatch) {
            LOG.warn("Mekanism Fabricated {}'s event bus no longer matches what Wildcrest Companion was built against: no attribute modifier given back",
                    version, mismatch);
            return;
        }
        LOG.info("restoring the attribute modifiers that Mekanism Fabricated {} cancels: {}", version,
                String.join(", ", restored.sources().stream().map(ModifierSource::name).toList()));
    }

    /** Each source is named only when its mod is loaded: its class links to that mod's classes. */
    private static List<ModifierSource> sources() {
        FabricLoader loader = FabricLoader.getInstance();
        List<ModifierSource> sources = new ArrayList<>();
        if (loader.isModLoaded("tiered")) {
            sources.add(new TieredSource());
        }
        if (loader.isModLoaded("thermoo")) {
            sources.add(new ThermooSource());
        }
        if (loader.isModLoaded("eternal_starlight")) {
            sources.add(new EternalStarlightSource());
        }
        return sources;
    }

    private static ClassNode readClass(ModContainer mod, String file) throws IOException {
        ClassNode node = new ClassNode();
        try (InputStream bytes = Files.newInputStream(path(mod, file))) {
            new ClassReader(bytes).accept(node, 0);
        }
        return node;
    }

    private static String readText(ModContainer mod, String file) throws IOException {
        return Files.readString(path(mod, file), StandardCharsets.UTF_8);
    }

    private static Path path(ModContainer mod, String file) throws IOException {
        return mod.findPath(file).orElseThrow(() -> new IOException("no " + file + " in the mod"));
    }
}

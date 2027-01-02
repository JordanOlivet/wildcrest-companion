package dev.sterner.witchery.handler.vampire;

import net.minecraft.resources.ResourceLocation;

/** A stub of Witchery's vampire levels (ADR-017): what a level asks for. */
public final class VampireLeveling {

    private VampireLeveling() {
    }

    public static final class Requirement {

        public Requirement(ResourceLocation advancement, Integer halfVillagers, Integer nightCounter, Integer sunGrenades,
                           Integer blazesKilled, Integer villagesVisited, Integer trappedVillagers) {
            throw new AssertionError("a stub");
        }
    }
}

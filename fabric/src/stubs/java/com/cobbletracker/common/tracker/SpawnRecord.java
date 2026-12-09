package com.cobbletracker.common.tracker;

/**
 * Stub of CobbleTracker 1.2.1's spawn record (ADR-003): only the accessors Wildcrest Companion calls, with
 * their exact signatures. It never reaches the jar: at run time CobbleTracker's own class answers.
 */
public final class SpawnRecord {

    private SpawnRecord() {
    }

    public String species() {
        throw new UnsupportedOperationException("stub");
    }

    public String speciesId() {
        throw new UnsupportedOperationException("stub");
    }

    public String biome() {
        throw new UnsupportedOperationException("stub");
    }
}

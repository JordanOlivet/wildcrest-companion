package mekanism.neoshim.bus.api;

import java.util.function.Consumer;

/**
 * Stub of Mekanism Fabricated 10.7.19's event bus (ADR-007): only the call Wildcrest Companion makes, with its
 * exact signature. It never reaches the jar: at run time Mekanism's own class answers.
 */
public interface IEventBus {

    <T extends Event> void addListener(Class<T> eventType, Consumer<T> listener);
}

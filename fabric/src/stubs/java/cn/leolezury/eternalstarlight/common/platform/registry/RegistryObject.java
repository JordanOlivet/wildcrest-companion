package cn.leolezury.eternalstarlight.common.platform.registry;

import java.util.function.Supplier;

/**
 * Stub of Eternal Starlight 0.7.0's registered object (ADR-007): its shape only, read through {@link Supplier#get}.
 * It never reaches the jar: at run time Eternal Starlight's own interface answers.
 */
public interface RegistryObject<R, T extends R> extends Supplier<T> {
}

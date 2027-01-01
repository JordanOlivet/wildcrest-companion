package com.cobblemon.mod.common.entity.pokemon;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Stub of Cobblemon 1.8.4's Pokémon in the world (ADR-003, ADR-015): the members the patch of the despawn rule calls. */
public abstract class PokemonEntity extends Entity {

    protected PokemonEntity(EntityType<?> type, Level level) {
        super(type, level);
        throw new UnsupportedOperationException("stub");
    }

    public final Pokemon getPokemon() {
        throw new UnsupportedOperationException("stub");
    }

    public final int getTicksLived() {
        throw new UnsupportedOperationException("stub");
    }
}

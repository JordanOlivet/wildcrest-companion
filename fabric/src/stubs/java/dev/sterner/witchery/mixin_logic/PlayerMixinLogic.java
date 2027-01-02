package dev.sterner.witchery.mixin_logic;

import net.minecraft.world.entity.player.Player;

/** A stub of Witchery's rule on who wants to leave a mount (ADR-017). */
public final class PlayerMixinLogic {

    public static final PlayerMixinLogic INSTANCE = null;

    private PlayerMixinLogic() {
    }

    public boolean wantsStopRiding(boolean original, Player player) {
        throw new AssertionError("a stub");
    }
}

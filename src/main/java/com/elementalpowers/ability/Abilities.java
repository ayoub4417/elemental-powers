package com.elementalpowers.ability;

import net.minecraft.server.level.ServerPlayer;

/** Return true when the ability was used, which starts its cooldown. */
public interface Abilities {
    boolean primary(ServerPlayer p, int level);
    boolean secondary(ServerPlayer p, int level);
    default void passive(ServerPlayer p, int level) {}
}

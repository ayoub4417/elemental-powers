package com.elementalpowers.ability;

import static com.elementalpowers.ability.Effects.*;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class LightningAbilities implements Abilities {
    @Override public boolean primary(ServerPlayer p, int level) {
        Vec3 at = p.pick(12 + level * 6, 1f, false).getLocation();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level(p), EntitySpawnReason.TRIGGERED);
        if (bolt == null) return false;
        bolt.setPos(at.x, at.y, at.z);
        bolt.setVisualOnly(true);
        level(p).addFreshEntity(bolt);
        for (LivingEntity e : targets(p, at, 2 + level * 0.3)) damage(p, e, 5 + level * 2);
        return true;
    }
    @Override public boolean secondary(ServerPlayer p, int level) {
        burst(level(p), ParticleTypes.ELECTRIC_SPARK, p.position().add(0, 1, 0), 40, 0.5);
        return blink(p, 6 + level * 2);
    }
}

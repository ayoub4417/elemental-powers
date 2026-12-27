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

public class IceAbilities implements Abilities {
    @Override public boolean primary(ServerPlayer p, int level) {
        Vec3 at = p.pick(8 + level * 3, 1f, false).getLocation();
        burst(level(p), ParticleTypes.SNOWFLAKE, at, 60, 0.8);
        for (LivingEntity e : targets(p, at, 1.5 + level * 0.4)) {
            damage(p, e, 3 + level);
            effect(e, MobEffects.SLOWNESS, 40 + level * 20, 4);
            e.setTicksFrozen(200 + level * 40);
        }
        return true;
    }
    @Override public boolean secondary(ServerPlayer p, int level) {
        double r = 4 + level;
        burst(level(p), ParticleTypes.SNOWFLAKE, p.position(), 200, r / 2);
        for (LivingEntity e : targets(p, p.position(), r)) {
            damage(p, e, 2 + level);
            effect(e, MobEffects.SLOWNESS, 60 + level * 20, 2);
        }
        return true;
    }
}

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

public class WindAbilities implements Abilities {
    @Override public boolean primary(ServerPlayer p, int level) {
        burst(level(p), ParticleTypes.CLOUD, p.position().add(0, 1, 0), 60, 1.5);
        for (LivingEntity e : targets(p, p.position(), 4 + level)) {
            damage(p, e, 1 + level);
            push(e, p.position(), 1 + level * 0.25, 0.4);
        }
        return true;
    }
    @Override public boolean secondary(ServerPlayer p, int level) {
        effect(p, MobEffects.LEVITATION, 20 + level * 8, 4);
        effect(p, MobEffects.SLOW_FALLING, 120 + level * 40, 0);
        burst(level(p), ParticleTypes.CLOUD, p.position(), 40, 0.5);
        return true;
    }
}

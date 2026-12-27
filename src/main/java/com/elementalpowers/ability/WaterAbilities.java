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

public class WaterAbilities implements Abilities {
    @Override public void passive(ServerPlayer p, int level) {
        effect(p, MobEffects.WATER_BREATHING, 60, 0);
    }
    private boolean wave(ServerPlayer p, double range, float power, double strength) {
        Vec3 look = p.getLookAngle();
        for (int i = 1; i <= range; i++)
            burst(level(p), ParticleTypes.SPLASH, p.position().add(look.scale(i)).add(0, 1, 0), 30, 0.6);
        for (LivingEntity e : targets(p, p.position(), range)) {
            if (e.position().subtract(p.position()).normalize().dot(look) < 0.5) continue;
            e.clearFire();
            damage(p, e, power);
            push(e, p.position(), strength, 0.4);
        }
        return true;
    }
    @Override public boolean primary(ServerPlayer p, int level) {
        return wave(p, 5 + level, 2 + level, 0.8 + level * 0.15);
    }
    @Override public boolean secondary(ServerPlayer p, int level) {
        p.clearFire();
        return wave(p, 8 + level * 2, 4 + level * 2, 1.5 + level * 0.2);
    }
}

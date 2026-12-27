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

public class ShadowAbilities implements Abilities {
    @Override public boolean primary(ServerPlayer p, int level) {
        burst(level(p), ParticleTypes.LARGE_SMOKE, p.position().add(0, 1, 0), 40, 0.5);
        return blink(p, 6 + level * 2);
    }
    @Override public boolean secondary(ServerPlayer p, int level) {
        effect(p, MobEffects.INVISIBILITY, 100 + level * 40, 0);
        for (LivingEntity e : targets(p, p.position(), 3 + level)) {
            effect(e, MobEffects.DARKNESS, 80, 0);
            effect(e, MobEffects.WEAKNESS, 80 + level * 20, 0);
        }
        burst(level(p), ParticleTypes.LARGE_SMOKE, p.position().add(0, 1, 0), 100, 1.0);
        return true;
    }
}

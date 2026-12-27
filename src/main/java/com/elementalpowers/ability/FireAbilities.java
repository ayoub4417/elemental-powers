package com.elementalpowers.ability;

import static com.elementalpowers.ability.Effects.*;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * L1 fireball, fire immunity. L2 flame nova. L3 longer burn, bigger blast.
 * L4 triple fireball. L5 nova sends out three waves.
 * No blocks are broken or set alight.
 */
public class FireAbilities implements Abilities {
    @Override
    public void passive(ServerPlayer p, int level) {
        effect(p, MobEffects.FIRE_RESISTANCE, 60, 0);
        p.clearFire();
    }

    @Override
    public boolean primary(ServerPlayer p, int level) {
        launch(p, level, p.getLookAngle());
        if (level >= 4) {
            launch(p, level, p.getLookAngle().yRot(0.2f));
            launch(p, level, p.getLookAngle().yRot(-0.2f));
        }
        level(p).playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 1f);
        return true;
    }

    private void launch(ServerPlayer p, int level, Vec3 direction) {
        ServerLevel world = level(p);
        Vec3[] pos = {p.getEyePosition()};
        int[] life = {16 + level * 4};
        Vec3 step = direction.normalize().scale(1.2);
        Effects.schedule(() -> {
            if (p.isRemoved() || p.level() != world || !world.isLoaded(net.minecraft.core.BlockPos.containing(pos[0]))) return false;
            Vec3 next = pos[0].add(step);
            HitResult wall = world.clip(new ClipContext(pos[0], next, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, p));
            boolean hitWall = wall.getType() != HitResult.Type.MISS;
            pos[0] = hitWall ? wall.getLocation() : next;
            burst(world, ParticleTypes.FLAME, pos[0], 8, 0.12);
            burst(world, ParticleTypes.SMOKE, pos[0], 2, 0.1);
            if (hitWall || !targets(p, pos[0], 0.8).isEmpty() || --life[0] <= 0) {
                explode(p, level, pos[0]);
                return false;
            }
            return true;
        });
    }

    private void explode(ServerPlayer p, int level, Vec3 at) {
        ServerLevel world = level(p);
        burst(world, ParticleTypes.EXPLOSION, at, 3 + level, 0.6);
        burst(world, ParticleTypes.LAVA, at, 8 + level * 2, 0.4);
        world.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1.2f);
        for (LivingEntity e : targets(p, at, 2 + level * 0.5)) {
            e.igniteForSeconds(level >= 3 ? 6 : 3);
            damage(p, e, 4 + level * 2);
            push(e, at, 0.5, 0.25);
        }
    }

    @Override
    public boolean secondary(ServerPlayer p, int level) {
        ServerLevel world = level(p);
        Vec3 center = p.position();
        int waves = level >= 5 ? 3 : 1;
        int[] tick = {0};
        Effects.schedule(() -> {
            if (p.isRemoved() || p.level() != world) return false;
            int t = tick[0]++;
            if (t % 10 == 0) {
                double radius = 3 + level + (t / 10) * 2;
                for (int i = 0; i < 48; i++) {
                    double a = Math.PI * 2 * i / 48;
                    burst(world, ParticleTypes.FLAME, center.add(Math.cos(a) * radius, 0.3, Math.sin(a) * radius), 2, 0.1);
                }
                for (LivingEntity e : targets(p, center, radius)) {
                    e.igniteForSeconds(2 + level);
                    damage(p, e, 3 + level);
                    push(e, center, 0.8, 0.35);
                }
                world.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1f, 0.8f);
            }
            return t < (waves - 1) * 10;
        });
        return true;
    }
}

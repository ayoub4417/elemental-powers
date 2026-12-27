package com.elementalpowers.ability;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Shared helpers and a tiny per-tick scheduler for animations. */
public final class Effects {
    private static final List<BooleanSupplier> TASKS = new ArrayList<>();

    /** The task runs every tick until it returns false. */
    public static void schedule(BooleanSupplier task) { TASKS.add(task); }
    public static void tick() { TASKS.removeIf(t -> !t.getAsBoolean()); }
    public static void clear() { TASKS.clear(); }

    static ServerLevel level(ServerPlayer p) { return (ServerLevel) p.level(); }

    static List<LivingEntity> targets(ServerPlayer p, Vec3 center, double radius) {
        return level(p).getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                e -> e != p && e.isAlive() && !(e instanceof ArmorStand) && !e.isAlliedTo(p)
                        && (!(e instanceof Player other) || (!other.isCreative() && !other.isSpectator() && p.canHarmPlayer(other)))
                        && e.position().distanceTo(center) <= radius + 1);
    }

    static void damage(ServerPlayer p, LivingEntity target, float amount) {
        target.hurtServer(level(p), level(p).damageSources().indirectMagic(p, p), amount);
    }

    static void push(LivingEntity target, Vec3 from, double strength, double up) {
        Vec3 d = target.position().subtract(from).multiply(1, 0, 1).normalize().scale(strength);
        target.push(d.x, up, d.z);
        target.hurtMarked = true;
    }

    static void effect(LivingEntity e, Holder<MobEffect> type, int ticks, int amplifier) {
        e.addEffect(new MobEffectInstance(type, ticks, amplifier, false, false, true));
    }

    static void burst(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread) {
        level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread, spread, 0.05);
    }

    static boolean blink(ServerPlayer p, double range) {
        Vec3 look = p.getLookAngle();
        for (double d = range; d >= 2; d -= 0.5) {
            Vec3 move = look.scale(d);
            if (level(p).noCollision(p, p.getBoundingBox().move(move))) {
                Vec3 to = p.position().add(move);
                p.teleportTo(to.x, to.y, to.z);
                p.fallDistance = 0;
                return true;
            }
        }
        return false;
    }
}

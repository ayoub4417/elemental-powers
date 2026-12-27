package com.elementalpowers;

import com.elementalpowers.ability.Effects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ElementalPowers implements ModInitializer {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("elementalpowers", path);
    }

    public static final AttachmentType<ElementData> DATA = AttachmentRegistry.create(
            id("data"), b -> b.persistent(ElementData.CODEC).copyOnDeath());

    /** key = player + element + slot, value = server tick when ready */
    private static final Map<String, Integer> COOLDOWNS = new HashMap<>();

    public static ElementData data(ServerPlayer p) {
        return p.getAttachedOrElse(DATA, ElementData.EMPTY);
    }

    public static void sync(ServerPlayer p) {
        ElementData d = data(p);
        ServerPlayNetworking.send(p, new Network.Sync(d.selected(), d.xp()));
    }

    public static void gainXp(ServerPlayer p, int amount) {
        ElementData before = data(p);
        if (amount <= 0 || before.selected() < 0) return;
        ElementData after = before.addXp(amount);
        p.setAttached(DATA, after);
        int level = after.levelOf(after.selected());
        if (level > before.levelOf(before.selected())) {
            p.displayClientMessage(Component.literal(
                    Element.byId(after.selected()).title + " reached level " + level + "!"), false);
        }
        sync(p);
    }

    private static void cast(ServerPlayer p, int slot) {
        ElementData d = data(p);
        Element e = Element.byId(d.selected());
        if (e == null || slot < 0 || slot > 1 || !p.isAlive() || p.isSpectator()) return;
        int level = d.levelOf(d.selected());
        if (slot == 1 && level < 2) {
            p.displayClientMessage(Component.literal("Secondary ability unlocks at level 2"), true);
            return;
        }
        int now = p.level().getServer().getTickCount();
        String key = p.getUUID() + ":" + e + ":" + slot;
        int ready = COOLDOWNS.getOrDefault(key, 0);
        if (now < ready) {
            p.displayClientMessage(Component.literal("Cooldown: " + ((ready - now + 19) / 20) + "s"), true);
            return;
        }
        boolean used = slot == 0 ? e.abilities.primary(p, level) : e.abilities.secondary(p, level);
        if (used) COOLDOWNS.put(key, now + (slot == 0 ? 60 - level * 6 : 240 - level * 20));
    }

    @Override
    public void onInitialize() {
        Network.register();
        ServerPlayNetworking.registerGlobalReceiver(Network.Select.TYPE, (payload, ctx) -> {
            if (Element.byId(payload.element()) == null) return;
            ServerPlayer p = ctx.player();
            p.setAttached(DATA, data(p).select(payload.element()));
            sync(p);
        });
        ServerPlayNetworking.registerGlobalReceiver(Network.Cast.TYPE,
                (payload, ctx) -> cast(ctx.player(), payload.slot()));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sync(handler.getPlayer()));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> sync(newPlayer));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Effects.tick();
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                ElementData d = data(p);
                Element e = Element.byId(d.selected());
                if (e != null && p.isAlive()) e.abilities.passive(p, d.levelOf(d.selected()));
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            COOLDOWNS.clear();
            Effects.clear();
        });
    }
}

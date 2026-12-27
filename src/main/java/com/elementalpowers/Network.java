package com.elementalpowers;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import java.util.List;

public final class Network {
    /** client to server: pick an element */
    public record Select(int element) implements CustomPacketPayload {
        public static final Type<Select> TYPE = new Type<>(ElementalPowers.id("select"));
        public static final StreamCodec<ByteBuf, Select> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Select::element, Select::new);
        public Type<Select> type() { return TYPE; }
    }

    /** client to server: 0 = primary, 1 = secondary */
    public record Cast(int slot) implements CustomPacketPayload {
        public static final Type<Cast> TYPE = new Type<>(ElementalPowers.id("cast"));
        public static final StreamCodec<ByteBuf, Cast> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Cast::slot, Cast::new);
        public Type<Cast> type() { return TYPE; }
    }

    /** server to client: the player's own progress */
    public record Sync(int selected, List<Integer> xp) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(ElementalPowers.id("sync"));
        public static final StreamCodec<ByteBuf, Sync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sync::selected,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Sync::xp,
                Sync::new);
        public Type<Sync> type() { return TYPE; }
    }

    static void register() {
        PayloadTypeRegistry.playC2S().register(Select.TYPE, Select.CODEC);
        PayloadTypeRegistry.playC2S().register(Cast.TYPE, Cast.CODEC);
        PayloadTypeRegistry.playS2C().register(Sync.TYPE, Sync.CODEC);
    }
}

package com.elementalpowers.mixin;

import com.elementalpowers.ElementalPowers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerXpMixin {
    @Inject(method = "giveExperiencePoints", at = @At("HEAD"))
    private void elementalpowers$gain(int amount, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer p) ElementalPowers.gainXp(p, amount);
    }
}

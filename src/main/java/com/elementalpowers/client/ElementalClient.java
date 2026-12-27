package com.elementalpowers.client;

import com.elementalpowers.ElementData;
import com.elementalpowers.ElementalPowers;
import com.elementalpowers.Network;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ElementalClient implements ClientModInitializer {
    static ElementData data = ElementData.EMPTY;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(ElementalPowers.id("main"));
        KeyMapping menu = key("menu", GLFW.GLFW_KEY_G, category);
        KeyMapping primary = key("primary", GLFW.GLFW_KEY_R, category);
        KeyMapping secondary = key("secondary", GLFW.GLFW_KEY_V, category);

        ClientPlayNetworking.registerGlobalReceiver(Network.Sync.TYPE,
                (payload, ctx) -> data = new ElementData(payload.selected(), payload.xp()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> data = ElementData.EMPTY);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || !ClientPlayNetworking.canSend(Network.Cast.TYPE)) return;
            while (menu.consumeClick()) client.setScreen(new ElementScreen());
            while (primary.consumeClick()) ClientPlayNetworking.send(new Network.Cast(0));
            while (secondary.consumeClick()) ClientPlayNetworking.send(new Network.Cast(1));
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elementalpowers." + name, InputConstants.Type.KEYSYM, code, category));
    }
}

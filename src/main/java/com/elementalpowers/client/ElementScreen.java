package com.elementalpowers.client;

import com.elementalpowers.Element;
import com.elementalpowers.ElementData;
import com.elementalpowers.Network;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ElementScreen extends Screen {
    public ElementScreen() {
        super(Component.literal("Choose your element"));
    }

    @Override
    protected void init() {
        for (Element e : Element.values()) {
            int i = e.ordinal();
            int x = width / 2 - 155 + (i % 2) * 160;
            int y = height / 2 - 55 + (i / 2) * 26;
            addRenderableWidget(Button.builder(Component.literal(e.title),
                    b -> ClientPlayNetworking.send(new Network.Select(i))).bounds(x, y, 150, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 80, 0xFFFFFFFF);
        ElementData d = ElementalClient.data;
        Element e = Element.byId(d.selected());
        String status = "No element selected";
        if (e != null) {
            int level = d.levelOf(d.selected());
            int next = ElementData.nextThreshold(level);
            status = e.title + "  |  Level " + level + "  |  XP " + d.xpOf(d.selected()) + (next < 0 ? " (max)" : " / " + next);
        }
        g.drawCenteredString(font, status, width / 2, height / 2 + 36, 0xFFFFD866);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

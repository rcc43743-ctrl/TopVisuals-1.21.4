package com.solovisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.awt.Color;

public class VisualMenuScreen extends Screen {
    public VisualMenuScreen() {
        super(Text.literal("TopVisuals Menu"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2 - 80;
        int y = this.height / 2 - 55;

        addDrawableChild(ButtonWidget.builder(Text.literal("HUD: " + (SoloVisualsClient.hudEnabled ? "ON" : "OFF")), btn -> {
            SoloVisualsClient.hudEnabled = !SoloVisualsClient.hudEnabled;
            btn.setMessage(Text.literal("HUD: " + (SoloVisualsClient.hudEnabled ? "ON" : "OFF")));
        }).dimensions(cx, y, 160, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("FullBright: " + (SoloVisualsClient.fullBright ? "ON" : "OFF")), btn -> {
            SoloVisualsClient.fullBright = !SoloVisualsClient.fullBright;
            btn.setMessage(Text.literal("FullBright: " + (SoloVisualsClient.fullBright ? "ON" : "OFF")));
        }).dimensions(cx, y + 28, 160, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("JumpCircles: " + (SoloVisualsClient.jumpCircles ? "ON" : "OFF")), btn -> {
            SoloVisualsClient.jumpCircles = !SoloVisualsClient.jumpCircles;
            btn.setMessage(Text.literal("JumpCircles: " + (SoloVisualsClient.jumpCircles ? "ON" : "OFF")));
        }).dimensions(cx, y + 56, 160, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Сменить цвет"), btn -> {
            SoloVisualsClient.accentColor = Color.HSBtoRGB((float) Math.random(), 0.75f, 1.0f);
        }).dimensions(cx, y + 84, 160, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, "TopVisuals 1.21.4", this.width / 2, this.height / 2 - 75, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}

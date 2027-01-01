package com.solovisuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SoloVisualsClient implements ClientModInitializer {
    public static boolean hudEnabled = true;
    public static boolean fullBright = true;
    public static boolean jumpCircles = true;
    public static int accentColor = new Color(165, 95, 255).getRGB();

    private static KeyBinding menuKey;
    private static boolean wasOnGround = true;
    private static final List<JumpCircle> circles = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.solovisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "TopVisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (menuKey.wasPressed()) {
                client.setScreen(new VisualMenuScreen());
            }

            if (fullBright) {
                client.options.getGamma().setValue(16.0);
            }

            if (jumpCircles) {
                boolean onGround = client.player.isOnGround();
                if (wasOnGround && !onGround && client.player.getVelocity().y > 0.05) {
                    circles.add(new JumpCircle(client.player.getPos(), System.currentTimeMillis()));
                }
                wasOnGround = onGround;
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            if (!hudEnabled) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;

            String text = "TopVisuals | FPS: " + mc.getCurrentFps();
            int width = mc.textRenderer.getWidth(text) + 10;
            context.fill(6, 6, 6 + width, 20, 0x90101015);
            context.fill(6, 6, 8, 20, accentColor);
            context.drawTextWithShadow(mc.textRenderer, text, 11, 9, 0xFFFFFF);
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (!jumpCircles || circles.isEmpty()) return;
            MatrixStack matrices = context.matrixStack();
            Vec3d cam = context.camera().getPos();

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);

            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            long now = System.currentTimeMillis();

            Iterator<JumpCircle> it = circles.iterator();
            while (it.hasNext()) {
                JumpCircle c = it.next();
                float progress = (now - c.time) / 900f;
                if (progress >= 1f) {
                    it.remove();
                    continue;
                }
                float radius = 0.2f + progress * 1.4f;
                int alpha = (int) ((1f - progress) * 200);
                int r = (accentColor >> 16) & 0xFF;
                int g = (accentColor >> 8) & 0xFF;

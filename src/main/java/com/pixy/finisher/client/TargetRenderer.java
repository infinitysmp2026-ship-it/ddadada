package com.pixy.finisher.client;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** World-space target indicator: a pulsing purple outline around the target plus a bobbing marker above it. */
public final class TargetRenderer {
    private TargetRenderer() {
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || context.consumers() == null || FinisherClientState.local() != null) {
            return;
        }
        AbstractClientPlayerEntity target = Targeting.current(mc);
        if (target == null) {
            return;
        }
        float partial = FinisherClientState.partial();
        float time = FinisherClientState.tick + partial;
        float pulse = 0.5f + 0.5f * MathHelper.sin(time * 0.2f);

        Vec3d cam = context.camera().getPos();
        Vec3d pos = target.getLerpedPos(partial);
        MatrixStack matrices = context.matrixStack();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

        matrices.push();
        matrices.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);

        double grow = 0.10 + 0.04 * pulse;
        double hw = target.getWidth() / 2.0 + grow;
        double hh = target.getHeight() + grow;
        WorldRenderer.drawBox(matrices, lines, -hw, -grow, -hw, hw, hh, hw,
                0.70f, 0.25f, 1.0f, 0.65f + 0.35f * pulse);

        // Bobbing marker above the head.
        double bob = 0.12 * MathHelper.sin(time * 0.15f);
        double my = target.getHeight() + 0.55 + bob;
        double r = 0.11;
        WorldRenderer.drawBox(matrices, lines, -r, my - r, -r, r, my + r, r, 0.85f, 0.45f, 1.0f, 1.0f);

        matrices.pop();
    }
}

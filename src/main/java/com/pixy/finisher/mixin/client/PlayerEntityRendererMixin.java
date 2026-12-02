package com.pixy.finisher.mixin.client;

import com.pixy.finisher.client.ClientSession;
import com.pixy.finisher.client.FinisherAnimator;
import com.pixy.finisher.client.FinisherClientState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tilts the whole target body backwards (flight and knockout) by rotating the render matrix about the feet,
 * around the horizontal axis perpendicular to the launch direction. The head always leads the flight.
 */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Unique
    private boolean pixy$pushed;

    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"))
    private void pixy$beginTilt(AbstractClientPlayerEntity player, float yaw, float tickDelta, MatrixStack matrices,
                                VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        this.pixy$pushed = false;
        ClientSession session = FinisherClientState.byEntity(player.getId());
        if (session == null || session.targetId != player.getId()) {
            return;
        }
        float tilt = FinisherAnimator.tilt(session, FinisherClientState.partial());
        if (tilt < 0.5f) {
            return;
        }
        float dirX = session.dirX;
        float dirZ = session.dirZ;
        float k = MathHelper.sin(tilt * MathHelper.RADIANS_PER_DEGREE);

        matrices.push();
        this.pixy$pushed = true;
        // Lift slightly so the body rests on, not in, the ground when lying down.
        matrices.translate(0.0, 0.13 * k, 0.0);
        matrices.multiply(RotationAxis.of(new Vector3f(dirZ, 0.0f, -dirX)).rotationDegrees(tilt));
    }

    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("RETURN"))
    private void pixy$endTilt(AbstractClientPlayerEntity player, float yaw, float tickDelta, MatrixStack matrices,
                              VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        if (this.pixy$pushed) {
            matrices.pop();
            this.pixy$pushed = false;
        }
    }
}

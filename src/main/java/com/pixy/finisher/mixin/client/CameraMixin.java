package com.pixy.finisher.mixin.client;

import com.pixy.finisher.client.CameraEffects;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies camera shake and cinematic sway as rotation offsets after vanilla positioned the camera. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private float yaw;
    @Shadow
    private float pitch;

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void pixy$shake(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView,
                            float tickDelta, CallbackInfo ci) {
        if (!CameraEffects.active()) {
            return;
        }
        float newYaw = this.yaw + CameraEffects.yawOffset(tickDelta);
        float newPitch = MathHelper.clamp(this.pitch + CameraEffects.pitchOffset(tickDelta), -90.0f, 90.0f);
        this.setRotation(newYaw, newPitch);
    }
}

package com.pixy.finisher.mixin.client;

import com.pixy.finisher.client.ClientSession;
import com.pixy.finisher.client.FinisherAnimator;
import com.pixy.finisher.client.FinisherClientState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the custom finisher pose after vanilla has finished posing the player model. */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void pixy$finisherPose(LivingEntity entity, float limbAngle, float limbDistance,
                                   float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        ClientSession session = FinisherClientState.byEntity(entity.getId());
        if (session == null) {
            return;
        }
        FinisherAnimator.apply((PlayerEntityModel<?>) (Object) this, session,
                session.roleOf(entity.getId()), FinisherClientState.partial());
    }
}

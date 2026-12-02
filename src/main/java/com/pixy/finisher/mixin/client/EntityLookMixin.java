package com.pixy.finisher.mixin.client;

import com.pixy.finisher.client.FinisherClientState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ignores mouse look for the local attacker while the finisher script steers their facing. */
@Mixin(Entity.class)
public abstract class EntityLookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void pixy$lockLook(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (FinisherClientState.shouldLockLook((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}

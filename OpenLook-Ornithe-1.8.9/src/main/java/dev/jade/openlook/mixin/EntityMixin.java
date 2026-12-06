package dev.jade.openlook.mixin;

import dev.jade.openlook.client.FreeLookRuntime;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures mouse-driven player rotation locally while freelook is active. */
@Pseudo
@Mixin(targets = "net.minecraft.entity.Entity")
public abstract class EntityMixin {
    @Inject(method = {"turn(FF)V", "func_70082_c(FF)V"},
            at = @At("HEAD"), cancellable = true, require = 0)
    private void openlook$captureTurn(float mouseYaw, float mousePitch, CallbackInfo callback) {
        FreeLookRuntime runtime = FreeLookRuntime.get();
        if (runtime != null && runtime.consumeTurn(this, mouseYaw, mousePitch)) {
            callback.cancel();
        }
    }
}

package dev.jade.openlook.mixin;

import dev.jade.openlook.client.FreeLookRuntime;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Render hooks for the 1.8.9 camera renderer. The primary target is Feather's
 * GameRenderer; alternate method names cover the names used by related 1.8.9
 * mappings where possible. Injection is fail-open so a mismatched renderer
 * never prevents OneClient from starting.
 */
@Pseudo
@Mixin(targets = "net.minecraft.client.render.GameRenderer")
public abstract class GameRendererMixin {
    @Inject(method = {"updateCameraAndRender(FJ)V", "render(FJ)V", "func_181560_a(FJ)V"},
            at = @At("HEAD"), require = 0)
    private void openlook$onFrame(float partialTicks, long finishTimeNano, CallbackInfo callback) {
        FreeLookRuntime runtime = FreeLookRuntime.get();
        if (runtime != null) runtime.tick(this);
    }

    @Inject(method = {"orientCamera(F)V", "setupCamera(F)V", "func_78467_g(F)V"},
            at = @At("HEAD"), require = 0)
    private void openlook$beginCamera(float partialTicks, CallbackInfo callback) {
        FreeLookRuntime runtime = FreeLookRuntime.get();
        if (runtime != null) {
            // Fallback tick also covers mapping variants without the frame method name above.
            runtime.tick(this);
            runtime.beginCamera(this);
        }
    }

    @Inject(method = {"orientCamera(F)V", "setupCamera(F)V", "func_78467_g(F)V"},
            at = @At("RETURN"), require = 0)
    private void openlook$endCamera(float partialTicks, CallbackInfo callback) {
        FreeLookRuntime runtime = FreeLookRuntime.get();
        if (runtime != null) runtime.endCamera();
    }
}

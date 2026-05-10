package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.module.modules.movement.Zoom;
import net.aevyx.client.module.modules.render.ParticleLimiter;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyReturnValue;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks GameRenderer to:
 *   1. Modify the field-of-view for the Zoom module.
 *   2. Reset per-frame counters (ParticleLimiter) at frame start.
 */
@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    /** Intercept FOV calculation and let Zoom override it. */
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private double modifyFov(double original) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return original;

        Zoom zoom = (Zoom) client.getModuleManager().getModule("Zoom");
        if (zoom == null || !zoom.isEnabled()) return original;

        return zoom.getModifiedFov((float) original);
    }

    /** Reset per-frame state at the start of each render call. */
    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        // Reset particle limiter counter
        ParticleLimiter pl = (ParticleLimiter) client.getModuleManager().getModule("Particle Limiter");
        if (pl != null) pl.onFrameStart();
    }
}

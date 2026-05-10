package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.module.modules.render.ParticleLimiter;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks ParticleManager.addParticle() to allow ParticleLimiter
 * to cap per-frame particle spawn count.
 */
@Mixin(ParticleManager.class)
public class MixinParticleManager {

    @Inject(
        method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onAddParticle(
            ParticleEffect parameters,
            double x, double y, double z,
            double velocityX, double velocityY, double velocityZ,
            CallbackInfo ci) {

        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        ParticleLimiter pl = (ParticleLimiter) client.getModuleManager().getModule("Particle Limiter");
        if (pl != null && pl.shouldSkipParticle(parameters)) {
            ci.cancel();
        }
    }
}

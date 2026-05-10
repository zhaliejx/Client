package net.aevyx.client.module.modules.render;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;

/**
 * Particle Limiter — reduces particles beyond a configurable threshold.
 * The mixin intercepts ParticleManager.addParticle() and skips when over the cap.
 *
 * Critical FPS optimizer on servers with explosions, potions, and fireworks.
 */
public class ParticleLimiter extends Module {

    public final Setting<Integer> maxParticles;
    public final Setting<Boolean> keepCombat;
    public final Setting<Boolean> keepBlood;

    private int frameParticleCount = 0;

    public ParticleLimiter() {
        super("Particle Limiter", "Caps particle count per frame for FPS.", Category.RENDER);
        maxParticles = addSetting(Setting.ofInt("Max Particles", "Particles allowed per frame.", 100, 10, 500));
        keepCombat   = addSetting(Setting.ofBool("Keep Combat", "Never skip hit/crit particles.", true));
        keepBlood    = addSetting(Setting.ofBool("Keep Damage", "Never skip damage indicators.", true));
        setEnabled(true);
    }

    /**
     * Called by MixinParticleManager for each particle spawn attempt.
     * Returns true if the particle should be SKIPPED.
     */
    public boolean shouldSkipParticle(net.minecraft.particle.ParticleEffect effect) {
        if (!isEnabled()) return false;

        // Never skip important combat particles
        if (keepCombat.getValue()) {
            String id = effect.getType().toString();
            if (id.contains("crit") || id.contains("hit") || id.contains("sweep")) return false;
        }

        if (frameParticleCount >= maxParticles.getValue()) return true;
        frameParticleCount++;
        return false;
    }

    /** Reset counter each frame — called by MixinGameRenderer. */
    public void onFrameStart() {
        frameParticleCount = 0;
    }

    public int getFrameParticleCount() { return frameParticleCount; }
}

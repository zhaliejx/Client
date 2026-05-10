package net.aevyx.client.module.modules.pvp;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;

/**
 * Block Hit — restores the 1.8-style "punch while blocking" animation.
 * When the player right-clicks (block) and left-clicks simultaneously,
 * the arm still plays an attack swing animation.
 *
 * Legitimate: visual only, no game mechanic changes, no packet tricks.
 * MixinGameRenderer reads getArmSwing() to inject the tilt.
 */
public class BlockHit extends Module {

    public final Setting<Double> swingIntensity;

    private float swingProgress = 0f;
    private boolean swinging    = false;

    public BlockHit() {
        super("Block Hit", "Show arm swing animation while blocking (1.8 style).", Category.PVP);
        swingIntensity = addSetting(Setting.ofDouble("Intensity", "How far the arm swings.", 1.0, 0.1, 2.0));
        setEnabled(true);
    }

    /** Called by mixin when player attacks while holding a shield/blocking item. */
    public void triggerSwing() {
        swingProgress = 0f;
        swinging      = true;
    }

    @Override
    public void onTick() {
        if (swinging) {
            swingProgress += 0.15f;
            if (swingProgress >= 1f) {
                swingProgress = 0f;
                swinging = false;
            }
        }
    }

    /** Returns 0-1 arm swing progress for use in renderer. */
    public float getArmSwing() {
        if (!swinging) return 0f;
        return swingProgress * (float) swingIntensity.getValue().doubleValue();
    }

    public boolean isSwinging() { return swinging; }
}

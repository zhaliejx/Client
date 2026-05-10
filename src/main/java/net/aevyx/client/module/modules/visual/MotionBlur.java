package net.aevyx.client.module.modules.visual;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;

/**
 * Motion Blur — applies a temporal accumulation blur to the game framebuffer.
 * Uses a persistent texture + OpenGL blending (no post-process chain required).
 *
 * Implementation:
 *   1. After the world renders, blit the last frame's texture over the current with low alpha.
 *   2. Store the current frame as the "last frame" texture.
 *
 * Performance cost is minimal — one texture blit per frame.
 */
public class MotionBlur extends Module {

    public final Setting<Double>  strength;
    public final Setting<Boolean> menuBlur;

    public MotionBlur() {
        super("Motion Blur", "Temporal motion blur for smoother camera feel.", Category.VISUAL);
        strength  = addSetting(Setting.ofDouble("Strength",   "Blur intensity (lower = more blur).", 0.5, 0.1, 0.95));
        menuBlur  = addSetting(Setting.ofBool("GUI Blur",     "Apply blur when a screen is open.",   false));
        setEnabled(false);
    }

    /**
     * Returns the alpha value used when blending the previous frame.
     * Lower = stronger blur (more of the old frame bleeds through).
     * The mixin uses this in glBlendFunc to weight the accumulation.
     */
    public float getBlendAlpha() {
        return (float) strength.getValue().doubleValue();
    }

    public boolean applyToGui() { return menuBlur.getValue(); }
}

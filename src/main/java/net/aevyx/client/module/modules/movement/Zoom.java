package net.aevyx.client.module.modules.movement;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * Zoom — smooth cinematic zoom (like OptiFine's default zoom).
 * Hooks into the FOV calculation via MixinGameRenderer.
 * No packet manipulation — purely a client-side FOV change.
 */
public class Zoom extends Module {

    public final Setting<Double> zoomFov;
    public final Setting<Boolean> smoothZoom;
    public final Setting<Boolean> scrollZoom;
    public final Setting<Double>  smoothSpeed;

    private double currentFov    = 70.0;
    private double targetFov     = 70.0;
    private boolean zoomActive   = false;
    private double scrollZoomFov = 30.0;

    public Zoom() {
        super("Zoom", "Smooth cinematic zoom (C key by default).", Category.MOVEMENT);
        zoomFov     = addSetting(Setting.ofDouble("Zoom FOV",    "Target FOV when zoomed.", 15.0, 1.0, 45.0));
        smoothZoom  = addSetting(Setting.ofBool("Smooth Zoom",   "Smooth in/out animation.",  true));
        scrollZoom  = addSetting(Setting.ofBool("Scroll Zoom",   "Scroll wheel adjusts zoom.", true));
        smoothSpeed = addSetting(Setting.ofDouble("Smooth Speed", "Zoom interpolation speed.",  0.15, 0.01, 1.0));

        setEnabled(true);
        setKeyBind(GLFW.GLFW_KEY_C);
    }

    /** Called by MixinGameRenderer.getFov() injection — returns modified FOV. */
    public float getModifiedFov(float originalFov) {
        if (!isEnabled() || !zoomActive) {
            // Smoothly return to normal
            if (smoothZoom.getValue()) {
                currentFov += (originalFov - currentFov) * 0.3;
                return (float) currentFov;
            }
            return originalFov;
        }

        targetFov = scrollZoom.getValue() ? scrollZoomFov : zoomFov.getValue();

        if (smoothZoom.getValue()) {
            currentFov += (targetFov - currentFov) * smoothSpeed.getValue();
        } else {
            currentFov = targetFov;
        }

        return (float) currentFov;
    }

    /** Called by mouse scroll event when zoom is active. */
    public void onScroll(double delta) {
        if (!zoomActive || !scrollZoom.getValue()) return;
        scrollZoomFov = Math.max(1.0, Math.min(70.0, scrollZoomFov - delta * 2.0));
    }

    /** Toggle — pressed = active, released = inactive. */
    public void setZoomActive(boolean active) {
        this.zoomActive = active;
        if (!active) scrollZoomFov = zoomFov.getValue(); // reset scroll
    }

    public boolean isZoomActive() { return zoomActive; }

    // Override toggle: Zoom is held, not toggled on/off
    @Override
    public void toggle() { /* handled by key held state in mixin */ }
}

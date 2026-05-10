package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

/**
 * FPS Counter — displays current frames per second.
 * Reads directly from Minecraft's internal getCurrentFps().
 */
public class FpsCounter extends Module {

    public final Setting<Boolean> showAverage;
    public final Setting<String>  suffix;

    // HUD position (pixels from top-left)
    public int hudX = 5;
    public int hudY = 5;

    private int  currentFps   = 0;
    private long lastUpdate   = 0;
    private int  sampleSum    = 0;
    private int  sampleCount  = 0;
    private int  averageFps   = 0;

    public FpsCounter() {
        super("FPS Counter", "Displays your current FPS.", Category.HUD);

        showAverage = addSetting(Setting.ofBool("Show Average", "Show a rolling average FPS.", false));
        suffix      = addSetting(Setting.ofString("Suffix", "Text appended after the number.", " FPS"));

        setEnabled(true); // on by default
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        currentFps = mc.getCurrentFps();

        // Rolling 20-tick average
        sampleSum   += currentFps;
        sampleCount++;
        if (sampleCount >= 20) {
            averageFps  = sampleSum / sampleCount;
            sampleSum   = 0;
            sampleCount = 0;
        }
    }

    /** Called by HudRenderer to get display text. */
    public String getDisplayText() {
        int fps = showAverage.getValue() ? averageFps : currentFps;
        return fps + suffix.getValue();
    }

    /** Color-code FPS: green ≥ 120, yellow ≥ 60, red < 60. */
    public int getFpsColor() {
        if (currentFps >= 120) return 0xFF55FF55;
        if (currentFps >= 60)  return 0xFFFFFF55;
        return 0xFFFF5555;
    }
}

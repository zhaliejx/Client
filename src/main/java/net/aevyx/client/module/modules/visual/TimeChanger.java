package net.aevyx.client.module.modules.visual;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

/**
 * Time Changer — overrides the client-side sky/light rendering time.
 * Purely cosmetic: the server's actual time is unchanged.
 * Great for PvP visibility (force daytime) or aesthetics.
 */
public class TimeChanger extends Module {

    public final Setting<Integer> time;

    // Preset times
    public static final int DAWN    = 0;
    public static final int NOON    = 6000;
    public static final int SUNSET  = 12000;
    public static final int NIGHT   = 18000;

    public TimeChanger() {
        super("Time Changer", "Override client-side sky time (cosmetic only).", Category.VISUAL);
        time = addSetting(Setting.ofInt("Time", "World time ticks (0=dawn, 6000=noon, 18000=night).", NOON, 0, 24000));
        setEnabled(false);
    }

    /**
     * Returns the time to use for sky rendering.
     * Called by MixinWorldRenderer when this module is enabled.
     * -1 = use real server time.
     */
    public long getOverrideTime() {
        if (!isEnabled()) return -1L;
        return time.getValue();
    }

    // Convenience setters for GUI presets
    public void setDawn()   { time.setValue(DAWN);   }
    public void setNoon()   { time.setValue(NOON);   }
    public void setSunset() { time.setValue(SUNSET); }
    public void setNight()  { time.setValue(NIGHT);  }
}

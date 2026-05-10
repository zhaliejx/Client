package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;

/**
 * Combo Counter — tracks consecutive hits on an enemy without taking damage.
 * Populated by the HitColor mixin which fires on entity hurt events.
 * Resets when the local player takes damage.
 */
public class ComboCounter extends Module {

    public final Setting<Integer> resetDelay;

    public int hudX = 5;
    public int hudY = 220;

    private int  combo     = 0;
    private int  bestCombo = 0;
    private long lastHit   = 0;

    public ComboCounter() {
        super("Combo Counter", "Tracks hit combos in PvP.", Category.HUD);
        resetDelay = addSetting(Setting.ofInt("Reset Delay", "Seconds without hitting to reset combo.", 3, 1, 10));
        setEnabled(true);
    }

    @Override
    public void onTick() {
        // Auto-reset if no hits within resetDelay seconds
        long now = System.currentTimeMillis();
        if (combo > 0 && now - lastHit > resetDelay.getValue() * 1000L) {
            combo = 0;
        }
    }

    /** Called by mixin when player lands a hit on an entity. */
    public void onHitLanded() {
        combo++;
        lastHit = System.currentTimeMillis();
        if (combo > bestCombo) bestCombo = combo;
    }

    /** Called by mixin when local player takes damage — resets combo. */
    public void onPlayerDamaged() {
        combo = 0;
    }

    public int  getCombo()     { return combo;     }
    public int  getBestCombo() { return bestCombo; }

    /** ARGB: ramps from white → yellow → orange → red as combo grows. */
    public int getComboColor() {
        if (combo < 5)  return 0xFFFFFFFF;
        if (combo < 10) return 0xFFFFFF55;
        if (combo < 20) return 0xFFFFAA00;
        return 0xFFFF5555;
    }

    public String getDisplayText() {
        if (combo <= 0) return "";
        return combo + "x Combo";
    }
}

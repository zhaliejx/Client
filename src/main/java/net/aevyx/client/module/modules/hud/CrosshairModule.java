package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;

/**
 * Crosshair Module — replaces the vanilla crosshair with a fully custom one.
 *
 * Supports:
 *   - Multiple crosshair styles (Cross, Dot, Circle, Arrow, Custom)
 *   - RGB color + opacity
 *   - Dynamic expansion on movement/attack
 *   - Thickness and size controls
 *   - Gap control (center gap between lines)
 */
public class CrosshairModule extends Module {

    public enum Style { CROSS, DOT, CIRCLE, ARROW, PLUS }

    public final Setting<Integer> red;
    public final Setting<Integer> green;
    public final Setting<Integer> blue;
    public final Setting<Integer> opacity;
    public final Setting<Integer> size;
    public final Setting<Integer> thickness;
    public final Setting<Integer> gap;
    public final Setting<Boolean> dynamicExpand;
    public final Setting<Boolean> outlineEnabled;

    private Style style = Style.CROSS;

    // Dynamic expansion state — driven by mixin on attack/move
    private float expandAmount = 0f;

    public CrosshairModule() {
        super("Crosshair", "Custom crosshair with full style control.", Category.HUD);

        red            = addSetting(Setting.ofInt("Red",       "Red channel.",         255, 0, 255));
        green          = addSetting(Setting.ofInt("Green",     "Green channel.",        255, 0, 255));
        blue           = addSetting(Setting.ofInt("Blue",      "Blue channel.",         255, 0, 255));
        opacity        = addSetting(Setting.ofInt("Opacity",   "Crosshair opacity.",    220, 0, 255));
        size           = addSetting(Setting.ofInt("Size",      "Crosshair arm length.", 6,   1, 20));
        thickness      = addSetting(Setting.ofInt("Thickness", "Line thickness.",        1,   1, 5));
        gap            = addSetting(Setting.ofInt("Gap",       "Center gap size.",       3,   0, 10));
        dynamicExpand  = addSetting(Setting.ofBool("Dynamic",  "Expand on shoot/move.", true));
        outlineEnabled = addSetting(Setting.ofBool("Outline",  "Dark outline.",         false));

        setEnabled(false); // disabled = use vanilla crosshair
    }

    /** Called by mixin on attack to trigger dynamic expansion. */
    public void onAttack() {
        if (dynamicExpand.getValue()) expandAmount = 4f;
    }

    @Override
    public void onTick() {
        // Decay the expansion back to 0
        if (expandAmount > 0f) {
            expandAmount = Math.max(0f, expandAmount - 0.5f);
        }
    }

    public int   getArgbColor()    { return (opacity.getValue() << 24) | (red.getValue() << 16) | (green.getValue() << 8) | blue.getValue(); }
    public int   getOutlineColor() { return (opacity.getValue() << 24); } // black with same alpha
    public float getExpandAmount() { return expandAmount; }
    public Style getStyle()        { return style;        }
    public void  setStyle(Style s) { this.style = s;      }
}

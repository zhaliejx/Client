package net.aevyx.client.module.modules.render;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

/**
 * Fullbright — forces maximum gamma so everything is fully lit.
 * Legitimate: only changes the gamma option, not the lighting engine.
 * Restores the previous gamma value when disabled.
 */
public class Fullbright extends Module {

    public final Setting<Double> gammaLevel;

    private double savedGamma = 1.0;

    public Fullbright() {
        super("Fullbright", "Removes darkness / cave darkness effect.", Category.RENDER);
        gammaLevel = addSetting(Setting.ofDouble("Gamma", "Gamma multiplier.", 16.0, 1.0, 100.0));
        setEnabled(false);
    }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            savedGamma = mc.options.getGamma().getValue();
            mc.options.getGamma().setValue(gammaLevel.getValue());
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) {
            mc.options.getGamma().setValue(savedGamma);
        }
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options == null) return;
        double current = mc.options.getGamma().getValue();
        // Keep forcing gamma if user hasn't manually changed it
        if (Math.abs(current - gammaLevel.getValue()) > 0.01) {
            savedGamma = current; // user changed it; respect that
        }
        mc.options.getGamma().setValue(gammaLevel.getValue());
    }
}

package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Potion HUD — lists active status effects with duration and amplifier.
 * Renders as a compact stack of effect icons + time remaining.
 */
public class PotionHud extends Module {

    public final Setting<Boolean> showAmplifier;
    public final Setting<Boolean> showTimer;
    public final Setting<Boolean> showIcon;

    public int hudX = 5;
    public int hudY = 50;

    public final List<StatusEffectInstance> activeEffects = new ArrayList<>();

    public PotionHud() {
        super("Potion HUD", "Shows active potion effects and durations.", Category.HUD);
        showAmplifier = addSetting(Setting.ofBool("Amplifier", "Show effect level (e.g. II).", true));
        showTimer     = addSetting(Setting.ofBool("Timer",     "Show time remaining.",          true));
        showIcon      = addSetting(Setting.ofBool("Icons",     "Show effect icons.",            true));
        setEnabled(true);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        activeEffects.clear();
        if (mc.player == null) return;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        activeEffects.addAll(effects);
        // Sort: beneficial first, then harmful
        activeEffects.sort((a, b) -> {
            boolean ab = a.getEffectType().value().isBeneficial();
            boolean bb = b.getEffectType().value().isBeneficial();
            if (ab && !bb) return -1;
            if (!ab && bb) return 1;
            return Integer.compare(b.getDuration(), a.getDuration());
        });
    }

    /** Converts ticks remaining to a readable string like "1:23". */
    public static String formatDuration(int ticks) {
        int seconds = ticks / 20;
        int mins    = seconds / 60;
        int secs    = seconds % 60;
        return String.format("%d:%02d", mins, secs);
    }

    /** ARGB color for a status effect — beneficial = blue-green, harmful = red. */
    public static int effectColor(StatusEffectInstance e) {
        return e.getEffectType().value().isBeneficial() ? 0xFF55FFFF : 0xFFFF5555;
    }
}

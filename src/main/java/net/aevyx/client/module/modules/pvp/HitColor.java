package net.aevyx.client.module.modules.pvp;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.entity.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hit Color — briefly tints entities when they take damage.
 * More visible than vanilla's default red flash; fully configurable.
 *
 * Tracks which entities were recently hurt + flash progress.
 * MixinEntityRenderer reads this to inject a color overlay.
 */
public class HitColor extends Module {

    public final Setting<Integer> red;
    public final Setting<Integer> green;
    public final Setting<Integer> blue;
    public final Setting<Integer> flashDuration; // ticks

    // entity UUID → ticks remaining in flash
    private final Map<UUID, Integer> flashMap = new ConcurrentHashMap<>();

    public HitColor() {
        super("Hit Color", "Custom hit flash color on damaged entities.", Category.PVP);
        red           = addSetting(Setting.ofInt("Red",       "Red channel of hit color.",    255, 0, 255));
        green         = addSetting(Setting.ofInt("Green",     "Green channel.",               30,  0, 255));
        blue          = addSetting(Setting.ofInt("Blue",      "Blue channel.",                30,  0, 255));
        flashDuration = addSetting(Setting.ofInt("Duration",  "Flash duration in ticks.",     4,   1, 20));
        setEnabled(true);
    }

    /** Called by MixinLivingEntityRenderer when an entity is hurt. */
    public void onEntityHurt(Entity entity) {
        flashMap.put(entity.getUuid(), flashDuration.getValue());
    }

    @Override
    public void onTick() {
        flashMap.entrySet().removeIf(e -> {
            int remaining = e.getValue() - 1;
            e.setValue(remaining);
            return remaining <= 0;
        });
    }

    /** Returns 0-1 flash intensity for a given entity (0 = none). */
    public float getFlashIntensity(Entity entity) {
        Integer remaining = flashMap.get(entity.getUuid());
        if (remaining == null || remaining <= 0) return 0f;
        return (float) remaining / flashDuration.getValue();
    }

    /** ARGB with intensity baked into alpha. */
    public int getFlashArgb(float intensity) {
        int alpha = (int) (intensity * 220);
        return (alpha << 24) | (red.getValue() << 16) | (green.getValue() << 8) | blue.getValue();
    }
}

package net.aevyx.client.module.modules.movement;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.minecraft.client.MinecraftClient;

/**
 * Toggle Sneak — hold sneak state without holding the key.
 * Legitimate: mimics vanilla sneak input only.
 * Player toggling the sneak key turns this off/on.
 */
public class ToggleSneak extends Module {

    private boolean sneaking = false;

    public ToggleSneak() {
        super("Toggle Sneak", "Toggle sneak without holding the sneak key.", Category.MOVEMENT);
        setEnabled(false);
    }

    @Override
    public void onEnable() {
        sneaking = false;
    }

    @Override
    public void onDisable() {
        // Release sneak on disable
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) mc.player.setSneaking(false);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.currentScreen != null) return;

        // If player presses sneak key, toggle the sneak state
        boolean sneakPressed = mc.options.sneakKey.isPressed();
        if (sneakPressed && !sneaking) {
            sneaking = true;
        } else if (!sneakPressed && sneaking) {
            // Held long enough — do nothing (they released, stay sneaking)
        }

        mc.player.setSneaking(sneaking);
        mc.options.sneakKey.setPressed(sneaking);
    }

    public void toggleSneakState() { sneaking = !sneaking; }
    public boolean isSneaking()     { return sneaking;     }
}

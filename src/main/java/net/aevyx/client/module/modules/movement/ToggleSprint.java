package net.aevyx.client.module.modules.movement;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;

/**
 * Toggle Sprint — maintains sprint without holding the sprint key.
 * Legitimate: only mimics vanilla player input, no packet manipulation.
 * The player must still be moving forward for sprinting to apply.
 */
public class ToggleSprint extends Module {

    public final Setting<Boolean> omnidirectional;

    public ToggleSprint() {
        super("Toggle Sprint", "Hold sprint without pressing the sprint key.", Category.MOVEMENT);
        omnidirectional = addSetting(
            Setting.ofBool("Omnidirectional", "Sprint in all directions, not just forward.", false)
        );
        setEnabled(true);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return; // Don't sprint in GUI

        boolean moving;
        if (omnidirectional.getValue()) {
            moving = mc.options.forwardKey.isPressed()
                  || mc.options.backKey.isPressed()
                  || mc.options.leftKey.isPressed()
                  || mc.options.rightKey.isPressed();
        } else {
            moving = mc.options.forwardKey.isPressed();
        }

        if (moving
                && !mc.player.isSprinting()
                && !mc.player.isSubmergedInWater()
                && !mc.player.isBlocking()
                && mc.player.getHungerManager().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
    }
}

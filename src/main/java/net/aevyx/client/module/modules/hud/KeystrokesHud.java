package net.aevyx.client.module.modules.hud;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.event.Events;
import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * Keystrokes — displays W/A/S/D + LMB + RMB key state on screen.
 * Purely visual, reads vanilla key bindings.
 */
public class KeystrokesHud extends Module {

    public final Setting<Boolean> showMouse;
    public final Setting<Integer> opacity;

    public int hudX = 5;
    public int hudY = 100;

    // Live key states (updated by mixin or tick)
    public boolean keyW, keyA, keyS, keyD, keySpace;
    public boolean lmb, rmb;

    public KeystrokesHud() {
        super("Keystrokes", "Shows WASD and click keys on screen.", Category.HUD);
        showMouse = addSetting(Setting.ofBool("Show Mouse", "Show LMB/RMB boxes.", true));
        opacity   = addSetting(Setting.ofInt("Opacity", "Background opacity 0-255.", 160, 0, 255));
        setEnabled(true);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options == null) return;

        // Read vanilla key binds — no packet manipulation
        keyW     = mc.options.forwardKey.isPressed();
        keyA     = mc.options.leftKey.isPressed();
        keyS     = mc.options.backKey.isPressed();
        keyD     = mc.options.rightKey.isPressed();
        keySpace = mc.options.jumpKey.isPressed();
        lmb      = mc.options.attackKey.isPressed();
        rmb      = mc.options.useKey.isPressed();
    }
}

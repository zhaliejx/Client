package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.event.Events;
import net.aevyx.client.gui.screens.AevyxClickGui;
import net.aevyx.client.module.modules.movement.Zoom;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks Keyboard input to:
 *   1. Dispatch KeyPressEvents to the EventBus (keybind toggling).
 *   2. Handle Zoom hold-to-activate (C key by default).
 *   3. Open ClickGUI on Right Shift.
 */
@Mixin(Keyboard.class)
public class MixinKeyboard {

    @Inject(method = "onKey", at = @At("HEAD"))
    private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();

        // ── Open ClickGUI ─────────────────────────────────────────
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT && action == GLFW.GLFW_PRESS) {
            if (mc.currentScreen == null) {
                mc.setScreen(new AevyxClickGui());
                return;
            }
        }

        // ── Zoom hold ─────────────────────────────────────────────
        Zoom zoom = (Zoom) client.getModuleManager().getModule("Zoom");
        if (zoom != null && zoom.isEnabled() && key == zoom.getKeyBind()) {
            if (action == GLFW.GLFW_PRESS)   zoom.setZoomActive(true);
            if (action == GLFW.GLFW_RELEASE) zoom.setZoomActive(false);
        }

        // ── General keybind dispatch ──────────────────────────────
        if (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_RELEASE) {
            client.getEventBus().post(new Events.KeyPressEvent(key, action));
        }
    }
}

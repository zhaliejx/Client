package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.event.Events;
import net.aevyx.client.module.modules.movement.Zoom;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks mouse input for:
 *   1. MouseClickEvents (CPS counter, crosshair expand).
 *   2. Scroll events (Zoom scroll-to-adjust).
 */
@Mixin(Mouse.class)
public class MixinMouseHandler {

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;
        client.getEventBus().post(new Events.MouseClickEvent(button, action));
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"))
    private void onScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        Zoom zoom = (Zoom) client.getModuleManager().getModule("Zoom");
        if (zoom != null && zoom.isZoomActive()) {
            zoom.onScroll(vertical);
        }
    }
}

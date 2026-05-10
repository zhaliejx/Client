package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.event.Events;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects into InGameHud.render() to:
 *   1. Fire RenderHudEvent on the EventBus.
 *   2. Invoke HudRenderer to draw all enabled HUD modules.
 */
@Mixin(InGameHud.class)
public class MixinInGameHud {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        float tickDelta = tickCounter.getTickDelta(true);

        // Fire event for any module that subscribes
        client.getEventBus().post(new Events.RenderHudEvent(context.getMatrices(), tickDelta));

        // Draw all enabled HUD modules
        client.getHudRenderer().render(context, tickDelta);
    }
}

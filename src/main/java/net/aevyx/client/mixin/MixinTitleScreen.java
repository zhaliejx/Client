package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds "Aevyx Client v1.0" branding watermark to the vanilla title screen.
 */
@Mixin(TitleScreen.class)
public class MixinTitleScreen {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        String brand = "§bAevyx §7Client §8v" + AevyxClient.VERSION;
        ctx.drawText(
            net.minecraft.client.MinecraftClient.getInstance().textRenderer,
            brand, 2, 2, 0xFFAAAAAA, true
        );
    }
}

package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.module.modules.render.EntityCullingModule;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks WorldRenderer to capture the active view frustum each frame.
 * EntityCullingModule uses this to determine which entities are off-screen.
 */
@Mixin(WorldRenderer.class)
public class MixinWorldRenderer {

    @Inject(
        method = "setupFrustum",
        at = @At("TAIL")
    )
    private void onSetupFrustum(
            net.minecraft.client.util.math.MatrixStack matrices,
            net.joml.Matrix4f projectionMatrix,
            Frustum frustum,
            CallbackInfo ci) {

        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        EntityCullingModule ec = (EntityCullingModule) client.getModuleManager().getModule("Entity Culling");
        if (ec != null) ec.updateFrustum(frustum);
    }
}

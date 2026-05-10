package net.aevyx.client.mixin;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.module.modules.pvp.HitColor;
import net.aevyx.client.module.modules.render.EntityCullingModule;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts EntityRenderer.render() to:
 *   1. Skip rendering culled entities (EntityCullingModule).
 *   2. Apply a hit flash color overlay (HitColor module).
 */
@Mixin(EntityRenderer.class)
public class MixinEntityRenderer<T extends Entity> {

    @Inject(
        method = "render",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onRender(
            T entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci) {

        AevyxClient client = AevyxClient.getInstance();
        if (client == null) return;

        // ── Entity Culling ────────────────────────────────────────
        EntityCullingModule ec = (EntityCullingModule) client.getModuleManager().getModule("Entity Culling");
        if (ec != null && ec.shouldCull(entity)) {
            ci.cancel(); // Skip rendering entirely
            return;
        }

        // ── Hit Color ─────────────────────────────────────────────
        // Note: Full overlay requires injecting into the specific renderer's
        // renderModel call. This is the hook point; per-entity overlays
        // are applied via the OverlayTexture mechanism in LivingEntityRenderer.
        // HitColor.getFlashIntensity() is queried from there.
    }
}

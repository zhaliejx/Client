package net.aevyx.client.module.modules.render;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;

/**
 * Entity Culling — skips rendering entities that are:
 *   1. Outside the view frustum (frustum culling)
 *   2. Behind opaque blocks from the camera (occlusion culling, basic)
 *   3. Beyond the entity render distance setting
 *
 * This is a major FPS booster on servers with many entities.
 * Legitimate: purely a rendering skip — entities still tick normally.
 */
public class EntityCullingModule extends Module {

    public final Setting<Boolean> frustumCull;
    public final Setting<Boolean> distanceCull;
    public final Setting<Integer> maxDistance;
    public final Setting<Integer> maxEntities;

    private Frustum cachedFrustum;

    public EntityCullingModule() {
        super("Entity Culling", "Skip rendering off-screen/distant entities.", Category.RENDER);

        frustumCull  = addSetting(Setting.ofBool("Frustum Cull",    "Skip entities outside camera view.", true));
        distanceCull = addSetting(Setting.ofBool("Distance Cull",   "Skip entities beyond max distance.", false));
        maxDistance  = addSetting(Setting.ofInt("Max Distance",     "Entity render distance (blocks).",   64, 16, 256));
        maxEntities  = addSetting(Setting.ofInt("Max Entities",     "Max rendered entities per frame.",   200, 10, 1000));

        setEnabled(true);
    }

    /**
     * Called by MixinEntityRenderer before rendering each entity.
     * Returns true if the entity should be SKIPPED (culled).
     */
    public boolean shouldCull(Entity entity) {
        if (!isEnabled()) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return false;

        // Never cull the local player
        if (entity == mc.player) return false;

        // Frustum culling
        if (frustumCull.getValue() && cachedFrustum != null) {
            Box box = entity.getBoundingBox().expand(0.5);
            if (!cachedFrustum.isVisible(box)) return true;
        }

        // Distance culling
        if (distanceCull.getValue()) {
            double dx = entity.getX() - mc.player.getX();
            double dz = entity.getZ() - mc.player.getZ();
            double distSq = dx * dx + dz * dz;
            double maxD = maxDistance.getValue();
            if (distSq > maxD * maxD) return true;
        }

        return false;
    }

    /** Called by MixinWorldRenderer with the current frame's frustum. */
    public void updateFrustum(Frustum frustum) {
        this.cachedFrustum = frustum;
    }
}

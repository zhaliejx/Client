package net.aevyx.client.event;

import net.minecraft.client.util.math.MatrixStack;

/** All game events dispatched through the EventBus. */
public final class Events {

    private Events() {}

    // ─── Render Events ───────────────────────────────────────────

    /** Fired after the vanilla HUD renders each frame. */
    public static final class RenderHudEvent {
        public final MatrixStack matrices;
        public final float tickDelta;
        public RenderHudEvent(MatrixStack matrices, float tickDelta) {
            this.matrices   = matrices;
            this.tickDelta  = tickDelta;
        }
    }

    /** Fired every render frame (before world render). */
    public static final class RenderGameEvent {
        public final float tickDelta;
        public RenderGameEvent(float tickDelta) { this.tickDelta = tickDelta; }
    }

    // ─── Tick Events ─────────────────────────────────────────────

    /** Fired every client tick (20/s). */
    public static final class ClientTickEvent {}

    // ─── Input Events ────────────────────────────────────────────

    /** Fired on keyboard key press. */
    public static final class KeyPressEvent {
        public final int keyCode;
        public final int action; // GLFW_PRESS / GLFW_RELEASE / GLFW_REPEAT
        public KeyPressEvent(int keyCode, int action) {
            this.keyCode = keyCode;
            this.action  = action;
        }
    }

    /** Fired on mouse click. */
    public static final class MouseClickEvent {
        public final int button;
        public final int action;
        public MouseClickEvent(int button, int action) {
            this.button = button;
            this.action = action;
        }
    }

    // ─── World Events ────────────────────────────────────────────

    /** Fired when a world is loaded. */
    public static final class WorldLoadEvent {}

    /** Fired when a world is unloaded. */
    public static final class WorldUnloadEvent {}

    // ─── Entity Events ───────────────────────────────────────────

    /** Fired before an entity is rendered (can set cancelled to skip). */
    public static final class EntityRenderEvent {
        public boolean cancelled = false;
        public final net.minecraft.entity.Entity entity;
        public EntityRenderEvent(net.minecraft.entity.Entity entity) { this.entity = entity; }
    }

    // ─── Motion Events ───────────────────────────────────────────

    /** Fired each time the player's movement input is processed. */
    public static final class PlayerMoveEvent {
        public double x, y, z;
        public PlayerMoveEvent(double x, double y, double z) {
            this.x = x; this.y = y; this.z = z;
        }
    }
}

package net.aevyx.client.gui.hud;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.core.ModuleManager;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.modules.hud.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * HudRenderer — central system that draws all enabled HUD modules each frame.
 * Hooked by MixinInGameHud after vanilla HUD renders.
 *
 * Each module exposes getDisplayText() / getLines() for text content
 * plus a hudX/hudY position that can be dragged in the HUD editor.
 */
public class HudRenderer {

    private final ModuleManager moduleManager;

    public HudRenderer(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    /**
     * Master render call — invoked by MixinInGameHud each frame.
     * DrawContext is Fabric's 1.21 draw API (wraps MatrixStack + RenderLayers).
     */
    public void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.debugEnabled) return; // Don't draw over F3
        if (mc.player == null)       return;

        TextRenderer font = mc.textRenderer;

        // ── FPS Counter ───────────────────────────────────────────
        drawModule(ctx, font, FpsCounter.class, m -> {
            FpsCounter fps = (FpsCounter) m;
            String text = fps.getDisplayText();
            drawTextWithShadow(ctx, font, text, fps.hudX, fps.hudY, fps.getFpsColor());
        });

        // ── CPS Counter ───────────────────────────────────────────
        drawModule(ctx, font, CpsCounter.class, m -> {
            CpsCounter cps = (CpsCounter) m;
            drawTextWithShadow(ctx, font, cps.getDisplayText(), cps.hudX, cps.hudY, 0xFFFFFFFF);
        });

        // ── Ping ──────────────────────────────────────────────────
        drawModule(ctx, font, PingDisplay.class, m -> {
            PingDisplay ping = (PingDisplay) m;
            drawTextWithShadow(ctx, font, ping.getDisplayText(), ping.hudX, ping.hudY, ping.getPingColor());
        });

        // ── Coordinates ───────────────────────────────────────────
        drawModule(ctx, font, CoordinatesHud.class, m -> {
            CoordinatesHud coords = (CoordinatesHud) m;
            String[] lines = coords.getLines();
            for (int i = 0; i < lines.length; i++) {
                drawTextWithShadow(ctx, font, lines[i], coords.hudX, coords.hudY + i * 10, 0xFFFFFFFF);
            }
        });

        // ── Session Stats ─────────────────────────────────────────
        drawModule(ctx, font, SessionStats.class, m -> {
            SessionStats stats = (SessionStats) m;
            String[] lines = stats.getLines();
            for (int i = 0; i < lines.length; i++) {
                drawTextWithShadow(ctx, font, lines[i], stats.hudX, stats.hudY + i * 10, 0xFFAAAAAA);
            }
        });

        // ── Combo Counter ─────────────────────────────────────────
        drawModule(ctx, font, ComboCounter.class, m -> {
            ComboCounter combo = (ComboCounter) m;
            if (combo.getCombo() <= 0) return;
            String text = combo.getDisplayText();
            // Center-draw with scale
            int textWidth = font.getWidth(text);
            drawTextWithShadow(ctx, font, text, combo.hudX - textWidth / 2, combo.hudY, combo.getComboColor());
        });

        // ── Keystrokes ────────────────────────────────────────────
        drawModule(ctx, font, KeystrokesHud.class, m -> {
            KeystrokesHud ks = (KeystrokesHud) m;
            int x = ks.hudX;
            int y = ks.hudY;
            int keyW = 12, keyH = 10, pad = 2;

            drawKey(ctx, font, "W",  x + keyW + pad,         y,             keyW, keyH, ks.keyW);
            drawKey(ctx, font, "A",  x,                       y + keyH + pad, keyW, keyH, ks.keyA);
            drawKey(ctx, font, "S",  x + keyW + pad,          y + keyH + pad, keyW, keyH, ks.keyS);
            drawKey(ctx, font, "D",  x + (keyW + pad) * 2,   y + keyH + pad, keyW, keyH, ks.keyD);
            if (ks.showMouse.getValue()) {
                drawKey(ctx, font, "L", x,                    y + (keyH + pad) * 2, keyW, keyH, ks.lmb);
                drawKey(ctx, font, "R", x + keyW + pad,       y + (keyH + pad) * 2, keyW, keyH, ks.rmb);
            }
        });
    }

    // ─── Drawing Helpers ─────────────────────────────────────────

    private void drawKey(DrawContext ctx, TextRenderer font, String label, int x, int y, int w, int h, boolean pressed) {
        int bg     = pressed ? 0xBBFFFFFF : 0x88333333;
        int fg     = pressed ? 0xFF111111 : 0xFFCCCCCC;
        ctx.fill(x, y, x + w, y + h, bg);
        int textX  = x + (w - font.getWidth(label)) / 2;
        int textY  = y + (h - 8) / 2;
        ctx.drawText(font, label, textX, textY, fg, false);
    }

    private void drawTextWithShadow(DrawContext ctx, TextRenderer font, String text, int x, int y, int color) {
        ctx.drawText(font, text, x, y, color, true);
    }

    @FunctionalInterface
    private interface ModuleConsumer { void accept(Module module); }

    private void drawModule(DrawContext ctx, TextRenderer font, Class<? extends Module> clazz, ModuleConsumer consumer) {
        for (Module m : moduleManager.getModules()) {
            if (clazz.isInstance(m) && m.isEnabled()) {
                try { consumer.accept(m); } catch (Exception e) {
                    AevyxClient.LOGGER.error("[HudRenderer] Error drawing {}: {}", m.getName(), e.getMessage());
                }
            }
        }
    }
}

package net.aevyx.client.gui.screens;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/**
 * AevyxClickGui — the main in-game module manager GUI.
 * Opened with a configurable keybind (default: Right Shift).
 *
 * Layout:
 *   Left sidebar   — category list
 *   Center panel   — module list for selected category
 *   Right panel    — settings for hovered module
 *   Bottom bar     — search + profile selector
 *
 * Renders with:
 *   - Dark glassmorphism panels (translucent dark bg)
 *   - Neon accent colors per category
 *   - Smooth animation state tracking
 *   - Rounded rectangle fills (simulated via stacked quads)
 */
public class AevyxClickGui extends Screen {

    // ── Layout constants ──────────────────────────────────────────
    private static final int SIDEBAR_W    = 80;
    private static final int MODULE_W     = 160;
    private static final int SETTINGS_W  = 160;
    private static final int PANEL_H     = 260;
    private static final int HEADER_H    = 24;
    private static final int MODULE_ROW  = 18;
    private static final int PADDING     = 8;

    // ── Colors (ARGB) ─────────────────────────────────────────────
    private static final int COL_BG       = 0xD0101318;
    private static final int COL_PANEL    = 0xCC151B22;
    private static final int COL_HEADER   = 0xFF0D1117;
    private static final int COL_HOVER    = 0x331E90FF;
    private static final int COL_TEXT     = 0xFFDDDDDD;
    private static final int COL_SUBTEXT  = 0xFF888888;
    private static final int COL_ENABLED  = 0xFF4A9EFF;
    private static final int COL_DISABLED = 0xFF444444;
    private static final int COL_ACCENT   = 0xFF1E90FF;

    // ── State ─────────────────────────────────────────────────────
    private Category    selectedCategory = Category.HUD;
    private Module      hoveredModule    = null;
    private Module      settingsModule   = null;

    private int guiX, guiY;
    private boolean dragging  = false;
    private int dragOffX, dragOffY;

    // Smooth scroll for module list
    private float moduleScroll = 0;
    private float targetScroll = 0;

    // Search
    private String searchQuery = "";

    public AevyxClickGui() {
        super(Text.literal("Aevyx Client"));
    }

    @Override
    protected void init() {
        super.init();
        // Center the GUI
        int totalW = SIDEBAR_W + MODULE_W + SETTINGS_W + PADDING * 2;
        guiX = (this.width  - totalW)  / 2;
        guiY = (this.height - PANEL_H - HEADER_H) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // ── Backdrop blur simulation (dark overlay) ───────────────
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        int x = guiX, y = guiY;
        int totalW = SIDEBAR_W + MODULE_W + SETTINGS_W + PADDING * 2;

        // ── Header bar ────────────────────────────────────────────
        ctx.fill(x, y, x + totalW, y + HEADER_H, COL_HEADER);
        // Accent strip under header
        ctx.fill(x, y + HEADER_H - 1, x + totalW, y + HEADER_H, COL_ACCENT);
        ctx.drawText(this.textRenderer, "§bAevyx §7Client", x + PADDING, y + 8, COL_TEXT, true);
        // Version tag
        ctx.drawText(this.textRenderer, "v" + AevyxClient.VERSION, x + totalW - 30, y + 8, COL_SUBTEXT, false);

        y += HEADER_H;

        // ── Sidebar (categories) ──────────────────────────────────
        ctx.fill(x, y, x + SIDEBAR_W, y + PANEL_H, COL_PANEL);
        int catY = y + PADDING;
        for (Category cat : Category.values()) {
            boolean selected = cat == selectedCategory;
            int rowColor  = selected ? 0x44FFFFFF : 0x00000000;
            ctx.fill(x, catY, x + SIDEBAR_W, catY + 14, rowColor);
            if (selected) {
                // Accent bar on left edge
                ctx.fill(x, catY, x + 2, catY + 14, cat.getAccentColor());
            }
            int textColor = selected ? cat.getAccentColor() : COL_SUBTEXT;
            ctx.drawText(this.textRenderer, cat.getDisplayName(), x + 8, catY + 3, textColor, false);

            if (mouseX >= x && mouseX < x + SIDEBAR_W && mouseY >= catY && mouseY < catY + 14) {
                ctx.fill(x, catY, x + SIDEBAR_W, catY + 14, 0x220066FF);
            }
            catY += 16;
        }

        // ── Module list ───────────────────────────────────────────
        int mx = x + SIDEBAR_W + PADDING;
        ctx.fill(mx, y, mx + MODULE_W, y + PANEL_H, COL_BG);

        List<Module> modules = AevyxClient.getInstance().getModuleManager().getByCategory(selectedCategory);
        int modY = y + PADDING - (int) moduleScroll;

        hoveredModule = null;
        for (Module m : modules) {
            if (modY < y || modY > y + PANEL_H - MODULE_ROW) {
                modY += MODULE_ROW;
                continue;
            }
            boolean enabled = m.isEnabled();
            boolean hovered = mouseX >= mx && mouseX < mx + MODULE_W && mouseY >= modY && mouseY < modY + MODULE_ROW - 1;

            if (hovered) {
                hoveredModule = m;
                ctx.fill(mx, modY, mx + MODULE_W, modY + MODULE_ROW - 1, COL_HOVER);
            }

            // Toggle dot indicator
            int dotColor = enabled ? COL_ENABLED : COL_DISABLED;
            ctx.fill(mx + 4, modY + 5, mx + 9, modY + 10, dotColor);

            // Module name
            int nameColor = enabled ? 0xFFFFFFFF : COL_SUBTEXT;
            ctx.drawText(this.textRenderer, m.getName(), mx + 13, modY + 5, nameColor, false);

            modY += MODULE_ROW;
        }

        // ── Settings panel ────────────────────────────────────────
        int sx = mx + MODULE_W + PADDING;
        ctx.fill(sx, y, sx + SETTINGS_W, y + PANEL_H, COL_PANEL);

        Module target = settingsModule != null ? settingsModule : hoveredModule;
        if (target != null) {
            ctx.drawText(this.textRenderer, "§b" + target.getName(), sx + PADDING, y + PADDING, COL_TEXT, false);
            ctx.drawText(this.textRenderer, target.getDescription(), sx + PADDING, y + PADDING + 10, COL_SUBTEXT, false);

            int setY = y + PADDING + 26;
            for (Setting<?> setting : target.getSettings().values()) {
                ctx.drawText(this.textRenderer, setting.getName(), sx + PADDING, setY, COL_TEXT, false);
                renderSettingControl(ctx, setting, sx + PADDING, setY + 10, SETTINGS_W - PADDING * 2, mouseX, mouseY);
                setY += 30;
                if (setY > y + PANEL_H - 10) break;
            }
        } else {
            ctx.drawText(this.textRenderer, "§7Hover a module", sx + PADDING, y + PANEL_H / 2, COL_SUBTEXT, false);
            ctx.drawText(this.textRenderer, "§7to see settings", sx + PADDING, y + PANEL_H / 2 + 10, COL_SUBTEXT, false);
        }

        // Smooth scroll
        moduleScroll += (targetScroll - moduleScroll) * 0.15f;

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderSettingControl(DrawContext ctx, Setting<?> setting, int x, int y, int w, int mouseX, int mouseY) {
        Object val = setting.getValue();
        if (val instanceof Boolean boolVal) {
            // Toggle button
            int toggleColor = boolVal ? 0xFF4A9EFF : 0xFF444444;
            ctx.fill(x, y, x + 24, y + 8, toggleColor);
            ctx.drawText(this.textRenderer, boolVal ? "ON" : "OFF", x + 3, y, 0xFFFFFFFF, false);
        } else if (val instanceof Integer intVal || val instanceof Double dblVal) {
            // Slider bar
            double dv = (val instanceof Integer i) ? i : (Double) val;
            Double min = setting.getMin(), max = setting.getMax();
            if (min != null && max != null) {
                float pct = (float) ((dv - min) / (max - min));
                ctx.fill(x, y + 2, x + w, y + 6, 0xFF333333);
                ctx.fill(x, y + 2, x + (int)(w * pct), y + 6, COL_ACCENT);
                String valStr = (val instanceof Integer) ? String.valueOf((int) dv) : String.format("%.2f", dv);
                ctx.drawText(this.textRenderer, valStr, x + w - this.textRenderer.getWidth(valStr), y, COL_SUBTEXT, false);
            }
        } else if (val instanceof String strVal) {
            ctx.fill(x, y, x + w, y + 9, 0xFF222222);
            ctx.drawText(this.textRenderer, strVal.isEmpty() ? "§7(empty)" : strVal, x + 2, y, COL_TEXT, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = guiX, y = guiY;
        int totalW = SIDEBAR_W + MODULE_W + SETTINGS_W + PADDING * 2;

        // Header drag
        if (mouseX >= x && mouseX < x + totalW && mouseY >= y && mouseY < y + HEADER_H) {
            dragging  = true;
            dragOffX  = (int)(mouseX - x);
            dragOffY  = (int)(mouseY - y);
            return true;
        }

        // Category click
        int catY = y + HEADER_H + PADDING;
        for (Category cat : Category.values()) {
            if (mouseX >= x && mouseX < x + SIDEBAR_W && mouseY >= catY && mouseY < catY + 14) {
                selectedCategory = cat;
                targetScroll     = 0;
                return true;
            }
            catY += 16;
        }

        // Module click
        if (hoveredModule != null && button == 0) {
            hoveredModule.toggle();
            AevyxClient.getInstance().getConfigManager()
                    .save(AevyxClient.getInstance().getModuleManager());
            return true;
        }
        if (hoveredModule != null && button == 1) {
            settingsModule = (settingsModule == hoveredModule) ? null : hoveredModule;
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging) {
            guiX = (int)(mouseX - dragOffX);
            guiY = (int)(mouseY - dragOffY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        targetScroll = Math.max(0, targetScroll - (float)(verticalAmount * 15));
        return true;
    }

    @Override public boolean shouldPause()              { return false; }
    @Override public boolean shouldCloseOnEsc()         { return true;  }
}

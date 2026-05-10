package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;

/**
 * Session Stats — tracks kills, deaths, KDR, and play time since session start.
 * Populated by mixin hooks on player death and kill feed events.
 */
public class SessionStats extends Module {

    public int hudX = 5;
    public int hudY = 240;

    private int  kills  = 0;
    private int  deaths = 0;
    private final long sessionStart = System.currentTimeMillis();

    public SessionStats() {
        super("Session Stats", "Tracks kills, deaths and K/D ratio.", Category.HUD);
        setEnabled(false);
    }

    // ── Called by mixins ─────────────────────────────────────────

    public void onKill()  { kills++;  }
    public void onDeath() { deaths++; }

    // ── Accessors ────────────────────────────────────────────────

    public int    getKills()  { return kills;  }
    public int    getDeaths() { return deaths; }
    public double getKdr()    { return deaths == 0 ? kills : (double) kills / deaths; }

    public String getSessionTime() {
        long elapsed = (System.currentTimeMillis() - sessionStart) / 1000L;
        long h = elapsed / 3600;
        long m = (elapsed % 3600) / 60;
        long s = elapsed % 60;
        if (h > 0) return String.format("%dh %02dm", h, m);
        return String.format("%dm %02ds", m, s);
    }

    public String[] getLines() {
        return new String[]{
            "Kills: "  + kills,
            "Deaths: " + deaths,
            String.format("K/D: %.2f", getKdr()),
            "Time: "   + getSessionTime()
        };
    }
}

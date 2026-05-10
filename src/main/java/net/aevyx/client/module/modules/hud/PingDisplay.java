package net.aevyx.client.module.modules.hud;

import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

/**
 * Ping Display — shows current server latency in ms.
 * Reads from the vanilla player list to avoid packet injection.
 */
public class PingDisplay extends Module {

    public int hudX = 5;
    public int hudY = 29;

    private int currentPing = 0;

    public PingDisplay() {
        super("Ping Display", "Shows server latency (ms).", Category.HUD);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) {
            currentPing = 0;
            return;
        }
        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        PlayerListEntry entry = handler.getPlayerListEntry(mc.player.getUuid());
        if (entry != null) {
            currentPing = entry.getLatency();
        }
    }

    public String getDisplayText() { return currentPing + " ms"; }

    /** Color-code ping: green ≤ 60, yellow ≤ 120, red > 120. */
    public int getPingColor() {
        if (currentPing <= 60)  return 0xFF55FF55;
        if (currentPing <= 120) return 0xFFFFFF55;
        return 0xFFFF5555;
    }
}

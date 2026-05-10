package net.aevyx.client;

import net.aevyx.client.config.ConfigManager;
import net.aevyx.client.core.ModuleManager;
import net.aevyx.client.event.EventBus;
import net.aevyx.client.gui.hud.HudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AevyxClient — Premium Minecraft 1.21.1 PvP Client
 * Focused on FPS optimization, smooth gameplay, and competitive legitimacy.
 *
 * Architecture: Fabric mod injected at client initialization.
 * All features are multiplayer-safe and cheat-free.
 */
@Environment(EnvType.CLIENT)
public class AevyxClient implements ClientModInitializer {

    public static final String MOD_ID   = "aevyx";
    public static final String MOD_NAME = "Aevyx Client";
    public static final String VERSION  = "1.0.0";
    public static final String BUILD    = "MC-1.21.1";
    public static final Logger LOGGER   = LoggerFactory.getLogger(MOD_NAME);

    // ─── Singleton ───────────────────────────────────────────────
    private static AevyxClient instance;
    public static AevyxClient getInstance() { return instance; }

    // ─── Core Subsystems ─────────────────────────────────────────
    private EventBus     eventBus;
    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private HudRenderer  hudRenderer;

    @Override
    public void onInitializeClient() {
        instance = this;
        LOGGER.info("╔══════════════════════════════════╗");
        LOGGER.info("║   AEVYX CLIENT v{}  {}    ║", VERSION, BUILD);
        LOGGER.info("║   Premium PvP • Legitimate       ║");
        LOGGER.info("╚══════════════════════════════════╝");

        // Boot sequence — ORDER MATTERS
        initEventBus();
        initConfigManager();
        initModuleManager();
        initHudRenderer();

        LOGGER.info("[Aevyx] All systems initialized. {} modules loaded.",
                moduleManager.getModules().size());
    }

    private void initEventBus() {
        eventBus = new EventBus();
        LOGGER.info("[Aevyx] EventBus initialized.");
    }

    private void initConfigManager() {
        configManager = new ConfigManager();
        configManager.load();
        LOGGER.info("[Aevyx] Config loaded from disk.");
    }

    private void initModuleManager() {
        moduleManager = new ModuleManager(eventBus);
        moduleManager.registerAll();
        configManager.applyTo(moduleManager);
        LOGGER.info("[Aevyx] ModuleManager ready.");
    }

    private void initHudRenderer() {
        hudRenderer = new HudRenderer(moduleManager);
        LOGGER.info("[Aevyx] HUD renderer ready.");
    }

    // ─── Public Accessors ────────────────────────────────────────
    public EventBus      getEventBus()      { return eventBus;      }
    public ModuleManager getModuleManager() { return moduleManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public HudRenderer   getHudRenderer()   { return hudRenderer;   }
}

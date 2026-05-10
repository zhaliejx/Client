package net.aevyx.client.core;

import net.aevyx.client.event.EventBus;
import net.aevyx.client.event.Events;
import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.modules.hud.*;
import net.aevyx.client.module.modules.movement.*;
import net.aevyx.client.module.modules.render.*;
import net.aevyx.client.module.modules.visual.*;
import net.aevyx.client.module.modules.pvp.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Central registry for all Aevyx modules.
 * Handles: registration, keybind dispatch, tick delegation.
 */
public class ModuleManager {

    private final EventBus eventBus;
    private final List<Module> modules = new ArrayList<>();
    private final Map<String, Module> moduleMap = new LinkedHashMap<>();

    public ModuleManager(EventBus eventBus) {
        this.eventBus = eventBus;
        // Subscribe to tick events for per-module onTick()
        eventBus.subscribe(Events.ClientTickEvent.class, e -> tickAll());
        // Subscribe to key press for keybind toggling
        eventBus.subscribe(Events.KeyPressEvent.class, this::handleKeyPress);
    }

    // ─── Registration ────────────────────────────────────────────

    public void registerAll() {
        // ── HUD Modules ───────────────────────────────────────────
        register(new FpsCounter());
        register(new CpsCounter());
        register(new PingDisplay());
        register(new KeystrokesHud());
        register(new ArmorHud());
        register(new PotionHud());
        register(new CoordinatesHud());
        register(new ComboCounter());
        register(new SessionStats());
        register(new CrosshairModule());

        // ── PvP Modules ───────────────────────────────────────────
        register(new HitColor());
        register(new BlockHit());

        // ── Movement Modules ─────────────────────────────────────
        register(new ToggleSprint());
        register(new ToggleSneak());
        register(new Zoom());

        // ── Render Modules ────────────────────────────────────────
        register(new Fullbright());
        register(new EntityCullingModule());
        register(new ParticleLimiter());

        // ── Visual Modules ────────────────────────────────────────
        register(new MotionBlur());
        register(new TimeChanger());
    }

    private void register(Module module) {
        modules.add(module);
        moduleMap.put(module.getName().toLowerCase(), module);
    }

    // ─── Lookup ──────────────────────────────────────────────────

    public Module getModule(String name) {
        return moduleMap.get(name.toLowerCase());
    }

    public List<Module> getModules() { return Collections.unmodifiableList(modules); }

    public List<Module> getByCategory(Category cat) {
        return modules.stream()
                .filter(m -> m.getCategory() == cat)
                .collect(Collectors.toList());
    }

    // ─── Dispatch ────────────────────────────────────────────────

    private void tickAll() {
        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }

    private void handleKeyPress(Events.KeyPressEvent e) {
        if (e.action != org.lwjgl.glfw.GLFW.GLFW_PRESS) return;
        for (Module m : modules) {
            if (m.getKeyBind() == e.keyCode) m.toggle();
        }
    }
}

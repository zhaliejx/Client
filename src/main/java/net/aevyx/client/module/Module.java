package net.aevyx.client.module;

import net.aevyx.client.module.setting.Setting;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base class for every Aevyx module.
 *
 * Modules self-declare:
 *   - name, description, category
 *   - keybind (GLFW key code, -1 = none)
 *   - settings (registered via addSetting())
 *
 * Lifecycle:
 *   onEnable()  → called when toggled on
 *   onDisable() → called when toggled off
 *   onTick()    → called every client tick (if enabled)
 */
public abstract class Module {

    private final String   name;
    private final String   description;
    private final Category category;

    private boolean enabled  = false;
    private int     keyBind  = -1; // GLFW key code

    protected final Map<String, Setting<?>> settings = new LinkedHashMap<>();

    protected Module(String name, String description, Category category) {
        this.name        = name;
        this.description = description;
        this.category    = category;
    }

    // ─── Lifecycle ───────────────────────────────────────────────

    /** Called once when the module is first enabled. Override in subclasses. */
    public void onEnable()  {}

    /** Called once when the module is disabled. Override in subclasses. */
    public void onDisable() {}

    /** Called every client tick while enabled. Override for tick logic. */
    public void onTick()    {}

    // ─── Toggle ──────────────────────────────────────────────────

    public void toggle() {
        if (enabled) disable(); else enable();
    }

    public void enable() {
        if (enabled) return;
        enabled = true;
        onEnable();
    }

    public void disable() {
        if (!enabled) return;
        enabled = false;
        onDisable();
    }

    // ─── Settings ────────────────────────────────────────────────

    protected <T> Setting<T> addSetting(Setting<T> setting) {
        settings.put(setting.getName(), setting);
        return setting;
    }

    public Map<String, Setting<?>> getSettings() { return settings; }

    @SuppressWarnings("unchecked")
    public <T> Setting<T> getSetting(String name) {
        return (Setting<T>) settings.get(name);
    }

    // ─── Accessors ───────────────────────────────────────────────

    public String   getName()        { return name;        }
    public String   getDescription() { return description; }
    public Category getCategory()    { return category;    }
    public boolean  isEnabled()      { return enabled;     }
    public int      getKeyBind()     { return keyBind;     }
    public void     setKeyBind(int k){ this.keyBind = k;   }
    public void     setEnabled(boolean v) {
        if (v) enable(); else disable();
    }
}

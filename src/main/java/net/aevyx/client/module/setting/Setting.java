package net.aevyx.client.module.setting;

/**
 * Generic typed setting for any module.
 * Supports: Boolean, Integer, Double, String, Enum types.
 */
public class Setting<T> {

    private final String name;
    private final String description;
    private T value;
    private final T defaultValue;

    // For numeric settings
    private Double min, max;

    public Setting(String name, String description, T defaultValue) {
        this.name         = name;
        this.description  = description;
        this.value        = defaultValue;
        this.defaultValue = defaultValue;
    }

    public Setting(String name, String description, T defaultValue, double min, double max) {
        this(name, description, defaultValue);
        this.min = min;
        this.max = max;
    }

    // ─── Accessors ───────────────────────────────────────────────

    public String getName()        { return name;        }
    public String getDescription() { return description; }
    public T      getValue()       { return value;       }
    public T      getDefault()     { return defaultValue;}
    public Double getMin()         { return min;         }
    public Double getMax()         { return max;         }

    public void setValue(T value) {
        if (value instanceof Number && min != null && max != null) {
            double v = ((Number) value).doubleValue();
            if (v < min) v = min;
            if (v > max) v = max;
            // Only safe for Double — subclasses handle int clamping
        }
        this.value = value;
    }

    public void reset() { this.value = defaultValue; }

    public boolean isBoolean() { return value instanceof Boolean; }
    public boolean isNumber()  { return value instanceof Number;  }
    public boolean isString()  { return value instanceof String;  }

    // ─── Factory helpers ─────────────────────────────────────────

    public static Setting<Boolean> ofBool(String name, String desc, boolean def) {
        return new Setting<>(name, desc, def);
    }

    public static Setting<Integer> ofInt(String name, String desc, int def, int min, int max) {
        return new Setting<>(name, desc, def, min, max);
    }

    public static Setting<Double> ofDouble(String name, String desc, double def, double min, double max) {
        return new Setting<>(name, desc, def, min, max);
    }

    public static Setting<String> ofString(String name, String desc, String def) {
        return new Setting<>(name, desc, def);
    }
}

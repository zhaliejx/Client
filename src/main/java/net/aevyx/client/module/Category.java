package net.aevyx.client.module;

/** Module categories shown in the ClickGUI sidebar. */
public enum Category {
    HUD       ("HUD",        0xFF4A9EFF),
    PVP       ("PvP",        0xFFFF6B6B),
    MOVEMENT  ("Movement",   0xFF6BFF8A),
    RENDER    ("Render",     0xFFFFD93D),
    VISUAL    ("Visual",     0xFFB06BFF),
    MISC      ("Misc",       0xFF9FFFFF),
    CONFIG    ("Config",     0xFF888888);

    private final String displayName;
    private final int    accentColor;  // ARGB

    Category(String displayName, int accentColor) {
        this.displayName = displayName;
        this.accentColor = accentColor;
    }

    public String getDisplayName() { return displayName; }
    public int    getAccentColor() { return accentColor; }
}

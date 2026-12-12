package com.lumina.visuals.config;

public enum Category {
    COMBAT("Combat Visuals", 0xFF6C63FF),
    HUD("HUD", 0xFF00D2FF),
    VISUAL("Visual Effects", 0xFFFF6584),
    METKA("Metka", 0xFF43E97B),
    COSMETICS("Cosmetics", 0xFFFFB86C);

    private final String displayName;
    private final int accentColor;

    Category(String displayName, int accentColor) {
        this.displayName = displayName;
        this.accentColor = accentColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getAccentColor() {
        return accentColor;
    }
}

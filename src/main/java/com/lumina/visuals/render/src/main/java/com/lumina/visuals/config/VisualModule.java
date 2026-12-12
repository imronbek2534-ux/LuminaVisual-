package com.lumina.visuals.config;

public class VisualModule {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private float value;

    public VisualModule(String id, String name, String description, Category category, boolean defaultEnabled) {
        this(id, name, description, category, defaultEnabled, 1.0f);
    }

    public VisualModule(String id, String name, String description, Category category, boolean defaultEnabled, float value) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
        this.value = value;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { this.enabled = !this.enabled; }
    public float getValue() { return value; }
    public void setValue(float value) { this.value = value; }
}

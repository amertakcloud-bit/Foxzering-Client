package com.foxzeringc.client.module;

public final class ClientModule {
    private final String id;
    private final String name;
    private final String category;
    private final String description;
    private boolean enabled;

    public ClientModule(String id, String name, String category, String description, boolean enabled) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.enabled = enabled;
    }
    public String id() { return id; }
    public String name() { return name; }
    public String category() { return category; }
    public String description() { return description; }
    public boolean enabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { enabled = !enabled; }
}

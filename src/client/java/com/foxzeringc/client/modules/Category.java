package com.foxzeringc.client.modules;

/** Module categories shown in the sidebar and used for filtering. */
public enum Category {
    PVP("PvP", "pvp"),
    COMBAT("Combat", "combat"),
    VISUALS("Visuals", "visuals"),
    MOVEMENT("Movement", "movement");

    /** Display name. */
    public final String label;
    /** Icon name from {@code Icons}. */
    public final String icon;

    Category(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }
}

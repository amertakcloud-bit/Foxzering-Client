package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.gui.components.Ui;

/** A utility panel shown on the Tools page. Each tool has real functionality behind its UI. */
public interface Tool {
    /** @return display name. */
    String name();

    /** @return one-line description for the tool grid. */
    String description();

    /** @return icon name from {@code Icons}. */
    String icon();

    /** Called when the tool is opened; refresh cached data here. */
    default void onOpen() {}

    /** Draws the tool inside the rectangle. */
    void render(Ui ui, int x, int y, int w, int h);

    /** Offers a key press; return true if consumed. */
    default boolean keyPressed(int code) {
        return false;
    }

    /** @return true while the tool captures keyboard input. */
    default boolean capturingInput() {
        return false;
    }
}

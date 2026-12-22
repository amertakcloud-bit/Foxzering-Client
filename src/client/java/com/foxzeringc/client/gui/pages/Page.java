package com.foxzeringc.client.gui.pages;

import com.foxzeringc.client.gui.components.Ui;

/** One page of the main window (the area right of the sidebar). */
public interface Page {
    /** Draws the page inside the given rectangle. */
    void render(Ui ui, int x, int y, int w, int h);

    /** Offers a key press to the page; return true if it was consumed. */
    default boolean keyPressed(int code) {
        return false;
    }

    /** @return true if the page is capturing keyboard input (so ESC/open-key must not close the GUI). */
    default boolean capturingInput() {
        return false;
    }
}

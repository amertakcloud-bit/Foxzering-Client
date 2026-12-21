package com.foxzeringc.client.gui.components;

import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.utils.Compat;
import com.mojang.blaze3d.platform.InputConstants;

/** State machine for "press a key to bind" interactions shared by several pages. */
public final class BindCapture {
    private Module module;
    private boolean openKey;
    private String message = "";
    private long messageUntil;

    /** @return true while waiting for a key. */
    public boolean active() {
        return module != null || openKey;
    }

    /** @return true if this module is waiting for a key. */
    public boolean isListening(Module m) {
        return module == m;
    }

    /** @return true if the open-GUI key is waiting for a key. */
    public boolean isListeningOpenKey() {
        return openKey;
    }

    /** Starts listening for a module. */
    public void listen(Module m) {
        module = m;
        openKey = false;
    }

    /** Starts listening for the open-GUI key. */
    public void listenOpenKey() {
        module = null;
        openKey = true;
    }

    /** Stops listening. */
    public void cancel() {
        module = null;
        openKey = false;
    }

    private void say(String text) {
        message = text;
        messageUntil = System.currentTimeMillis() + 4000;
    }

    /** @return the status message, or an empty string when it has expired. */
    public String message() {
        return System.currentTimeMillis() < messageUntil ? message : "";
    }

    /** Handles a key press while listening. @return true if consumed. */
    public boolean handleKey(int key) {
        if (!active()) return false;
        if (key == InputConstants.KEY_ESCAPE) {
            cancel();
            return true;
        }
        boolean clear = key == InputConstants.KEY_DELETE || key == InputConstants.KEY_BACKSPACE;
        if (openKey) {
            if (clear) {
                say("The open-GUI key cannot be cleared");
            } else {
                String clash = null;
                for (Module m : ModuleManager.all()) if (m.getKeyCode() == key) clash = m.name;
                if (clash != null) say("Key already used by " + clash);
                else {
                    KeybindManager.setOpenKey(key);
                    say("Open GUI key set to " + Compat.keyName(key));
                }
            }
        } else {
            String clash = KeybindManager.bind(module, clear ? Compat.NO_KEY : key);
            if (clash != null) say("Key already used by " + clash);
            else say(clear ? module.name + " unbound" : module.name + " bound to " + Compat.keyName(key));
        }
        cancel();
        return true;
    }
}

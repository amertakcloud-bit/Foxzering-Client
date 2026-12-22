package com.foxzeringc.client.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import com.foxzeringc.client.FoxzeringClient;
import com.foxzeringc.client.input.KeyCodes;
import com.foxzeringc.client.module.Module;
import com.foxzeringc.client.module.ModuleManager;
import com.foxzeringc.client.module.Setting;
import com.foxzeringc.client.ui.render.AnimationUtil;
import com.foxzeringc.client.ui.render.FontManager;
import com.foxzeringc.client.ui.render.UiRenderer;
import com.foxzeringc.client.ui.theme.Theme;

import java.util.Objects;

public class KeybindWidget extends FoxzeringWidget {

    private final Setting.KeybindSetting setting;
    private final Module boundModule;
    private boolean listening;

    public KeybindWidget(float x, float y, float width, float height, Setting.KeybindSetting setting) {
        super(x, y, width, height, Objects.requireNonNull(setting, "KeybindSetting must not be null").getDescription());
        this.setting = setting;
        this.boundModule = null;
    }

    public KeybindWidget(float x, float y, float width, float height, Module module) {
        super(x, y, width, height, "Module toggle keybind");
        this.setting = null;
        this.boundModule = Objects.requireNonNull(module, "Module must not be null");
    }

    @Override
    protected void onRender(UiRenderer ui, double mouseX, double mouseY, float dt) {
        Theme.ThemePreset theme = Theme.getActive();
        float hover = getHoverProgress();
        float radius = 4f;

        String conflictModule = getConflictingModuleName();
        boolean hasConflict = !listening && conflictModule != null;

        int bgColor = AnimationUtil.lerpColor(theme.surfacePressed(), theme.surfaceElevated(), hover);
        int borderColor;
        if (listening) {
            borderColor = theme.accent();
        } else if (hasConflict) {
            borderColor = theme.danger();
        } else {
            borderColor = AnimationUtil.lerpColor(theme.border(), theme.borderHover(), hover);
        }

        ui.drawRoundedRect(x, y, width, height, radius, bgColor);
        ui.drawRoundedRectOutline(x, y, width, height, radius, 1f, borderColor);

        String label = listening ? "Press key..." : formatKeyName(getKeyCode());
        int textColor = listening ? theme.accent()
                : (getKeyCode() == InputConstants.UNKNOWN.getValue() ? theme.textMuted() : theme.textPrimary());

        float textCenterX = hasConflict ? x + (width - 14f) * 0.5f : x + width * 0.5f;
        ui.drawText(FontManager.MONO_MEDIUM, 11f, textCenterX, y + height * 0.5f,
                label, textColor, UiRenderer.ALIGN_CENTER | UiRenderer.ALIGN_MIDDLE);

        if (hasConflict) {
            float dotX = x + width - 10f;
            float dotY = y + height * 0.5f;
            ui.drawCircle(dotX, dotY, 5.5f, theme.danger());
            ui.drawText(FontManager.INTER_SEMIBOLD, 9f, dotX, dotY + 0.5f,
                    "!", theme.canvas(), UiRenderer.ALIGN_CENTER | UiRenderer.ALIGN_MIDDLE);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || !enabled) {
            return false;
        }
        if (button == 0 && isMouseOver(mouseX, mouseY)) {
            listening = !listening;
            return true;
        }
        if (listening) {
            listening = false;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!listening) {
            return false;
        }
        if (keyCode == KeyCodes.KEY_ESCAPE) {
            setKeyCode(InputConstants.UNKNOWN.getValue());
        } else {
            setKeyCode(keyCode);
        }
        listening = false;
        return true;
    }

    @Override
    public String getTooltip() {
        String conflict = getConflictingModuleName();
        if (conflict != null) {
            return "Keybind conflict with " + conflict;
        }
        return super.getTooltip();
    }

    public boolean isListening() {
        return listening;
    }

    public void setListening(boolean listening) {
        this.listening = listening;
    }

    public int getKeyCode() {
        return setting != null ? setting.getValue() : boundModule.getKeyCode();
    }

    public void setKeyCode(int keyCode) {
        if (setting != null) {
            setting.setValue(keyCode);
        } else {
            boundModule.setKeyCode(keyCode);
        }
    }

    public String getConflictingModuleName() {
        int key = getKeyCode();
        if (key == InputConstants.UNKNOWN.getValue()) {
            return null;
        }
        ModuleManager manager = FoxzeringClient.getModuleManager();
        if (manager == null) {
            return null;
        }
        for (Module m : manager.getAll()) {
            if (m != boundModule && m.getKeyCode() == key) {
                return m.getName();
            }
            for (Setting<?> s : m.getSettings()) {
                if (s != setting && s instanceof Setting.KeybindSetting kb && kb.getValue() == key) {
                    return m.getName();
                }
            }
        }
        return null;
    }

    private static String formatKeyName(int key) {
        if (key == InputConstants.UNKNOWN.getValue()) {
            return "None";
        }
        String name = InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString();
        if (name != null && !name.isBlank()) {
            return name.toUpperCase();
        }
        return switch (key) {
            case KeyCodes.KEY_RIGHT_SHIFT -> "RSHIFT";
            case KeyCodes.KEY_LEFT_SHIFT -> "LSHIFT";
            case KeyCodes.KEY_RIGHT_CONTROL -> "RCTRL";
            case KeyCodes.KEY_LEFT_CONTROL -> "LCTRL";
            case KeyCodes.KEY_RIGHT_ALT -> "RALT";
            case KeyCodes.KEY_LEFT_ALT -> "LALT";
            case KeyCodes.KEY_SPACE -> "SPACE";
            case KeyCodes.KEY_TAB -> "TAB";
            case KeyCodes.KEY_ENTER -> "ENTER";
            case KeyCodes.KEY_BACKSPACE -> "BKSP";
            case KeyCodes.KEY_DELETE -> "DEL";
            case KeyCodes.KEY_INSERT -> "INS";
            case KeyCodes.KEY_HOME -> "HOME";
            case KeyCodes.KEY_END -> "END";
            case KeyCodes.KEY_PAGE_UP -> "PGUP";
            case KeyCodes.KEY_PAGE_DOWN -> "PGDN";
            case KeyCodes.KEY_UP -> "UP";
            case KeyCodes.KEY_DOWN -> "DOWN";
            case KeyCodes.KEY_LEFT -> "LEFT";
            case KeyCodes.KEY_RIGHT -> "RIGHT";
            case KeyCodes.KEY_CAPS_LOCK -> "CAPS";
            default -> {
                if (key >= KeyCodes.KEY_F1 && key <= KeyCodes.KEY_F25) {
                    yield "F" + (key - KeyCodes.KEY_F1 + 1);
                }
                yield "KEY_" + key;
            }
        };
    }
}

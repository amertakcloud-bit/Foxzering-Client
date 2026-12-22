# Foxzering Client (MC 26.3) - port status

NOT COMPILED YET: build with JDK 25 (`./gradlew build`) or push to GitHub (Actions is set up).

Likely places for compile errors: GuiGraphicsExtractor calls in UiRenderer, screen input method signatures,
mixin targets (Hud.extractCrosshair, Camera.calculateFov, Gui.setScreen), key names, screenshot manager.
Custom text input may need Minecraft#onTextInputFocusChange (26.3 SDL).

Not yet redesigned to the bento layout: settings, HUD editor, screenshot manager (new colors only; settings has icons).
The title screen dropped the Language, Accessibility and Realms shortcuts.

# FOXZERING CLIENT

Premium black-and-red PvP client for **Minecraft Java 26.3** (Fabric).
HUD editor, PvP information modules, tools, a full settings GUI and JSON configuration.

| Item | Version (from the template, unchanged) |
|------|----------------------------------------|
| Minecraft | 26.3 |
| Java | 25 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.170.0+26.3 |
| Fabric Loom | 1.20-SNAPSHOT |
| Gradle | wrapper of the template |

## Build (Windows, VS Code terminal)

```bat
gradlew.bat clean build
```

PowerShell: `.\gradlew.bat clean build`. The jar is written to `build/libs/foxzering-client-1.0.0.jar`
(`*-sources.jar` is the source archive, do not install it). Full step-by-step guide in Khmer: **TUTORIAL.md**.

Install: copy the jar and the matching Fabric API jar into `.minecraft/mods` and start a Fabric 26.3 profile.
Open the menu with **Right Shift** (rebindable). Configuration lives in `.minecraft/config/foxzering/`.

## Features

* **Main GUI** - sidebar (Home, HUD, PvP, Combat, Visuals, Movement, Tools, Settings, About), search, category
  filter, per-module settings, per-module keybinds, rounded cards, outline icon set, animated switches, red glow,
  procedural FOXZERING fox logo. No emoji and no textures are used for icons.
* **Home dashboard** - FPS, ping, server, active modules, player information, versions, quick toggles.
* **PvP**: FPS, CPS, Ping, Keystrokes, Coordinates, Direction, Armor Status, Armor Durability, Potion Status.
* **Combat**: Combo Counter, Target Information, Reach Display, Attack Information.
* **Visuals**: Crosshair Customization (cross / dot / circle / cross + dot), Hit Indicator.
* **Movement**: Toggle Sprint, Toggle Sneak, Sprint Status, Movement HUD.
* **HUD editor** - drag and drop, snapping to edges / centre / other elements, resize (slider or mouse wheel),
  recolour, enable/disable (also right click), per-element and global reset, save.
* **Tools** - Screenshot Manager, Configuration Manager (profiles), Keybind Manager (conflict finder),
  HUD Editor, Performance Monitor, Server Information, Mod Information, Resource Pack Manager,
  Compatibility Checker.
* **Settings** - General, Appearance, Theme (5 accent presets), Animation, GUI Scale, Sound, Keybinds, HUD,
  Import/Export, Reset.
* **Configuration** - `config.json`, `modules.json`, `hud.json`, `profiles/`, `exports/`. Writes are atomic and run
  on a background thread; a corrupt file is renamed to `*.corrupt` and replaced by defaults.

### Fair play

Everything is informational or uses vanilla behaviour. Nothing sends or alters packets, changes reach/hitboxes or
automates actions. Toggle Sprint / Toggle Sneak simply switch on Minecraft's own sticky-key options (and restore them
on disable). Coordinates, Direction, Armor Durability, Attack Information and all Movement modules are **off by default**.
Check the rules of the server you play on.

### Known limits (by design)

* CPS is measured once per rendered frame, so it is exact only above ~60 FPS.
* A hit is "confirmed" when the target's hurt animation starts within 0.5 s of your attack (another player damaging
  the same target at the same instant can be counted). Reach is eye-to-hitbox distance measured client-side.
* No mixins are used: every feature is built on Fabric API events and HUD layers, so there is no mixin that can break
  on a Minecraft update. (The `mixin/` folder from the architecture list is therefore intentionally absent.)

## Project structure

```
src/main/java/com/foxzeringc/FoxzeringClient.java      common entrypoint (mod id, logger)
src/client/java/com/foxzeringc/client/
  FoxzeringClientClient.java   client entrypoint: wiring of events, HUD layers, keybinds
  config/    ConfigManager (JSON, profiles, import/export), GeneralConfig
  keybind/   KeybindManager (vanilla KeyMappings, conflict detection)
  modules/   Module, Category, ModuleManager, setting/ (Bool, Number, Color, Choice)
    pvp/ combat/ visuals/ movement/ tools/
  hud/       HudModule, TextHudModule, HudManager
  render/    Gfx (all drawing), Icons, Logo, Colors, Theme
  gui/       components/ (Ui toolkit, ScrollArea, ModuleList, TextField), pages/, screens/ (main window, HUD editor)
  utils/     Compat (Minecraft API access), ClickTracker, TextUtil, SystemUtil
```

## Verification status (please read)

The project was written in an environment **without internet, Gradle cache or Minecraft jars**, so it has **not been
compiled against the real Minecraft 26.3 / Fabric API sources and has not been run in the game**.
What was verified: all 71 source files compile cleanly against hand-written stubs that mirror the API signatures
used (this catches typos, missing imports and logic/type errors in FOXZERING's own code), the icon masks were
inspected, the logo/icon were rendered and `fabric.mod.json` was reviewed.

Minecraft 26.x renamed many rendering/input APIs. These are the calls based on documentation/memory that the real
compiler has not yet confirmed. If `gradlew.bat clean build` reports an error, it is most likely in one of them, and
nearly all live in two files (`utils/Compat.java`, `render/Gfx.java`):

* `GuiGraphicsExtractor`: `fill`, `fillGradient`, `text(font, String, x, y, color, shadow)`, `item(stack, x, y)`,
  `pose()`, `enableScissor/disableScissor`
* `Gui#setScreen`, `Minecraft#screen`, `Minecraft#getFps()`, `ServerData#ip/name`
* `KeyMappingHelper` package (`...client.keymapping.v1`), `KeyMapping.Category.register`, `KeyMapping#saveString`
* `HudElement#extractRenderState`, `HudElementRegistry.replaceElement`
* `Screen#extractRenderState`, `MouseButtonEvent#x()/y()/button()`, `KeyEvent#key()`
* `PackRepository` methods and `Options#updateResourcePacks` (Resource Pack Manager)

Not yet tested in game: every visual (layout, colours, glow), HUD editor dragging, key capture, the crosshair layer
replacement, resource pack toggling, screenshot deletion and all combat tracking.

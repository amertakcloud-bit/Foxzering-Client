# FOXZERING CLIENT

Premium PvP client for **Minecraft Java 26.3** (Fabric) with a desktop-style GUI (icon rail + rounded panels),
Light and Dark themes, official **Remix Icon** outline icons, smooth TrueType typography and an organised,
non-overlapping HUD.

| Item | Version (unchanged from the template) |
|------|----------------------------------------|
| Minecraft | 26.3 |
| Java | 25 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.170.0+26.3 |
| Fabric Loom | 1.20-SNAPSHOT |

## Build (Windows, VS Code terminal)

```bat
gradlew.bat clean build
```

PowerShell: `.\gradlew.bat clean build`. Output: `build/libs/foxzering-client-1.0.0.jar` (do not install `*-sources.jar`).
Install the jar and the matching Fabric API jar into `.minecraft/mods`. Open the menu with **Right Shift**.
Khmer step-by-step guide: **TUTORIAL.md**. GitHub Actions builds the same jar (`.github/workflows/build.yml`).

### Remix Icon (needs internet once, at BUILD time only)

The task `generateRemixIcons` (see `build.gradle`, `buildSrc/`, `remix-icons.txt`) downloads the official
Remix Icon 4.9.0 package once (cached in `~/.gradle/foxzering/remixicon`), extracts the listed `*-line` SVG icons,
stores the SVGs in the jar (`assets/foxzering-client/icons/svg/`) and renders each one into a smooth 48 px
texture (`textures/icon/*.png`, tinted at runtime). The running game never goes online. To use more icons add the name
to `remix-icons.txt` and map it in `render/Icons.java`.
If the download fails the build still succeeds, but the GUI then shows a small built-in fallback icon set
(pixel style) - rebuild with internet access to get the Remix icons. Icons are used under the Remix Icon License.

### Fonts

Poppins Medium/Bold (SIL OFL 1.1) are bundled as local TrueType fonts (`assets/foxzering-client/font/`) and used by
the whole GUI and HUD through Minecraft's `ttf` font provider (no pixel font).

## Features

* **GUI** - icon rail (Home, HUD, PvP, Combat, Visuals, Movement, Tools, Settings, About), card/panel layout,
  page transitions, hover/press animations, animated switches and sliders, light/dark theme with smooth cross-fade
  (rail button, Home card or Settings; saved in `config.json` as `theme.light`).
* **Modules** (19): FPS, CPS, Ping, Keystrokes, Coordinates, Direction, Armor Status, Armor Durability,
  Potion Status, Combo Counter, Target Information, Reach Display, Attack Information, Crosshair Customization,
  Hit Indicator, Toggle Sprint, Toggle Sneak, Sprint Status, Movement HUD.
* **HUD layout** - default layout by screen region: FPS/CPS/Ping/Coordinates top-left, Direction top-centre,
  Potion Status left, Armor Status/Durability right, combat info beside the crosshair and Target info below it,
  Keystrokes with Sprint Status/Movement HUD bottom-right. Automatic elements re-arrange on window or GUI-scale change
  and when elements are enabled/disabled; overlaps are pushed apart. Disabled elements wait in a tray at the bottom of
  the editor.
* **HUD editor** - drag and drop (snapping), resize (slider or wheel), colour, opacity, enable/disable (switch or
  right click), arrow-key nudging, per-element reset, **Auto-arrange**, save, **overlap detection** with pulsing red
  outlines and a warning banner (also shown on the HUD page).
* **Tools** - Screenshot Manager, Configuration Manager, Keybind Manager, HUD Editor, Performance Monitor,
  Server Information, Mod Information, Resource Pack Manager, Compatibility Checker.
* **Configuration** - `.minecraft/config/foxzering/` (`config.json`, `modules.json`, `hud.json`, `profiles/`,
  `exports/`); atomic background writes; corrupt files are renamed to `*.corrupt`.

### Fair play

Everything is informational or uses vanilla behaviour; nothing alters packets or automates actions. Coordinates,
Direction, Armor Durability, Attack Information and all Movement modules are off by default.

### Known limits

* CPS is sampled once per rendered frame (exact above ~60 FPS).
* A hit is "confirmed" when the target's hurt animation starts within 0.5 s of your attack.
* No mixins are used (Fabric API events and HUD layers only).
* Text fields read key presses: lower-case letters, digits, space, `-` and `.`.

## Project structure

```
buildSrc/                         build-time Remix Icon downloader + SVG rasteriser (plain Java)
remix-icons.txt                   list of icon names to bundle
src/main/resources/assets/foxzering-client/  lang, font (Poppins), icon.png, icons notice
src/client/java/com/foxzeringc/client/
  config/ keybind/ modules/(pvp combat visuals movement tools) hud/(HudModule, HudLayout, HudManager)
  render/ (Gfx, Theme, Icons, Logo, Colors)  gui/(components, pages, screens)  utils/ (Compat ...)
```

## Verification status (please read)

* The sources are based on the version you uploaded (which already contained your real-API fixes:
  `mc.gui.screen()`, `InputConstants.Type.KEYBOARD`).
* In the authoring environment (no internet, no Minecraft jars) all sources compile against hand-written API stubs,
  the Remix SVG converter was tested on a synthetic package, and the GUI/HUD layout was rendered offscreen in a
  simulator in both themes to check geometry. **No build against the real Minecraft 26.3 and no in-game test could be
  done there.** No JAR is included.
* New API calls that the real compiler has not yet confirmed (look here first if the build fails):
  `Style.withFont(new FontDescription.Resource(id))` and `Compat.hasResource` (`utils/Compat.java`),
  `GuiGraphicsExtractor.blit(RenderPipelines.GUI_TEXTURED, id, x, y, u, v, w, h, regionW, regionH, texW, texH, color)`
  (`render/Gfx.java`), and the `{"texture":{"blur":true}}` metadata used for smooth icon scaling.

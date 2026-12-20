# FOXZERING CLIENT

FOXZERING CLIENT is a Fabric client-side mod project for Minecraft 26.3.

## Current implementation
- Right Shift opens/closes the client menu.
- Black/red click GUI with Home, HUD, PvP, Combat, Visuals, Movement, Tools, Settings and About sections.
- Module toggle framework with persistent configuration.
- Working FPS, coordinates and facing-direction HUD toggles.
- Configuration is stored at `.minecraft/config/foxzering/client.properties`.

Some listed modules are currently placeholders and are labelled as such in the GUI. They are not advertised as implemented until their behavior is added and tested.

## Build
Use JDK 25 and run `gradlew.bat clean build` in Windows CMD, or `./gradlew clean build` on macOS/Linux. The mod JAR is generated in `build/libs/`.

See [TUTORIAL.md](TUTORIAL.md) for the Khmer build guide.

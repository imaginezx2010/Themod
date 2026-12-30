# Tha Mod: Pearl + Wind Combo

**ONE KEY. DOUBLE POWER.**

One key press runs: Ender Pearl -> Wind Charge -> restore original slot.

| | |
|---|---|
| Version | 1.0.1 |
| Minecraft | Java Edition 26.2 |
| Fabric Loader | 0.19.3 or newer |
| Fabric API | 0.152.2+26.2 or a newer 26.2 build |
| Java | 25 |

## Build

**Windows:** install JDK 25, then double-click `build.bat`.

**Any system:** run `./gradlew build`. If the wrapper files are missing, install
Gradle 9.5.1 and run `gradle build`.

**GitHub:** upload this folder to a repository. The included workflow builds the
JAR and attaches it to the run under Actions.

Output: `build/libs/ThaMod-1.0.1.jar`

## Install

1. Remove any older Tha Mod JAR from `.minecraft/mods`.
2. Copy `ThaMod-1.0.1.jar` and Fabric API into `.minecraft/mods`.
3. Start the Fabric 26.2 profile.

## Configure

- **G** runs the combo. **K** opens the settings screen.
- Both keys are in Options > Controls > Key Binds under "Tha Mod".
- Key binds are stored by Minecraft in `options.txt`.
- Other settings are stored in `config/thamod.json`.

| Setting | Default | Effect |
|---|---|---|
| Throw Delay | 10 ms | Wait between Pearl and Wind Charge, 0 to 100 ms |
| Restore Slot | On | Return to the slot you started from |
| Inventory Scan | On | Also use items from the main inventory |
| Status Messages | On | Short message above the hotbar |
| Mod Enabled | On | Master switch |

## How the timing works

The key is read on the next client tick, the same as a vanilla click. The delay
starts once the Pearl is used. The next action runs on the client thread, on the
first frame after the delay. With 0 ms both items are used in the same tick, so
the slot change is too fast to be drawn.

With Restore Slot on, the same delay is used before switching back, so the Wind
Charge slot can be seen. This wait does not slow down the throws.

The mod uses Minecraft's own item-use call. Cooldowns, latency and server rules
still apply. It never edits packets.

## Items in the main inventory

An item is moved with the normal hotbar swap. An empty slot is used first. If the
hotbar is full, a slot is borrowed and its item is swapped back afterwards. The
slot you are holding is never borrowed.

## Server rules

Many PvP servers ban input macros. Check the rules before using this online.

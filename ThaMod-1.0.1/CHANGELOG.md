# Changelog

## 1.0.1

- Rebuilt all classes from source for Java 25 and Minecraft 26.2.
- Added a build check that parses every class file. A damaged class now fails the
  build instead of crashing the game.
- Combo: Ender Pearl, Wind Charge, restore slot, from one key.
- Delay from 0 to 100 ms, default 10 ms, with presets.
- Main inventory support that swaps borrowed items back.
- Settings screen, key capture and status messages.
- Automatic recovery after death, disconnect, world change or an error.

## 1.0.0

- Crashed at startup with an `IllegalArgumentException` in ASM `ClassReader`.

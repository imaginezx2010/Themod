# Technical report: 1.0.1

## The 1.0.0 crash

    java.lang.IllegalArgumentException
        at org.objectweb.asm.ClassReader.<init>
        at net.fabricmc.loader.impl.transformer.FabricTransformer.transform

In ASM, the `ClassReader` constructor throws this exception in two places:

1. The class version is too new. Message: "Unsupported class file major version N".
2. A constant-pool entry has an unknown tag. No message.

The reported trace has no message, so it matches case 2: a damaged or invalid
class file. The 1.0.0 JAR and source were not available, so the exact file has not
been identified. To find it, run:

    java tools/VerifyJar.java path/to/old/ThaMod.jar

Common causes are class files written without a real compiler, or binary files
processed as text. This project filters only `fabric.mod.json` for that reason.

## Confirmed while writing this version

- Fabric Loader 0.19.3 is published and listed for Minecraft 26.2. It is no longer
  the newest loader. Newer versions also work.
- Fabric API 0.152.2+26.2 requires Loader 0.18.4 or newer.
- 26.2 names were compared with Fabric documentation and open-source 26.2 mods.

## Runs during `gradle build`

- Compiling all classes with `--release 25`.
- Unit tests: slot planning, delay limits, config saving, damaged config recovery.
- `verifyJar`: class structure, class version, entrypoints and resources.

## Not performed by the author

- The project has NOT been compiled in the environment where it was written.
- It has NOT been run in Minecraft or with FastClient.

## In-game checklist

- [ ] Game reaches the title screen
- [ ] "Tha Mod" appears in Key Binds, and a new key works without a restart
- [ ] Combo with both items in the hotbar
- [ ] Combo with either item in the main inventory
- [ ] Combo with a full hotbar: borrowed item returns
- [ ] Missing item: message shown, nothing thrown
- [ ] No activation in chat or the inventory
- [ ] Holding the key runs the combo once
- [ ] Death and disconnect during the combo: next combo works
- [ ] Settings are kept after a restart

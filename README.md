# AppleSkin for Geyser

Shows Bedrock players saturation, exhaustion and what held food would restore, like the Java mod AppleSkin. Based on [AppleSkin](https://github.com/squeek502/AppleSkin) by squeek502, which is in the public domain (Unlicense).

![Holding a steak shows how much hunger and saturation it gives, with saturation as a gold outline on the hunger bar](screenshots/food-info.png)

![The steak popup in daylight](screenshots/food-info-day.png)

## Install

1. Put the jar from [Releases](../../releases) into the server's `mods` folder, next to Fabric API and Geyser-Fabric.
2. Put the `.mcpack` into `config/Geyser-Fabric/packs`.
3. Restart the server.

Made for Minecraft 26.4.1.

## Commands

- `/appleskin` turns it on or off

## Build

Needs Java 25. Put a Geyser-Fabric jar into `libs`, then run `./gradlew build`. The mod ends up in `build/libs`.

`pack` is the resource pack. To make the `.mcpack`, zip what is inside that folder. The scripts in `tools` generated it. They read Minecraft's own files and have fixed paths in them, so they need changing before they run anywhere else.

## License

[GPL 3.0](LICENSE). See [NOTICE](NOTICE) for what it doesn't cover.

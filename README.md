# Trader Bell

Rings a bell, shows a toast and highlights the wandering trader when one arrives near you.

When a wandering trader comes near you, Trader Bell lets you know:

- a toast in the corner of the screen (drawn by [Immersive Messages](https://modrinth.com/mod/immersive-messages-api)),
  with which way the trader is and how far,
- a bell rings,
- the trader is outlined for a minute, also through walls, so you can find it.

It is client side only and works on any server, vanilla included: it watches the mobs the server already sends your
game, and the outline is drawn by your game alone (the trader gets no Glowing effect, other players see nothing).

Settings are in `config/traderbell-client.toml`: radius, toast on/off and duration, direction line, sound on/off, sound
id, volume and pitch, highlight on/off, highlight seconds and color.

Requires [TxniLib](https://modrinth.com/mod/txnilib) and Immersive Messages (and Fabric API on Fabric).

Built from one source tree for Fabric, NeoForge and Forge across Minecraft versions with
[Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```

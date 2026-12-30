# Portal Gun

Fire two portals, look through one, and step out of the other. This **Minecraft 1.21.1** mod for **NeoForge** lets you send water, energy pellets, and even turret fire through the same pair.

<img src="images/test-chamber.webp" width="100%" alt="A player holding the Portal Gun beside a cake, a sentry turret, an Aerial Faith Plate, and an orange portal in the badlands">

## Getting started

Use Java 21 and NeoForge 21.1.x. [Build the mod](#building-from-source) and place the resulting JAR in your instance’s `mods` folder. Immersive Portals is already bundled with the mod.

**Whitelist mode is enabled on this branch.** Only players on the server’s whitelist or the [mod’s built-in list](src/main/java/github/meloweh/portalgun/server/PortalGunWhitelistMode.java) can keep mod items and use the recipes. If you’re on either list and don’t have a Portal Gun, press **G** to receive one.

Hold the Portal Gun and aim at a flat wall at least two blocks tall. Left-click to open a blue portal, then right-click another wall to open an orange one. Fire either color again to move just that end of the pair.

### Default controls

| Input | Action |
| --- | --- |
| Left-click | Fire the blue portal |
| Right-click | Fire the orange portal |
| **G** | Grab or release a block or entity |
| Tap **R** | Close both portals |
| Hold **R** and left-click | Close only the blue portal |
| Hold **R** and right-click | Close only the orange portal |

If you’re carrying something, press **G** to release it before firing again.

## Crafting a Portal Gun

Smelt eight Ender Pearls into **Ender Pearl Dust**. Surround a Nether Star with all eight pieces of dust to craft a **Miniature Black Hole**. Place it in the center of the crafting table and arrange the remaining ingredients as shown below.

| Row | Left | Center | Right |
| --- | --- | --- | --- |
| Top | Obsidian | Iron Ingot | Iron Ingot |
| Middle | Diamond | Miniature Black Hole | Iron Ingot |
| Bottom | Iron Ingot | Obsidian | Iron Ingot |

<p align="center">
  <img src="images/miniature-black-hole.webp" width="40%" alt="The Miniature Black Hole held in first person">
  <img src="images/portal-gun.webp" width="23%" alt="Close-up of the Portal Gun and its three prongs">
  <img src="images/linked-portals.webp" width="32.5%" alt="Linked blue and orange portals on wooden walls beside a house">
</p>

## Test chamber ideas

**Make a waterfall.** Place one portal against the side of a pool and the other on the underside of an overhang. Water flows out of the overhead portal.

<img src="images/portal-waterfall.webp" width="100%" alt="Water from a blue portal in a pool pours out of an orange portal overhead">

**Open a door around a corner.** Power a High Energy Pellet Launcher with redstone. Route the pellet through a portal into a Catcher and wire the Catcher’s redstone output to the door.

<img src="images/high-energy-pellet.webp" width="100%" alt="A glowing pellet travels from a redstone-powered launcher toward a catcher">

**Give a turret a new line of sight.** Sentry Turrets can spot and shoot targets through linked portals. Try moving the exit while keeping the turret in place.

<img src="images/sentry-turret-and-warden.webp" width="100%" alt="A Sentry Turret fires at a Warden across a grassy field">

## Building from source

Set `JAVA_HOME` to a JDK 21 installation. The command below overrides the machine-specific JDK path in [gradle.properties](gradle.properties) for this build.

```sh
./gradlew -Dorg.gradle.java.home="$JAVA_HOME" build
```

The mod JAR is written to `build/libs/`.

## Credits

- **iChun** created the original Portal Gun mod.
- **Meloweh** ported the mod to Minecraft 1.21.1 on NeoForge.
- **Immersive Portals** powers the views through linked portals.
- **Valve** created *Portal* and *Portal 2* and the sounds used in the mod.

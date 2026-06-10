# True Clothes

*[Русская версия](README.ru.md)*

A NeoForge mod that adds clothing painted **directly onto the player's skin**. Garments are
drawn in the ordinary 64×64 skin layout and composited onto whatever skin a player is wearing,
so a t-shirt follows the body exactly the way the skin does — no armor model, no floating layer.

> **Minecraft 1.21.1 · NeoForge · Java 21**

## What it does

- **Four clothing slots** — head, chest, legs, feet — each with two sub-slots, so you can wear
  up to eight garments at once.
- **Layering by equip order.** Pieces render in the order you put them on, so you can tuck a
  shirt into pants or throw a coat over everything just by changing what you equip last.
- **A dedicated wardrobe screen.** Open it from the button next to the inventory's player model,
  or with a keybind (default **N**).
- **Dyeing.** Dyeable garments can be colored by crafting them with dyes (averaged like leather
  armor) or from the palette in the wardrobe screen. A per-garment mask keeps logos and trim a
  fixed color while the rest takes the dye.
- **Slim and wide body support.** Garments can ship separate textures for Alex/Steve arm widths.
- **Everyone sees your outfit.** Worn clothing is synced to nearby players.
- **Fully data-driven.** New clothing is a JSON file plus a PNG in a datapack — no resource pack
  and no recompile. The server ships the textures to every client, so everyone sees the same
  garments.

## Built-in clothing

The mod ships with a handful of garments to start from: a plain and a Creeper t-shirt, a blazer,
jeans, and a techno jacket/pants set. They appear in the **True Clothes** creative tab, where
each item shows an auto-generated front-view icon.

## Creating your own clothing

Anyone can add garments with a datapack — no Java required. A garment is a JSON definition
(slot, name, textures, optional dyeing) next to a 64×64 skin-layout PNG. The full walkthrough,
including the dye-mask format and copy-paste examples, is in
**[CLOTHING_DATAPACK.md](CLOTHING_DATAPACK.md)**.

To help cut garments out of an existing skin, `tools/masks/` contains ready-made editor masks
for every body part and a few presets (`shirt`, `vest`, `pants`, `shorts`, `hat`, `full`), plus
a colored region reference. Regenerate them with `python tools/gen_masks.py`.

## Configuration

- **Inventory button position** (client) — `config/trueclothes-client.toml`. Moves the wardrobe
  button relative to the inventory window.
- **Dyeing** (server) — `dyeingEnabled` in `config/trueclothes-common.toml`. Turns dyeing
  (crafting and the in-screen palette) on or off server-wide.

## Building from source

A self-contained ModDevGradle setup — NeoForge `21.1.233`, plugin `net.neoforged.moddev 2.0.141`,
Gradle 8.8, Java 21.

```
./gradlew runClient                     # launch the dev client
./gradlew build                         # produce the jar
./gradlew copyToMods -PmodsDir=<path>   # build and drop the jar into a mods folder
```

## License

MIT.

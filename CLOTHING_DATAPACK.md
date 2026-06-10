# Creating clothing with a datapack

*[Русская версия](CLOTHING_DATAPACK.ru.md)*

True Clothes is fully data-driven: a new garment is just a JSON file + a PNG, dropped into a
datapack. No code, no resource pack, no recompile. The server reads the files and ships the
textures to every client automatically, so everyone sees the same clothing.

This guide is self-contained — you don't need to touch the mod's source.

---

## 1. Make a datapack

A datapack can live in a world (`saves/<world>/datapacks/<yourpack>/`) or in the global
`config/.../` depending on your launcher; the per-world location is simplest.

Minimal skeleton:

```
<yourpack>/
├── pack.mcmeta
└── data/
    └── mypack/
        └── clothing/
            ├── hoodie.json
            └── hoodie_m.png
```

`pack.mcmeta` (data pack format **48** = Minecraft 1.21 / 1.21.1):

```json
{
  "pack": {
    "pack_format": 48,
    "description": "My clothing"
  }
}
```

`mypack` is your namespace — pick anything lowercase (`a-z0-9_`). It becomes part of every
garment id.

---

## 2. The definition file

Path: `data/<namespace>/clothing/<id>.json`. The **id** is the filename without `.json`, so
`data/mypack/clothing/hoodie.json` → id `mypack:hoodie`.

Full example with every field:

```json
{
  "slot": "chest",
  "name": { "en_us": "Hoodie", "ru_ru": "Худи" },
  "textures": {
    "male":   "mypack:clothing/hoodie_m.png",
    "female": "mypack:clothing/hoodie_f.png"
  },
  "dye": {
    "dyeable": true,
    "mask": "mypack:clothing/hoodie_dye.png",
    "default": "#FFFFFF"
  },
  "rarity": "common",
  "translucent": false,
  "description": { "en_us": "Comfy.", "ru_ru": "Уютное." }
}
```

### Fields

| Field | Required | Meaning |
|---|---|---|
| `slot` | yes | Clothing slot: `head`, `chest`, `legs`, or `feet`. |
| `name` | yes | Display name per language code; `en_us` is the fallback. |
| `textures.male` | yes | Texture worn on **wide** ("Steve") bodies. A path to a PNG under `data/`. |
| `textures.female` | no | Texture worn on **slim** ("Alex") bodies. If omitted, slim bodies use `male`. |
| `dye` | no | Dyeing settings (see below). Omit for a non-dyeable garment. |
| `dye.dyeable` | no | `true` to allow dyeing (crafting with dyes + in-screen palette). Default `false`. |
| `dye.mask` | no | Grayscale PNG: brighter pixel = more tint applied there. Omit to tint the whole garment. |
| `dye.default` | no | Default color `#RRGGBB`. Default `#FFFFFF`. |
| `rarity` | no | `common`, `uncommon`, `rare`, `epic`. Default `common`. |
| `translucent` | no | `true` to alpha-blend instead of overwrite (visors, tints). Default `false`. |
| `description` | no | Optional lore line per language code. |

Texture/mask paths are normal resource locations: `mypack:clothing/hoodie_m.png` resolves to
`data/mypack/clothing/hoodie_m.png`. Put the PNGs anywhere under your namespace's `data/`
folder and point at them.

---

## 3. The texture

Garment textures use the **standard 64×64 player-skin UV layout**: the same map a normal skin
uses. Paint the garment on the body parts it covers and leave everything else **transparent**.
At render time those pixels are composited onto the player's skin, so the cloth follows the
body and inherits the skin's shape.

- Size: **64×64**, RGBA (transparency matters).
- A garment may cover anything from one body part to the whole skin.
- Where it overwrites the base layer, the matching second layer (jacket/sleeves/hat/pants
  overlay) is cleared automatically over those pixels, so a multi-layer skin won't hide it.
- `male` is drawn for wide bodies, `female` for slim. Drawing both fixes the 1px arm offset
  slim skins otherwise get.

### Cutting a garment out of a skin

The mod ships editor masks for every body region in [`tools/masks/`](tools/masks/):

> open a skin in an image editor → open a part/preset mask → select by the mask's alpha →
> invert → delete.

What remains (transparent except the region you kept) is a ready garment texture. See the
main [README](README.md) for the mask list.

### Dye mask

If `dye.mask` is set, it's a grayscale PNG in the same 64×64 layout. Each pixel's brightness is
how strongly the dye tints the garment pixel underneath — **white = full tint, black = none**.
That keeps part of a garment a fixed color while the rest dyes.

Worked example — the built-in **Creeper T-Shirt**
([`tshirt_creeper.json`](src/main/resources/data/trueclothes/clothing/tshirt_creeper.json)):

| Garment texture | Dye mask |
|---|---|
| ![texture](docs/img/creeper_texture.png) | ![mask](docs/img/creeper_dye_mask.png) |

The body and sleeves are **white** in the mask, so they take the dye; the creeper face is
**black**, so it stays dark on any color. Note the body is a **white** base — a white base dyes
cleanly (the dye multiplies the texture), which is why dyeable garments should be light, not
pre-colored.

### Examples in this repo

Real, working files to copy from (under `src/main/resources/data/trueclothes/clothing/`):

- [`blazer_m.png`](src/main/resources/data/trueclothes/clothing/blazer_m.png) — a plain garment texture.
- [`tshirt_creeper_m.png`](src/main/resources/data/trueclothes/clothing/tshirt_creeper_m.png) +
  [`tshirt_creeper_dye.png`](src/main/resources/data/trueclothes/clothing/tshirt_creeper_dye.png) —
  the dyeable garment-with-a-fixed-logo shown above.
- [`jeans_m.png`](src/main/resources/data/trueclothes/clothing/jeans_m.png) +
  [`jeans_dye.png`](src/main/resources/data/trueclothes/clothing/jeans_dye.png) — denim that dyes
  but keeps its waistband.

Body-region layout reference: [`tools/masks/regions_reference_x8.png`](tools/masks/regions_reference_x8.png).

---

## 4. Load it and get it in game

1. Place the datapack, then in the world run **`/reload`** (or rejoin the world).
2. Check it loaded: the log shows `Loaded N clothing definition(s)` (server) and
   `Received N clothing definition(s) from server` (client).
3. **Creative:** the garment appears in the **True Clothes** tab; its inventory icon (a
   front view) is generated automatically.
4. **Survival / commands:**
   `/give @s trueclothes:clothing[trueclothes:definition="mypack:hoodie"]`
   With a dye color: `...[trueclothes:definition="mypack:hoodie",trueclothes:dye=16711680]`
   (the dye value is a decimal RGB int; `16711680` = red).

Wearing it: open the inventory, click the clothing button by the player model (or press the
keybind, default **N**), and place the garment in its slot.

---

## 5. Dyeing

If a garment is `dyeable`:

- **Crafting:** put the garment + one or more dyes together in a crafting grid → it takes the
  averaged dye color (like leather armor).
- **In-screen palette:** in the clothing screen, the swatch row dyes your most-recently-worn
  dyeable garment; the last swatch clears the dye.

Dyeing can be turned off server-wide via the `dyeingEnabled` option in
`config/trueclothes-common.toml`.

---

## 6. Multiple garments & layering

- Each clothing type has **two sub-slots**; you can wear two garments of the same type.
- Garments render in the **order you put them on** — later on top. So equip a shirt then
  pants to tuck the shirt in, or throw a coat on last to cover everything.

---

## 7. Troubleshooting

- **Garment missing after /reload:** check `logs/latest.log` for `Skipping invalid clothing
  definition` — usually a bad `slot`, a malformed JSON, or a texture path that doesn't resolve
  to a real file under `data/`.
- **Texture not found:** the path in `textures`/`dye.mask` must point at an existing PNG under
  `data/<namespace>/...` (mind the `.png` extension and the namespace).
- **Nothing in the creative tab:** definitions sync on join/`/reload`; if you opened creative
  before that, reopen it.
- **Wrong on slim skins:** add a `female` texture cut for the slim model.

---

## 8. Minimal copy-paste example

`pack.mcmeta`
```json
{ "pack": { "pack_format": 48, "description": "My clothing" } }
```

`data/mypack/clothing/scarf.json`
```json
{
  "slot": "chest",
  "name": { "en_us": "Scarf" },
  "textures": { "male": "mypack:clothing/scarf_m.png" },
  "dye": { "dyeable": true }
}
```

`data/mypack/clothing/scarf_m.png` — a 64×64 skin-layout PNG **you draw**, transparent except
the scarf. (`mypack` is your namespace; for a real, ready file to start from, copy one of the
[examples above](#examples-in-this-repo).)

Run `/reload`, find **Scarf** in the True Clothes creative tab, wear it, dye it.
```

# True Clothes

*[Русская версия](README.ru.md)*

Clothing painted **directly onto the player's skin**, authored in the standard 64×64
skin UV layout — not armor, not a floating layer. The core idea: take a skin, cut away
everything but (say) the torso, and you have a t-shirt that matches that skin.

## Status — v1

- One clothing slot, stored per-player in a Data Attachment (`ItemStackHandler(1)`).
- Its own screen, opened with a keybind (default **N**).
- Rendering: a mixin on `PlayerRenderer.getTextureLocation` returns a skin that has the
  clothing overlay baked in. The base skin is read back **from the GPU**, so it works for
  both default and downloaded skins without touching the disk skin cache.
- Equipment is synced to nearby clients so others see your clothes.

Target: **Minecraft 1.21.1 / NeoForge (Mojmap, Java 21).**

## Building

Self-contained ModDevGradle setup (same layout as the sibling `CC rideable` project):
NeoForge `21.1.233`, plugin `net.neoforged.moddev 2.0.141`, Gradle 8.8, Java 21.

```
./gradlew runClient        # launch the dev client
./gradlew build            # produce the jar
./gradlew copyToMods -PmodsDir=<path>   # build + drop the jar into a mods folder
```

The mixin config is declared in `neoforge.mods.toml` (`[[mixins]] config = "..."`). Modern
NeoForge runs on official (Mojmap) names at runtime, so no refmap is generated or needed.

## Authoring masks — cutting a garment out of a skin

`tools/masks/` holds ready-to-use editor masks for the 64x64 skin layout (regenerate with
`python tools/gen_masks.py`):

- `parts/<part>.png` — one mask per body part (head, torso, right_arm, jacket, pants, …).
- `presets/<preset>.png` — unions: `shirt`, `vest`, `pants`, `shorts`, `hat`, `full`.
- `regions_reference.png` (+ `_x8` upscaled) — every zone in a distinct colour.

Each mask is opaque-white on the kept region, transparent elsewhere. Workflow in any editor:

> open skin → open a part/preset mask → select by the mask's alpha → invert → delete.

What remains is a clothing texture (transparent except the garment) that drops into
`assets/trueclothes/textures/clothing/`. The in-game twin of this is
`client.skin.ClothingMaskTool.cut(skin, regions)`, which uses the exact same rectangles
(`skin.SkinRegions`) — so a garment cut in code matches one cut by hand.

## Assets you still need to provide (binary, not generated here)

- `assets/trueclothes/textures/clothing/tshirt.png` — **64×64 skin-layout** overlay:
  transparent everywhere except the shirt pixels. This is what gets composited onto skins.
- `assets/trueclothes/textures/item/tshirt.png` — 16×16 inventory icon for the item.

## Known v1 limitations / next steps

- **Overlay is a hard alpha-over.** Semi-transparent clothing pixels overwrite rather than
  blend; switch `SkinCompositor.composite` to proper alpha blending if you want soft edges.
- **Cache eviction is lazy.** Composited dynamic textures are keyed by entity id and only
  rebuilt when skin/clothing changes; they are not freed when a player leaves view. Hook
  an entity-leave/section-unload event and call `SkinCompositor.forget(entityId)`.
- **Equipment syncs on GUI close** (`ClothingMenu.removed`) plus on login / start-tracking.
  Good enough for v1; for instant feedback, also sync on slot change.
- **64×64 assumed.** `SkinCompositor` reads a fixed 64×64; legacy 64×32 skins are converted
  by vanilla before upload, so this holds for the registered skin texture.
- **Authoring tool ("cut a shirt from a skin")** is not built yet — that's the headline
  feature for a later version (an in-game/util step that masks a source skin down to a
  garment region and writes the clothing PNG).

## Verify-against-build checklist (APIs that move between versions)

If something doesn't resolve, these are the usual suspects for 1.21.1:
- `NativeImage#getPixelRGBA` / `setPixelRGBA` and `downloadTexture(int, boolean)`.
- `RenderSystem.bindTexture(int)` vs `GlStateManager._bindTexture(int)`.
- `PacketDistributor.sendToPlayersTrackingEntityAndSelf` / `sendToPlayer` / `sendToServer`.
- `AttachmentType.serializable(...)` builder shape.
- `ClientTickEvent.Post`, `RegisterMenuScreensEvent`, `RegisterKeyMappingsEvent`.
- Mixin target name `getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)...`.

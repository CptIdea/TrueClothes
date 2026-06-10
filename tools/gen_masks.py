#!/usr/bin/env python
"""
Generate authoring masks for the standard 64x64 Minecraft skin UV layout.

For each body part we know exactly which rectangles of the 64x64 sheet are used
(the 6 cube faces). A "keep" mask paints those pixels opaque white and leaves the
rest transparent, so in any image editor you can:

    load skin  ->  load a part mask  ->  select by the mask's alpha  ->
    invert  ->  delete  ==>  only that body part remains = a garment.

Outputs (all 64x64 unless noted), under tools/masks/:
    parts/<part>.png          one mask per base/overlay part
    presets/<preset>.png      unions of parts (shirt, pants, ...)
    regions_reference.png     every zone in a distinct colour
    regions_reference_x8.png  the same, scaled 8x for eyeballing

This mirrors me.cptidea.trueclothes.skin.SkinRegions on the Java side — keep them
in sync if you tweak the rectangles.

Run:  python tools/gen_masks.py     (requires Pillow)
"""
import os
from PIL import Image

SIZE = 64
WHITE = (255, 255, 255, 255)
CLEAR = (0, 0, 0, 0)

# (x, y, w, h) face rectangles per part, WIDE (classic, 4px arm) model.
# Slim (3px) arms differ; see SkinRegions.java notes. v1 ships wide masks.
PARTS = {
    # --- base layer ---
    "head":       [(8, 0, 8, 8), (16, 0, 8, 8), (0, 8, 8, 8), (8, 8, 8, 8), (16, 8, 8, 8), (24, 8, 8, 8)],
    "torso":      [(20, 16, 8, 4), (28, 16, 8, 4), (16, 20, 4, 12), (20, 20, 8, 12), (28, 20, 4, 12), (32, 20, 8, 12)],
    "right_arm":  [(44, 16, 4, 4), (48, 16, 4, 4), (40, 20, 4, 12), (44, 20, 4, 12), (48, 20, 4, 12), (52, 20, 4, 12)],
    "left_arm":   [(36, 48, 4, 4), (40, 48, 4, 4), (32, 52, 4, 12), (36, 52, 4, 12), (40, 52, 4, 12), (44, 52, 4, 12)],
    "right_leg":  [(4, 16, 4, 4), (8, 16, 4, 4), (0, 20, 4, 12), (4, 20, 4, 12), (8, 20, 4, 12), (12, 20, 4, 12)],
    "left_leg":   [(20, 48, 4, 4), (24, 48, 4, 4), (16, 52, 4, 12), (20, 52, 4, 12), (24, 52, 4, 12), (28, 52, 4, 12)],
    # --- overlay (second) layer ---
    "hat":          [(40, 0, 8, 8), (48, 0, 8, 8), (32, 8, 8, 8), (40, 8, 8, 8), (48, 8, 8, 8), (56, 8, 8, 8)],
    "jacket":       [(20, 32, 8, 4), (28, 32, 8, 4), (16, 36, 4, 12), (20, 36, 8, 12), (28, 36, 4, 12), (32, 36, 8, 12)],
    "right_sleeve": [(44, 32, 4, 4), (48, 32, 4, 4), (40, 36, 4, 12), (44, 36, 4, 12), (48, 36, 4, 12), (52, 36, 4, 12)],
    "left_sleeve":  [(52, 48, 4, 4), (56, 48, 4, 4), (48, 52, 4, 12), (52, 52, 4, 12), (56, 52, 4, 12), (60, 52, 4, 12)],
    "right_pants":  [(4, 32, 4, 4), (8, 32, 4, 4), (0, 36, 4, 12), (4, 36, 4, 12), (8, 36, 4, 12), (12, 36, 4, 12)],
    "left_pants":   [(4, 48, 4, 4), (8, 48, 4, 4), (0, 52, 4, 12), (4, 52, 4, 12), (8, 52, 4, 12), (12, 52, 4, 12)],
}

# Garment presets = unions of whole parts (base + matching overlay).
PRESETS = {
    "shirt":  ["torso", "jacket", "right_arm", "right_sleeve", "left_arm", "left_sleeve"],
    "vest":   ["torso", "jacket"],
    "pants":  ["right_leg", "right_pants", "left_leg", "left_pants"],
    "hat":    ["hat"],
    "shorts": ["right_leg", "right_pants", "left_leg", "left_pants"],  # trim height in editor
    "full":   list(PARTS.keys()),
}

# Distinct colours for the reference sheet.
COLORS = {
    "head": (255, 224, 189, 255), "hat": (255, 160, 120, 255),
    "torso": (90, 160, 255, 255), "jacket": (60, 110, 200, 255),
    "right_arm": (120, 220, 120, 255), "right_sleeve": (70, 170, 70, 255),
    "left_arm": (180, 240, 130, 255), "left_sleeve": (120, 190, 80, 255),
    "right_leg": (230, 200, 90, 255), "right_pants": (190, 160, 50, 255),
    "left_leg": (240, 170, 90, 255), "left_pants": (200, 130, 50, 255),
}

ROOT = os.path.dirname(os.path.abspath(__file__))
MASKS = os.path.join(ROOT, "masks")


def fill(img, rects, color):
    px = img.load()
    for (x, y, w, h) in rects:
        for j in range(y, y + h):
            for i in range(x, x + w):
                px[i, j] = color


def mask_for(parts):
    img = Image.new("RGBA", (SIZE, SIZE), CLEAR)
    for p in parts:
        fill(img, PARTS[p], WHITE)
    return img


def main():
    os.makedirs(os.path.join(MASKS, "parts"), exist_ok=True)
    os.makedirs(os.path.join(MASKS, "presets"), exist_ok=True)

    for name, rects in PARTS.items():
        img = Image.new("RGBA", (SIZE, SIZE), CLEAR)
        fill(img, rects, WHITE)
        img.save(os.path.join(MASKS, "parts", f"{name}.png"))

    for name, parts in PRESETS.items():
        mask_for(parts).save(os.path.join(MASKS, "presets", f"{name}.png"))

    ref = Image.new("RGBA", (SIZE, SIZE), CLEAR)
    for name, rects in PARTS.items():
        fill(ref, rects, COLORS[name])
    ref.save(os.path.join(MASKS, "regions_reference.png"))
    ref.resize((SIZE * 8, SIZE * 8), Image.NEAREST).save(os.path.join(MASKS, "regions_reference_x8.png"))

    total = len(PARTS) + len(PRESETS) + 2
    print(f"Wrote {total} files to {MASKS}")


if __name__ == "__main__":
    main()

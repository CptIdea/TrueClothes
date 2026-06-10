#!/usr/bin/env python
"""
Generate placeholder runtime assets so the mod is testable end-to-end before real
art exists. Replace these with hand-drawn textures later.

  assets/trueclothes/textures/clothing/tshirt.png  -- 64x64 skin-layout overlay
                                                       (torso + arms filled red)
  assets/trueclothes/textures/item/tshirt.png      -- 16x16 inventory icon
"""
import os
from PIL import Image
from gen_masks import PARTS, SIZE, fill, CLEAR  # reuse the region table

ROOT = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(ROOT, "..", "src", "main", "resources", "assets", "trueclothes", "textures")

SHIRT = (198, 64, 64, 255)
SHIRT_SHADE = (168, 48, 48, 255)


def make_clothing():
    img = Image.new("RGBA", (SIZE, SIZE), CLEAR)
    for part in ("torso", "right_arm", "left_arm"):
        fill(img, PARTS[part], SHIRT)
    # cheap shading: darken the back/side faces a touch so it's not flat
    fill(img, [(32, 20, 8, 12), (16, 20, 4, 12)], SHIRT_SHADE)   # torso back + right side
    out = os.path.join(ASSETS, "clothing")
    os.makedirs(out, exist_ok=True)
    img.save(os.path.join(out, "tshirt.png"))


def make_icon():
    img = Image.new("RGBA", (16, 16), CLEAR)
    px = img.load()
    # blocky t-shirt glyph
    body = [(4, 5, 8, 9)]          # torso
    sleeves = [(2, 5, 2, 3), (12, 5, 2, 3)]
    collar = [(6, 4, 4, 1)]
    for (x, y, w, h) in body + sleeves + collar:
        for j in range(y, y + h):
            for i in range(x, x + w):
                px[i, j] = SHIRT
    out = os.path.join(ASSETS, "item")
    os.makedirs(out, exist_ok=True)
    img.save(os.path.join(out, "tshirt.png"))


if __name__ == "__main__":
    make_clothing()
    make_icon()
    print("Wrote placeholder tshirt clothing + item icon")

#!/usr/bin/env python
"""
Generate example dye masks (grayscale, 64x64 skin layout) for the dyeable built-in garments.

A dye mask says how strongly each pixel is tinted by the dye: white = full tint, black = none.
These double as the worked examples linked from CLOTHING_DATAPACK.md.

  data/trueclothes/clothing/tshirt_white_dye.png  -- body dyes, sleeves stay white
  data/trueclothes/clothing/jeans_dye.png         -- denim dyes, waistband stays dark
"""
import os
from PIL import Image
from gen_masks import PARTS
from gen_clothes import creeper_face_pixels

TOP, BOTTOM, RIGHT, FRONT, LEFT, BACK = range(6)
WHITE = (255, 255, 255, 255)
BLACK = (0, 0, 0, 255)

ROOT = os.path.dirname(os.path.abspath(__file__))
DST = os.path.join(ROOT, "..", "src", "main", "resources", "data", "trueclothes", "clothing")


def fill(px, rect, color):
    x, y, w, h = rect
    for j in range(y, y + h):
        for i in range(x, x + w):
            px[i, j] = color


def new_black():
    img = Image.new("RGBA", (64, 64), BLACK)
    return img, img.load()


def tshirt_mask():
    # torso dyeable (white), arms not (left black) -> colored body, white sleeves
    img, px = new_black()
    for fi in range(6):
        fill(px, PARTS["torso"][fi], WHITE)
    img.save(os.path.join(DST, "tshirt_white_dye.png"))


def jeans_mask():
    # legs dyeable, but keep the top 2 rows (waistband) undyed
    img, px = new_black()
    for leg in ("right_leg", "left_leg"):
        for fi in range(6):
            fill(px, PARTS[leg][fi], WHITE)
        for fi in (RIGHT, FRONT, LEFT, BACK):
            x, y, w, h = PARTS[leg][fi]
            fill(px, (x, y, w, 2), BLACK)  # waistband stays dark
    img.save(os.path.join(DST, "jeans_dye.png"))


def creeper_mask():
    # body + short sleeves dye; the creeper face on the chest stays dark
    img, px = new_black()
    for fi in range(6):
        fill(px, PARTS["torso"][fi], WHITE)
    for arm in ("right_arm", "left_arm"):
        fill(px, PARTS[arm][TOP], WHITE)
        for fi in (RIGHT, FRONT, LEFT, BACK):
            x, y, w, h = PARTS[arm][fi]
            fill(px, (x, y, w, min(4, h)), WHITE)  # short sleeve
    for (x, y) in creeper_face_pixels():
        px[x, y] = BLACK
    img.save(os.path.join(DST, "tshirt_creeper_dye.png"))


def main():
    os.makedirs(DST, exist_ok=True)
    tshirt_mask()
    jeans_mask()
    creeper_mask()
    print("Wrote tshirt_white_dye.png, jeans_dye.png, tshirt_creeper_dye.png")


if __name__ == "__main__":
    main()

#!/usr/bin/env python
"""
Build a front-view inventory icon for every clothing texture, by lifting the FRONT
cube faces out of the 64x64 skin layout and arranging them as a little humanoid front.
Run after gen_clothes.py / after adding any clothing texture.

  reads  assets/trueclothes/textures/clothing/*.png
  writes assets/trueclothes/textures/item/<name>.png   (16x16)
"""
import os
import glob
from PIL import Image

# FRONT face of each part in the 64x64 sheet.
FRONT = {
    "head": (8, 8, 8, 8),
    "torso": (20, 20, 8, 12),
    "right_arm": (44, 20, 4, 12),
    "left_arm": (36, 52, 4, 12),
    "right_leg": (4, 20, 4, 12),
    "left_leg": (20, 52, 4, 12),
}
# Where each face goes in a 16x32 front-view canvas (player's right on screen-left).
PLACE = {
    "head": (4, 0),
    "right_arm": (0, 8),
    "torso": (4, 8),
    "left_arm": (12, 8),
    "right_leg": (4, 20),
    "left_leg": (8, 20),
}

ROOT = os.path.dirname(os.path.abspath(__file__))
CLOTH = os.path.join(ROOT, "..", "src", "main", "resources", "assets", "trueclothes", "textures", "clothing")
ITEM = os.path.join(ROOT, "..", "src", "main", "resources", "assets", "trueclothes", "textures", "item")


def build(path):
    src = Image.open(path).convert("RGBA")
    canvas = Image.new("RGBA", (16, 32), (0, 0, 0, 0))
    for part, (px0, py0) in PLACE.items():
        fx, fy, fw, fh = FRONT[part]
        face = src.crop((fx, fy, fx + fw, fy + fh))
        if face.getbbox() is None:
            continue
        canvas.paste(face, (px0, py0), face)
    if canvas.getbbox() is None:
        return None
    # fit 16x32 -> 8x16 (keep 1:2 aspect), centre in a 16x16 icon
    fig = canvas.resize((8, 16), Image.NEAREST)
    icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    icon.paste(fig, (4, 0), fig)
    return icon


def main():
    os.makedirs(ITEM, exist_ok=True)
    n = 0
    for path in sorted(glob.glob(os.path.join(CLOTH, "*.png"))):
        name = os.path.splitext(os.path.basename(path))[0]
        icon = build(path)
        if icon is not None:
            icon.save(os.path.join(ITEM, name + ".png"))
            n += 1
    print(f"Wrote {n} front-view icons to {ITEM}")


if __name__ == "__main__":
    main()

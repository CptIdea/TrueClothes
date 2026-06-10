#!/usr/bin/env python
"""
Port the built-in clothing set to data-driven definitions:
  - writes data/trueclothes/clothing/<id>.json
  - copies the clothing PNG to data/trueclothes/clothing/<id>_m.png (male/wide variant)

Source textures come from the (old) assets clothing folder. Re-run after editing textures.
"""
import os
import json
import shutil

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "..", "src", "main", "resources", "assets", "trueclothes", "textures", "clothing")
DST = os.path.join(ROOT, "..", "src", "main", "resources", "data", "trueclothes", "clothing")

# id -> (slot, en, ru, dyeable, dye_mask). No colors in names — dyeable garments show color in tooltip.
# dye_mask: filename of a grayscale mask under data/.../clothing, or None for "tint the whole garment".
GARMENTS = {
    "tshirt_white":  ("chest", "T-Shirt", "Футболка", True,  "tshirt_white_dye.png"),
    "tshirt_creeper": ("chest", "Creeper T-Shirt", "Футболка крипера", True, "tshirt_creeper_dye.png"),
    "blazer":        ("chest", "Blazer",  "Пиджак", False, None),
    "techno_jacket": ("chest", "Technoblade's Jacket", "Куртка Текноблейда", False, None),
    "jeans":         ("legs",  "Jeans",   "Джинсы", True,  "jeans_dye.png"),
    "techno_pants":  ("legs",  "Technoblade's Pants",   "Штаны Текноблейда", False, None),
}


def main():
    os.makedirs(DST, exist_ok=True)
    for cid, (slot, en, ru, dyeable, dye_mask) in GARMENTS.items():
        shutil.copyfile(os.path.join(SRC, cid + ".png"), os.path.join(DST, cid + "_m.png"))
        dye = {"dyeable": dyeable, "default": "#FFFFFF"}
        if dye_mask:
            dye["mask"] = f"trueclothes:clothing/{dye_mask}"
        definition = {
            "slot": slot,
            "name": {"en_us": en, "ru_ru": ru},
            "textures": {"male": f"trueclothes:clothing/{cid}_m.png"},
            "dye": dye,
            "rarity": "common",
        }
        with open(os.path.join(DST, cid + ".json"), "w", encoding="utf-8") as f:
            json.dump(definition, f, ensure_ascii=False, indent=2)
    print(f"Wrote {len(GARMENTS)} definitions + textures to {DST}")


if __name__ == "__main__":
    main()

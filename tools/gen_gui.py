#!/usr/bin/env python
"""
Generate the clothing screen background + the inventory-button glyph.

  assets/trueclothes/textures/gui/clothing.png       (176x186)
  assets/trueclothes/textures/gui/clothing_icon.png  (16x16 shirt glyph for the button)

Slot item origins (menu SlotItemHandler/Slot x,y) -- backdrops sit at (x-1, y-1):
  player preview: portrait panel ~ (6,15)..(106,91)
  clothing 2x4  : cols x=112 / 130 ; rows y=20,38,56,74 (HEAD..FEET)
  inventory 3x9 : (8 + col*18, 104 + row*18)
  hotbar    1x9 : (8 + col*18, 164)
Keep in sync with ClothingMenu / ClothingScreen.
"""
import os
from PIL import Image

W, H = 176, 208
PANEL = (198, 198, 198, 255)
HI = (255, 255, 255, 255)
SH = (85, 85, 85, 255)
SLOT_IN = (139, 139, 139, 255)
SLOT_DARK = (55, 55, 55, 255)
PORTRAIT = (162, 162, 168, 255)

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "..", "src", "main", "resources", "assets", "trueclothes", "textures", "gui")


def rect(px, x, y, w, h, c):
    for j in range(y, y + h):
        for i in range(x, x + w):
            if 0 <= i < px_w[0] and 0 <= j < px_h[0]:
                px[i, j] = c


px_w = [W]
px_h = [H]


def slot(px, sx, sy):
    rect(px, sx, sy, 18, 18, SLOT_IN)
    rect(px, sx, sy, 18, 1, SLOT_DARK)
    rect(px, sx, sy, 1, 18, SLOT_DARK)
    rect(px, sx, sy + 17, 18, 1, HI)
    rect(px, sx + 17, sy, 1, 18, HI)
    rect(px, sx + 1, sy + 1, 16, 16, SLOT_IN)


def inset(px, x, y, w, h, fill):
    rect(px, x, y, w, h, fill)
    rect(px, x, y, w, 1, SH)
    rect(px, x, y, 1, h, SH)
    rect(px, x, y + h - 1, w, 1, HI)
    rect(px, x + w - 1, y, 1, h, HI)
    rect(px, x + 1, y + 1, w - 2, h - 2, fill)


def background():
    img = Image.new("RGBA", (W, H), PANEL)
    px = img.load()
    rect(px, 0, 0, W, 2, HI)
    rect(px, 0, 0, 2, H, HI)
    rect(px, 0, H - 2, W, 2, SH)
    rect(px, W - 2, 0, 2, H, SH)

    inset(px, 6, 15, 100, 77, PORTRAIT)                # player preview panel

    for ry in (19, 37, 55, 73):                        # clothing rows HEAD..FEET
        for sx in (111, 129):                          # two sub-slot columns
            slot(px, sx, ry)
    inset(px, 4, 92, 161, 13, PORTRAIT)                # dye palette tray
    for row in range(3):
        for col in range(9):
            slot(px, 7 + col * 18, 125 + row * 18)
    for col in range(9):
        slot(px, 7 + col * 18, 185)

    os.makedirs(OUT, exist_ok=True)
    img.save(os.path.join(OUT, "clothing.png"))


def button_glyph():
    # simple white shirt silhouette on transparent, 16x16
    px_w[0] = px_h[0] = 16
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    shirt = (28, 28, 30, 255)
    edge = (90, 90, 96, 255)
    body = [(5, 5, 6, 9)]
    sleeves = [(2, 5, 3, 3), (11, 5, 3, 3)]
    collar = [(6, 4, 4, 1), (7, 3, 2, 1)]
    for (x, y, w, h) in body + sleeves + collar:
        rect(px, x, y, w, h, shirt)
    # outline
    for x in range(16):
        for y in range(16):
            if px[x, y][3] == 0:
                if any(0 <= x + dx < 16 and 0 <= y + dy < 16 and img.load()[x + dx, y + dy][3] > 0 and
                       img.load()[x + dx, y + dy] == shirt for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    px[x, y] = edge
    img.save(os.path.join(OUT, "clothing_icon.png"))
    px_w[0], px_h[0] = W, H


def main():
    os.makedirs(OUT, exist_ok=True)
    background()
    button_glyph()
    print("Wrote clothing.png + clothing_icon.png")


if __name__ == "__main__":
    main()

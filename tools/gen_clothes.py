#!/usr/bin/env python
"""
Draw the starter garment textures in the 64x64 skin UV layout. Basic shading/detailing
so they aren't flat -- placeholder art until proper textures are drawn.

  clothing/tshirt_black.png  tshirt_white.png  -- torso + short sleeves
  clothing/blazer.png                          -- torso (open front) + long sleeves, buttons
  clothing/jeans.png                           -- both legs, waistband + seams

Icons are produced separately by gen_icons.py (front view). Face order in PARTS is
[top, bottom, right, front, left, back].
"""
import os
from PIL import Image
from gen_masks import PARTS

ROOT = os.path.dirname(os.path.abspath(__file__))
CLOTH = os.path.join(ROOT, "..", "src", "main", "resources", "assets", "trueclothes", "textures", "clothing")

TOP, BOTTOM, RIGHT, FRONT, LEFT, BACK = range(6)


def clampc(c):
    return tuple(max(0, min(255, int(v))) for v in c[:3]) + (int(c[3]),)


def mul(c, f):
    return clampc((c[0] * f, c[1] * f, c[2] * f, c[3]))


def put(px, rect, color):
    x, y, w, h = rect
    for j in range(y, y + h):
        for i in range(x, x + w):
            px[i, j] = color


def vshade(px, rect, base, top=1.10, bot=0.80):
    """Fill a rect with a soft top->bottom brightness gradient."""
    x, y, w, h = rect
    for j in range(h):
        t = j / (h - 1) if h > 1 else 0
        c = mul(base, top + (bot - top) * t)
        for i in range(w):
            px[x + i, y + j] = c


def fill_faces(px, part, base, faces=range(6)):
    for fi in faces:
        b = mul(base, 0.9) if fi in (RIGHT, BACK) else base
        vshade(px, PARTS[part][fi], b)


def sleeve_top(px, part, base, rows):
    """Shoulder cap + top `rows` of the limb faces -> short sleeve."""
    vshade(px, PARTS[part][TOP], base)
    for fi in (RIGHT, FRONT, LEFT, BACK):
        x, y, w, h = PARTS[part][fi]
        b = mul(base, 0.9) if fi in (RIGHT, BACK) else base
        vshade(px, (x, y, w, min(rows, h)), b, top=1.05, bot=0.92)


def new_img():
    return Image.new("RGBA", (64, 64), (0, 0, 0, 0))


# Creeper face on the chest (front torso face is at 20,20 8x12; centre the 8x8 face).
CREEPER_FACE_ORIGIN = (20, 22)
CREEPER_PATTERN = [
    "00000000",
    "01100110",
    "01100110",
    "00011000",
    "00111100",
    "00111100",
    "00100100",
    "00000000",
]


def creeper_face_pixels():
    ox, oy = CREEPER_FACE_ORIGIN
    out = []
    for r, row in enumerate(CREEPER_PATTERN):
        for c, ch in enumerate(row):
            if ch == "1":
                out.append((ox + c, oy + r))
    return out


def creeper(name):
    base = (230, 230, 232, 255)  # white body — dyes cleanly (multiply)
    face = (22, 28, 20, 255)     # dark face (stays through dyeing via the mask)
    img = new_img(); px = img.load()
    fill_faces(px, "torso", base)
    for arm in ("right_arm", "left_arm"):
        sleeve_top(px, arm, base, rows=4)
    for (x, y) in creeper_face_pixels():
        px[x, y] = face
    img.save(os.path.join(CLOTH, name + ".png"))


def tshirt(color, name):
    img = new_img(); px = img.load()
    fill_faces(px, "torso", color)
    for arm in ("right_arm", "left_arm"):
        sleeve_top(px, arm, color, rows=4)
    img.save(os.path.join(CLOTH, name + ".png"))


def blazer(name):
    base = (46, 50, 84, 255)
    img = new_img(); px = img.load()
    fill_faces(px, "torso", base, faces=(TOP, BOTTOM, RIGHT, LEFT, BACK))
    # open front: only the two lapels, centre bare so an under-shirt shows
    x, y, w, h = PARTS["torso"][FRONT]
    vshade(px, (x, y, 2, h), base)
    vshade(px, (x + w - 2, y, 2, h), base)
    # collar highlight + button column down the right lapel's inner edge
    hl = (84, 90, 128, 255)
    btn = (164, 168, 188, 255)
    for i in (0, 1, w - 2, w - 1):
        px[x + i, y] = hl
    for by in range(y + 2, y + h, 3):
        px[x + w - 2, by] = btn
    # long sleeves with darker cuffs
    for arm in ("right_arm", "left_arm"):
        fill_faces(px, arm, base)
        for fi in (RIGHT, FRONT, LEFT, BACK):
            ax, ay, aw, ah = PARTS[arm][fi]
            for i in range(aw):
                px[ax + i, ay + ah - 1] = mul(base, 0.65)
    img.save(os.path.join(CLOTH, name + ".png"))


def jeans(name):
    base = (54, 74, 140, 255)
    img = new_img(); px = img.load()
    for leg in ("right_leg", "left_leg"):
        fill_faces(px, leg, base)
        for fi in (RIGHT, FRONT, LEFT, BACK):
            lx, ly, lw, lh = PARTS[leg][fi]
            # waistband (top 2 rows)
            for i in range(lw):
                px[lx + i, ly] = mul(base, 0.6)
                px[lx + i, ly + 1] = mul(base, 0.72)
            # front centre seam
            if fi == FRONT:
                for j in range(ly + 2, ly + lh):
                    px[lx, j] = mul(base, 0.8)
    img.save(os.path.join(CLOTH, name + ".png"))


def main():
    os.makedirs(CLOTH, exist_ok=True)
    tshirt((30, 30, 32, 255), "tshirt_black")
    tshirt((230, 230, 232, 255), "tshirt_white")
    creeper("tshirt_creeper")
    blazer("blazer")
    jeans("jeans")
    print("Wrote tshirt_black, tshirt_white, tshirt_creeper, blazer, jeans")


if __name__ == "__main__":
    main()

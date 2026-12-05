#!/usr/bin/env python3
"""Draws every texture of the Bubie mod into src/main/resources/assets/bubie/textures.

Pure Python (no Pillow): each texture is painted pixel by pixel from the bubie.gg palette
(bubie/frontend/features/my-bubie/manifest.ts, RAMP_KEYS) and written as a PNG.
Run from the repository root:  python tools/gen_textures.py
"""
import os
import struct
import zlib

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "bubie", "textures")


def rgb(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


CLEAR = (0, 0, 0, 0)
# shell (ivory)
SH0, SH1, SH2, SH3 = rgb("FFF9EE"), rgb("F3E7D5"), rgb("DDCBB2"), rgb("BFA586")
# limbs (the two-tone ivory of the base body)
L1, L2 = rgb("F7EEE1"), rgb("E2D2BC")
# amber glow
G0, G1, G2 = rgb("FFE6B0"), rgb("F4BF69"), rgb("C98F3A")
# hoodie (cloth: black)
C0, C1, C2, C3, C4 = rgb("4C4547"), rgb("38333A"), rgb("29252B"), rgb("736B6C"), rgb("1B181E")
SCREEN, SCREEN_DEEP, SCREEN_HI = rgb("2A2629"), rgb("1B181E"), rgb("3A3540")
OUTLINE = rgb("3B3537")

class Img:
    def __init__(self, w, h, fill=CLEAR):
        self.w, self.h = w, h
        self.px = [fill] * (w * h)

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[y * self.w + x] = c

    def rect(self, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.set(xx, yy, c)

    def grid(self, x, y, rows, palette):
        for r, row in enumerate(rows):
            for c, ch in enumerate(row):
                if ch in palette:
                    self.set(x + c, y + r, palette[ch])

    def save(self, *path):
        full = os.path.join(ROOT, *path)
        os.makedirs(os.path.dirname(full), exist_ok=True)
        raw = bytearray()
        for y in range(self.h):
            raw.append(0)
            for x in range(self.w):
                raw.extend(bytes(self.px[y * self.w + x]))

        def chunk(kind, data):
            body = kind + data
            return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)

        png = b"\x89PNG\r\n\x1a\n"
        png += chunk(b"IHDR", struct.pack(">IIBBBBB", self.w, self.h, 8, 6, 0, 0, 0))
        png += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
        png += chunk(b"IEND", b"")
        with open(full, "wb") as f:
            f.write(png)
        print("wrote", os.path.relpath(full))


# ------------------------------------------------------------------ entity
# Box UV layout (see client/BubieModel.java): for a box at (u, v) of size w x h x d,
#   top (u+d, v) w x d, bottom (u+d+w, v) w x d,
#   right (u, v+d) d x h, front (u+d, v+d) w x h, left (u+d+w, v+d) d x h, back (u+d+w+d, v+d) w x h.

def box_faces(u, v, w, h, d):
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h),
    }


HEAD = box_faces(0, 0, 12, 8, 8)
TUBE = box_faces(0, 16, 8, 6, 3)
TORSO = box_faces(0, 26, 6, 5, 4)
HOOD = box_faces(24, 26, 5, 2, 2)
ARM_R, ARM_L = box_faces(42, 0, 2, 5, 2), box_faces(42, 8, 2, 5, 2)
LEG_R, LEG_L = box_faces(52, 0, 2, 3, 2), box_faces(52, 6, 2, 3, 2)


def entity():
    img = Img(64, 64)
    # --- head: the CRT casing
    x, y, w, h = HEAD["top"]
    img.rect(x, y, w, h, SH0)
    img.rect(x, y, w, 1, SH1)
    img.rect(x, y + h - 1, w, 1, SH1)
    x, y, w, h = HEAD["bottom"]
    img.rect(x, y, w, h, SH3)
    for side in ("right", "left"):
        x, y, w, h = HEAD[side]
        img.rect(x, y, w, h, SH1)
        img.rect(x, y, w, 1, SH0)
        img.rect(x, y + h - 1, w, 1, SH2)
        for vy in (2, 4):
            img.rect(x + 2, y + vy, 4, 1, SH3)  # vents
    x, y, w, h = HEAD["back"]
    img.rect(x, y, w, h, SH2)
    img.rect(x, y, w, 1, SH1)
    img.rect(x, y + h - 1, w, 1, SH3)
    # front: bezel, recessed screen (10x5), clean chin
    x, y, w, h = HEAD["front"]
    img.rect(x, y, w, h, SH1)
    img.rect(x, y, w, 1, SH0)
    img.rect(x, y, 1, h, SH0)
    img.rect(x + w - 1, y, 1, h, SH2)
    img.rect(x, y + h - 1, w, 1, SH2)
    img.rect(x + 1, y + 1, 10, 5, SCREEN)
    img.rect(x + 1, y + 1, 10, 1, SCREEN_DEEP)
    img.rect(x + 1, y + 1, 1, 5, SCREEN_DEEP)
    img.set(x + 9, y + 2, SCREEN_HI)
    img.set(x + 10, y + 2, SCREEN_HI)
    img.set(x + 9, y + 3, SCREEN_HI)
    # --- tube behind the head
    for name, color in (("top", SH1), ("bottom", SH3), ("right", SH2), ("left", SH2), ("front", SH2), ("back", SH2)):
        x, y, w, h = TUBE[name]
        img.rect(x, y, w, h, color)
    x, y, w, h = TUBE["back"]
    img.rect(x, y, w, 1, SH1)
    for vy in (2, 4):
        img.rect(x + 2, y + vy, 4, 1, SH3)
    # --- torso: the hoodie
    x, y, w, h = TORSO["front"]
    img.grid(x, y, ["2s22s2", "1s11s1", "111111", "122221", "222222"], {"1": C1, "2": C2, "s": C3})
    for side in ("right", "left"):
        x, y, w, h = TORSO[side]
        img.rect(x, y, w, h, C1)
        img.rect(x, y + h - 1, w, 1, C2)
    x, y, w, h = TORSO["back"]
    img.rect(x, y, w, h, C1)
    img.rect(x, y + h - 1, w, 1, C2)
    img.rect(*TORSO["top"], C0)
    img.rect(*TORSO["bottom"], C2)
    # hood, lying down the back
    for name, color in (("front", C1), ("back", C1), ("right", C1), ("left", C1), ("top", C2), ("bottom", C2)):
        img.rect(*HOOD[name], color)
    x, y, w, h = HOOD["back"]
    img.rect(x, y, w, 1, C0)
    x, y, w, h = HOOD["top"]
    img.rect(x, y, w, 1, C0)
    # --- arms: black sleeves, cream hands
    for arm in (ARM_R, ARM_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = arm[side]
            img.rect(x, y, w, 3, C1)
            img.rect(x, y + 3, w, 1, C2)
            img.rect(x, y + 4, w, 1, L1)
        img.rect(*arm["top"], C0)
        img.rect(*arm["bottom"], L2)
    # --- legs: cream with light feet
    for leg in (LEG_R, LEG_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = leg[side]
            img.rect(x, y, w, 2, L1 if side in ("front", "back") else L2)
            img.rect(x, y + 2, w, 1, SH0)
        img.rect(*leg["top"], L1)
        img.rect(*leg["bottom"], L2)
    img.save("entity", "bubie.png")



# ------------------------------------------------------------------ items

def item_bubie():
    img = Img(16, 16)
    img.grid(0, 0, [
        "................",
        "..OOOOOOOOOOOO..",
        ".OhhhhhhhhhhhhO.",
        ".OhDDDDDDDDDDdO.",
        ".OhDSSSSSSSSSdO.",
        ".OhDSaaSSaaSSdO.",
        ".OhDSaaSSaaSSdO.",
        ".OhDSSSSSSSSSdO.",
        ".OhDSSSaaSSSSdO.",
        ".OccccccccccccO.",
        ".OddddddddddddO.",
        "..OOOOOOOOOOOO..",
        "....OKKssKKO....",
        "...OcKKKKKKcO...",
        "....OKKKKKKO....",
        ".....OfOOfO.....",
    ], {"O": OUTLINE, "h": SH0, "c": SH1, "d": SH2, "D": SCREEN_DEEP, "S": SCREEN, "a": G1, "L": G1, "l": G2,
        "K": C1, "s": C3, "f": SH0})
    img.save("item", "bubie.png")


def item_clipboard():
    img = Img(16, 16)
    board, board_dark, paper, line = rgb("9C6B3C"), rgb("6E4824"), SH0, SH2
    img.rect(2, 2, 12, 14, board_dark)
    img.rect(3, 3, 10, 12, board)
    img.rect(4, 4, 8, 10, paper)
    img.rect(4, 13, 8, 1, SH1)
    # the clip
    img.rect(6, 1, 4, 3, G2)
    img.rect(7, 1, 2, 1, G0)
    img.rect(6, 3, 4, 1, OUTLINE)
    # an area drawn on the paper: amber box with corner dots
    for x in range(5, 11):
        img.set(x, 6, G1)
        img.set(x, 11, G1)
    for y in range(6, 12):
        img.set(5, y, G1)
        img.set(10, y, G1)
    img.set(5, 6, G2)
    img.set(10, 11, G2)
    img.rect(7, 8, 2, 2, line)
    img.save("item", "bubie_clipboard.png")


def item_wireless_station():
    """A cream handheld with an antenna and a little Bubie face on its screen."""
    img = Img(16, 16)
    rows = [
        "..........a.....",
        "..........o.....",
        "..........o.....",
        "...oooooooooo...",
        "...ohhhhhhhdo...",
        "...ohKKKKKKdo...",
        "...ohKakkaKdo...",
        "...ohKkkkkKdo...",
        "...ohKkaakKdo...",
        "...ohKKKKKKdo...",
        "...ohsssssddo...",
        "...ohcscsasdo...",
        "...ohsssssddo...",
        "...ohcscscsdo...",
        "...osddddddDo...",
        "....oooooooo....",
    ]
    assert all(len(row) == 16 for row in rows)
    img.grid(0, 0, rows, {"o": OUTLINE, "h": SH0, "s": SH1, "d": SH2, "D": SH3, "k": SCREEN, "K": SCREEN_DEEP,
                          "a": G1, "c": C0})
    img.save("item", "wireless_station.png")


CHIP_SYMBOLS = {
    "speed": (rgb("FFE066"), ["..#.", ".##.", "##..", ".#.."]),
    "storage": (SH1, ["####", "#..#", "####", "####"]),
    "range": (rgb("7F9CCB"), ["####", "#..#", "#..#", "####"]),
    "magnet": (rgb("E05A4E"), ["#..#", "#..#", "#..#", ".##."]),
    "smelting": (rgb("F08A3C"), [".#..", ".##.", "####", ".##."]),
    "efficiency": (rgb("8FD18A"), ["..##", ".###", "###.", "#..."]),
    "program": (rgb("B48CF2"), ["#.#.", ".#.#", "#.#.", ".#.#"]),
}


def item_chips():
    for name, (color, rows) in CHIP_SYMBOLS.items():
        img = Img(16, 16)
        # gold pins on all four sides
        for i in range(4, 12, 2):
            img.rect(i, 1, 1, 2, G2)
            img.rect(i, 13, 1, 2, G2)
            img.rect(1, i, 2, 1, G2)
            img.rect(13, i, 2, 1, G2)
        img.rect(3, 3, 10, 10, C4)
        img.rect(4, 4, 8, 8, C2)
        img.rect(4, 4, 8, 1, C0)
        img.set(4, 11, G1)  # pin-1 dot
        img.grid(6, 6, rows, {"#": color})
        img.save("item", "chip_" + name + ".png")


# ------------------------------------------------------------------ station block

def station():
    front = Img(16, 16, SH1)
    front.rect(0, 0, 16, 1, SH0)
    front.rect(0, 0, 1, 16, SH0)
    front.rect(15, 0, 1, 16, SH2)
    front.rect(0, 15, 16, 1, SH3)
    front.rect(2, 2, 12, 8, SCREEN)
    front.rect(2, 2, 12, 1, SCREEN_DEEP)
    front.rect(2, 2, 1, 8, SCREEN_DEEP)
    front.rect(1, 1, 14, 1, SH2)
    front.rect(1, 1, 1, 10, SH2)
    front.rect(14, 1, 1, 10, SH0)
    front.rect(1, 10, 14, 1, SH0)
    front.grid(3, 3, ["..........", ".##....##.", ".##....##.", "..........", "...####...", ".........."]
               [0:6], {"#": G1})
    front.set(12, 3, SCREEN_HI)
    # the charging slot with its amber light
    front.rect(4, 12, 8, 2, OUTLINE)
    front.rect(5, 12, 6, 1, G1)
    front.rect(5, 13, 6, 1, G2)
    front.save("block", "bubie_station_front.png")

    side = Img(16, 16, SH1)
    side.rect(0, 0, 16, 1, SH0)
    side.rect(0, 15, 16, 1, SH3)
    side.rect(15, 0, 1, 16, SH2)
    for y in (4, 6, 8, 10):
        side.rect(3, y, 10, 1, SH3)
        side.rect(3, y + 1, 10, 1, SH0)
    side.rect(13, 2, 1, 1, G1)
    side.save("block", "bubie_station_side.png")

    top = Img(16, 16, SH0)
    top.rect(0, 0, 16, 16, SH1)
    top.rect(1, 1, 14, 14, SH0)
    top.rect(3, 3, 10, 10, OUTLINE)
    top.rect(4, 4, 8, 8, SCREEN)
    for i in range(4, 12):
        top.set(i, 4, G2)
        top.set(i, 11, G2)
        top.set(4, i, G2)
        top.set(11, i, G2)
    top.grid(6, 5, ["..#.", ".##.", "####", ".##.", ".#..", "#..."][0:6], {"#": G1})
    top.save("block", "bubie_station_top.png")

    bottom = Img(16, 16, SH2)
    bottom.rect(1, 1, 14, 14, SH3)
    bottom.save("block", "bubie_station_bottom.png")




# ------------------------------------------------------------------ outfits (Christmas set)
# Body overlays use the same 64x64 box layout as entity/bubie.png: a pixel painted here covers the hoodie,
# sleeves and legs, and a transparent pixel keeps the Bubie's own skin (head, tube, hands).
# The _3d textures map the boxes drawn by client/BubieOutfitModel.java, one texOffs block per box.

def sides(img, u, v, w, h, d, color, hi=None, lo=None, top=None, bottom=None):
    """Paints the four sides (and optionally top/bottom) of a box laid out by box_faces."""
    faces = box_faces(u, v, w, h, d)
    for name in ("right", "left", "front", "back"):
        x, y, ww, hh = faces[name]
        img.rect(x, y, ww, hh, color)
        if hi is not None:
            img.rect(x, y, ww, 1, hi)
        if lo is not None:
            img.rect(x, y + hh - 1, ww, 1, lo)
    if top is not None:
        img.rect(*faces["top"], top)
    if bottom is not None:
        img.rect(*faces["bottom"], bottom)


RED_HI, RED, RED_DK = rgb("E04B4B"), rgb("C93434"), rgb("992126")
WHITE, WHITE_SH = rgb("FFFDF8"), rgb("E8E2D8")
BLACK, BLACK_DK, BLACK_HI = rgb("29252B"), rgb("1B181E"), rgb("736B6C")
GREEN_HI, GREEN, GREEN_DK = rgb("45A864"), rgb("2F8A4E"), rgb("1F6638")
BROWN = rgb("5C3B24")
GOLD_HI, GOLD = rgb("FFE6B0"), rgb("F4BF69")


def outfit_santa_body():
    img = Img(64, 64)
    # torso: red coat, white fur down the front and around the hem, black belt with a gold buckle
    x, y, w, h = TORSO["front"]
    img.grid(x, y, ["RrwwRr", "rrwwrr", "rrwwrr", "kkggkk", "wwwwww"],
             {"R": RED_HI, "r": RED, "w": WHITE, "k": BLACK, "g": GOLD, "G": GOLD_HI})
    for side in ("right", "left"):
        x, y, w, h = TORSO[side]
        img.rect(x, y, w, 3, RED)
        img.rect(x, y, w, 1, RED_HI)
        img.rect(x, y + 3, w, 1, BLACK)
        img.rect(x, y + 4, w, 1, WHITE)
    x, y, w, h = TORSO["back"]
    img.rect(x, y, w, 3, RED)
    img.rect(x, y, w, 1, RED_HI)
    img.rect(x, y + 3, w, 1, BLACK)
    img.rect(x, y + 4, w, 1, WHITE)
    img.rect(*TORSO["top"], RED)
    img.rect(*TORSO["bottom"], WHITE)
    # arms: red sleeve, fluffy white cuff, hands left transparent (the Bubie's skin)
    for arm in (ARM_R, ARM_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = arm[side]
            img.rect(x, y, w, 3, RED)
            img.rect(x, y, w, 1, RED_HI)
            img.rect(x, y + 3, w, 1, WHITE)
        img.rect(*arm["top"], RED_HI)
    # legs: red trousers and black boots with a shine and a sole
    for leg in (LEG_R, LEG_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = leg[side]
            img.rect(x, y, w, 1, RED)
            img.rect(x, y + 1, w, 1, BLACK)
            img.rect(x, y + 2, w, 1, BLACK_DK)
            img.set(x, y + 1, BLACK_HI)
        img.rect(*leg["top"], RED)
        img.rect(*leg["bottom"], BLACK_DK)
    img.save("entity", "outfit", "santa_body.png")


def outfit_santa_3d():
    img = Img(64, 64)
    # white fur band around the top of the monitor
    sides(img, 0, 0, 13, 2, 9, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    # red body of the hat, in steps that lean to the right
    sides(img, 0, 12, 9, 2, 7, RED, RED_HI, RED_DK, RED_HI, RED_DK)
    sides(img, 0, 22, 6, 2, 5, RED, RED_HI, RED_DK, RED_HI, RED_DK)
    sides(img, 0, 30, 4, 2, 4, RED, RED_HI, RED_DK, RED_HI, RED_DK)
    # pompom
    sides(img, 0, 37, 3, 3, 3, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    img.save("entity", "outfit", "santa_3d.png")


def outfit_elf_body():
    img = Img(64, 64)
    # torso: pine tunic, red jagged collar with gold dots, brown belt, red/green zigzag hem
    x, y, w, h = TORSO["front"]
    img.grid(x, y, ["RgRRgR", "RGRGRG", "GGGGGG", "bbggbb", "RGRGRG"],
             {"R": RED, "r": RED, "G": GREEN, "g": GOLD, "b": BROWN})
    for side in ("right", "left"):
        x, y, w, h = TORSO[side]
        img.rect(x, y, w, h, GREEN)
        img.rect(x, y, w, 1, GREEN_HI)
        img.rect(x, y, w, 1, RED)
        img.rect(x, y + 3, w, 1, BROWN)
        img.rect(x, y + 4, w, 1, RED)
    x, y, w, h = TORSO["back"]
    img.rect(x, y, w, h, GREEN)
    img.rect(x, y, w, 1, RED)
    img.rect(x, y + 3, w, 1, BROWN)
    img.rect(x, y + 4, w, 1, RED)
    img.rect(*TORSO["top"], GREEN_HI)
    img.rect(*TORSO["bottom"], GREEN_DK)
    # arms: green sleeve, red cuff with a gold stitch, hands left transparent
    for arm in (ARM_R, ARM_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = arm[side]
            img.rect(x, y, w, 3, GREEN)
            img.rect(x, y, w, 1, GREEN_HI)
            img.rect(x, y + 3, w, 1, RED)
            img.set(x + 1, y + 3, GOLD)
        img.rect(*arm["top"], GREEN_HI)
    # legs: striped socks and dark green shoes with a gold buckle
    for leg in (LEG_R, LEG_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = leg[side]
            img.rect(x, y, w, 1, WHITE)
            img.set(x, y, RED)
            img.rect(x, y + 1, w, 1, RED)
            img.set(x + 1, y + 1, WHITE)
            img.rect(x, y + 2, w, 1, GREEN_DK)
            img.set(x, y + 2, GOLD)
        img.rect(*leg["top"], WHITE)
        img.rect(*leg["bottom"], GREEN_DK)
    img.save("entity", "outfit", "elf_body.png")


def outfit_elf_3d():
    img = Img(64, 64)
    # red band with a jagged (cut-out) lower edge
    sides(img, 0, 0, 13, 2, 9, RED, RED_HI, RED, RED, None)
    for name in ("right", "left", "front", "back"):
        x, y, w, h = box_faces(0, 0, 13, 2, 9)[name]
        for col in range(w):
            if col % 2 == 0:
                img.set(x + col, y + h - 1, CLEAR)
    for i in range(2, 11, 2):
        img.set(box_faces(0, 0, 13, 2, 9)["top"][0] + i, box_faces(0, 0, 13, 2, 9)["top"][1], GOLD_HI)
    # tall, thin, pointed hat
    sides(img, 0, 12, 9, 2, 7, GREEN, GREEN_HI, GREEN_DK, GREEN_HI, GREEN_DK)
    sides(img, 0, 22, 6, 3, 5, GREEN, GREEN_HI, GREEN_DK, GREEN_HI, GREEN_DK)
    sides(img, 0, 31, 3, 3, 3, GREEN, GREEN_HI, GREEN_DK, GREEN_HI, GREEN_DK)
    # golden bell
    sides(img, 0, 38, 2, 2, 2, GOLD, GOLD_HI, GOLD, GOLD_HI, GOLD)
    # collar on the torso: red rim with gold tips, green inside
    img.rect(*box_faces(0, 44, 7, 1, 5)["top"], RED)
    tx, ty, tw, th = box_faces(0, 44, 7, 1, 5)["top"]
    img.rect(tx + 1, ty + 1, 5, 3, GREEN_HI)
    for gx, gy in ((tx + 1, ty + 1), (tx + 5, ty + 1), (tx + 1, ty + 3), (tx + 5, ty + 3)):
        img.set(gx, gy, GOLD_HI)
    for name in ("right", "left", "front", "back"):
        x, y, w, h = box_faces(0, 44, 7, 1, 5)[name]
        img.rect(x, y, w, h, RED)
        img.set(x + w // 2, y, GOLD)
    img.rect(*box_faces(0, 44, 7, 1, 5)["bottom"], RED_DK)
    img.save("entity", "outfit", "elf_3d.png")

def outfit_maid_body():
    img = Img(64, 64)
    # torso: black dress with a white apron, a frilled collar and a frilled hem
    x, y, w, h = TORSO["front"]
    img.grid(x, y, ["WwWwWw", "kwwwwK", "kwwwwK", "wWWWWw", "wWwWwW"],
             {"W": WHITE, "w": WHITE_SH, "k": BLACK, "K": BLACK_DK})
    for side in ("right", "left"):
        x, y, w, h = TORSO[side]
        img.rect(x, y, w, h, BLACK)
        img.rect(x, y, w, 1, BLACK_HI)
        img.rect(x, y + h - 1, w, 1, WHITE)
    x, y, w, h = TORSO["back"]
    img.rect(x, y, w, h, BLACK)
    img.rect(x, y, w, 1, BLACK_HI)
    # the apron ties in a white bow at the back
    img.rect(x + 1, y + 2, w - 2, 1, WHITE)
    img.rect(x + 2, y + 3, 2, 1, WHITE_SH)
    img.rect(x, y + h - 1, w, 1, WHITE)
    img.rect(*TORSO["top"], BLACK_HI)
    img.rect(*TORSO["bottom"], WHITE)
    # arms: black puff sleeve, white cuff, hands left transparent (the Bubie's own skin)
    for arm in (ARM_R, ARM_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = arm[side]
            img.rect(x, y, w, 3, BLACK)
            img.rect(x, y, w, 1, BLACK_HI)
            img.rect(x, y + 3, w, 1, WHITE)
        img.rect(*arm["top"], BLACK_HI)
    # legs: white stockings and black shoes with a shine
    for leg in (LEG_R, LEG_L):
        for side in ("right", "front", "left", "back"):
            x, y, w, h = leg[side]
            img.rect(x, y, w, 1, WHITE)
            img.rect(x, y + 1, w, 1, WHITE_SH)
            img.rect(x, y + 2, w, 1, BLACK)
            img.set(x, y + 2, BLACK_HI)
        img.rect(*leg["top"], WHITE)
        img.rect(*leg["bottom"], BLACK_DK)
    img.save("entity", "outfit", "maid_body.png")


def outfit_maid_3d():
    img = Img(64, 64)
    # white ribbon band around the top of the monitor, with a dark line under it
    sides(img, 0, 0, 13, 2, 9, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    for name in ("right", "left", "front", "back"):
        x, y, w, h = box_faces(0, 0, 13, 2, 9)[name]
        img.rect(x, y + h - 1, w, 1, BLACK)
    # two frills standing on the back corners, like a maid's headdress
    sides(img, 0, 12, 3, 2, 3, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    sides(img, 20, 12, 3, 2, 3, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    img.save("entity", "outfit", "maid_3d.png")


if __name__ == "__main__":
    entity()
    item_bubie()
    item_clipboard()
    item_wireless_station()
    item_chips()
    station()
    outfit_santa_body()
    outfit_santa_3d()
    outfit_elf_body()
    outfit_elf_3d()
    outfit_maid_body()
    outfit_maid_3d()
    job_hats()


# ------------------------------------------------------------------ job hats
# One 128x128 atlas for every profession hat: each box is painted where its UV box sits in the model.
STRAW, STRAW_HI, STRAW_LO = rgb("D9BC7A"), rgb("EAD49A"), rgb("B99551")
HATBAND = rgb("8C3B2E")
MINER_Y, MINER_YHI, MINER_YLO = rgb("E8C43C"), rgb("F6DE7A"), rgb("B08F22")
LAMP, LAMP_RIM = rgb("FFF3C0"), rgb("C98F3A")
HARD_O, HARD_OHI, HARD_OLO = rgb("E08A3C"), rgb("F2AC63"), rgb("A85F22")
BEANIE, BEANIE_HI, BEANIE_LO = rgb("C94848"), rgb("E86A6A"), rgb("9C3236")
CAP_B, CAP_BHI, CAP_BLO = rgb("4B7FC4"), rgb("6E9CD8"), rgb("33598F")
VISOR = rgb("9EC1E8")
IRON, IRON_HI, IRON_LO = rgb("9AA0A8"), rgb("C6CCD2"), rgb("6E747C")
COWBOY, COWBOY_HI, COWBOY_LO = rgb("8B6A45"), rgb("A8865C"), rgb("5F452C")
BANDANA, BANDANA_HI, BANDANA_LO = rgb("7E4EB8"), rgb("9B72CE"), rgb("5D3591")


def job_hats():
    """128x128 atlas with one row band per hat; the model (BubieJobHatModel) uses the same UVs."""
    img = Img(128, 128)
    # farmer: a wide straw brim and a low banded crown
    sides(img, 0, 0, 17, 1, 13, STRAW, STRAW_HI, STRAW_LO, STRAW_HI, STRAW_LO)
    sides(img, 64, 0, 9, 3, 5, STRAW, STRAW_HI, STRAW_LO, STRAW_HI, STRAW_LO)
    x, y, w, h = box_faces(64, 0, 9, 3, 5)["front"]
    img.rect(x, y + h - 1, w, 1, HATBAND)
    # rancher: the same wide brim in leather brown, under a tall crown
    sides(img, 0, 16, 17, 1, 13, COWBOY, COWBOY_HI, COWBOY_LO, COWBOY_HI, COWBOY_LO)
    sides(img, 64, 16, 8, 4, 6, COWBOY, COWBOY_HI, COWBOY_LO, COWBOY_HI, COWBOY_LO)
    # miner: a yellow helmet with a lamp on the front
    sides(img, 0, 32, 13, 2, 9, MINER_Y, MINER_YHI, MINER_YLO, MINER_YHI, MINER_YLO)
    sides(img, 48, 32, 2, 2, 2, LAMP, LAMP, LAMP_RIM, LAMP, LAMP_RIM)
    # quarry/builder: an orange hard hat with a front brim
    sides(img, 0, 44, 13, 2, 9, HARD_O, HARD_OHI, HARD_OLO, HARD_OHI, HARD_OLO)
    sides(img, 48, 44, 13, 1, 11, HARD_O, HARD_OHI, HARD_OLO, HARD_OHI, HARD_OLO)
    # lumberjack: a red beanie with a turned-up brim and a white pom
    sides(img, 0, 58, 13, 2, 9, BEANIE, BEANIE_HI, BEANIE_LO, BEANIE_HI, BEANIE_LO)
    sides(img, 48, 58, 13, 1, 9, BEANIE_LO, BEANIE, BEANIE_HI, BEANIE, BEANIE_HI)
    sides(img, 64, 94, 2, 2, 2, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    # courier: a blue cap with a light visor
    sides(img, 0, 70, 13, 2, 9, CAP_B, CAP_BHI, CAP_BLO, CAP_BHI, CAP_BLO)
    sides(img, 48, 70, 11, 1, 3, VISOR, VISOR, CAP_BLO, VISOR, CAP_BLO)
    # guard: an iron helmet with a nose guard
    sides(img, 0, 82, 13, 2, 9, IRON, IRON_HI, IRON_LO, IRON_HI, IRON_LO)
    sides(img, 48, 82, 2, 3, 2, IRON_HI, IRON_HI, IRON_LO, IRON_HI, IRON_LO)
    # digger/collector: a purple bandana with a knot at the back
    sides(img, 0, 94, 14, 2, 10, BANDANA, BANDANA_HI, BANDANA_LO, BANDANA_HI, BANDANA_LO)
    sides(img, 52, 94, 2, 2, 2, BANDANA_LO, BANDANA, BANDANA_LO, BANDANA, BANDANA_LO)
    img.save("entity", "outfit", "job_hats.png")


if __name__ == "__main__":
    entity()
    item_bubie()
    item_clipboard()
    item_wireless_station()
    item_chips()
    station()
    outfit_santa_body()
    outfit_santa_3d()
    outfit_elf_body()
    outfit_elf_3d()
    outfit_maid_body()
    outfit_maid_3d()
    job_hats()


# ------------------------------------------------------------------ job hats
# One 128x128 atlas for every profession hat: each box is painted where its UV box sits in the model.
STRAW, STRAW_HI, STRAW_LO = rgb("D9BC7A"), rgb("EAD49A"), rgb("B99551")
HATBAND = rgb("8C3B2E")
MINER_Y, MINER_YHI, MINER_YLO = rgb("E8C43C"), rgb("F6DE7A"), rgb("B08F22")
LAMP, LAMP_RIM = rgb("FFF3C0"), rgb("C98F3A")
HARD_O, HARD_OHI, HARD_OLO = rgb("E08A3C"), rgb("F2AC63"), rgb("A85F22")
BEANIE, BEANIE_HI, BEANIE_LO = rgb("C94848"), rgb("E86A6A"), rgb("9C3236")
CAP_B, CAP_BHI, CAP_BLO = rgb("4B7FC4"), rgb("6E9CD8"), rgb("33598F")
VISOR = rgb("9EC1E8")
IRON, IRON_HI, IRON_LO = rgb("9AA0A8"), rgb("C6CCD2"), rgb("6E747C")
COWBOY, COWBOY_HI, COWBOY_LO = rgb("8B6A45"), rgb("A8865C"), rgb("5F452C")
BANDANA, BANDANA_HI, BANDANA_LO = rgb("7E4EB8"), rgb("9B72CE"), rgb("5D3591")


def job_hats():
    img = Img(128, 128)
    # farmer: a wide straw brim with a red band and a low crown
    sides(img, 0, 0, 17, 1, 13, STRAW, STRAW_HI, STRAW_LO, STRAW_HI, STRAW_LO)
    sides(img, 48, 0, 9, 3, 5, STRAW, STRAW_HI, STRAW_LO, STRAW_HI, STRAW_LO)
    x, y, w, h = box_faces(48, 0, 9, 3, 5)["front"]
    img.rect(x, y + h - 1, w, 1, HATBAND)
    # miner: a yellow helmet with a lamp on the front
    sides(img, 0, 48, 13, 2, 9, MINER_Y, MINER_YHI, MINER_YLO, MINER_YHI, MINER_YLO)
    sides(img, 72, 0, 2, 2, 2, LAMP, LAMP, LAMP_RIM, LAMP, LAMP_RIM)
    # quarry/builder: an orange hard hat with a front brim
    sides(img, 0, 32, 13, 2, 9, HARD_O, HARD_OHI, HARD_OLO, HARD_OHI, HARD_OLO)
    sides(img, 36, 32, 13, 1, 11, HARD_O, HARD_OHI, HARD_OLO, HARD_OHI, HARD_OLO)
    # lumberjack: a red beanie with a turned-up brim and a little pom
    sides(img, 0, 64, 13, 2, 9, BEANIE, BEANIE_HI, BEANIE_LO, BEANIE_HI, BEANIE_LO)
    sides(img, 36, 64, 13, 1, 9, BEANIE_LO, BEANIE, BEANIE_HI, BEANIE, BEANIE_HI)
    sides(img, 36, 80, 2, 2, 2, WHITE, WHITE, WHITE_SH, WHITE, WHITE_SH)
    # courier: a blue cap with a light visor in front
    sides(img, 0, 80, 13, 2, 9, CAP_B, CAP_BHI, CAP_BLO, CAP_BHI, CAP_BLO)
    sides(img, 72, 16, 11, 1, 3, VISOR, VISOR, CAP_BLO, VISOR, CAP_BLO)
    # guard: an iron helmet with a nose guard
    sides(img, 0, 96, 13, 2, 9, IRON, IRON_HI, IRON_LO, IRON_HI, IRON_LO)
    sides(img, 36, 80, 2, 3, 2, IRON_HI, IRON_HI, IRON_LO, IRON_HI, IRON_LO)
    # rancher: a brown cowboy hat, wide brim and a dented crown
    sides(img, 0, 16, 17, 1, 13, COWBOY, COWBOY_HI, COWBOY_LO, COWBOY_HI, COWBOY_LO)
    sides(img, 48, 16, 8, 4, 6, COWBOY, COWBOY_HI, COWBOY_LO, COWBOY_HI, COWBOY_LO)
    # digger/collector: a purple bandana with a knot at the back
    sides(img, 0, 112, 14, 2, 10, BANDANA, BANDANA_HI, BANDANA_LO, BANDANA_HI, BANDANA_LO)
    sides(img, 48, 80, 2, 2, 2, BANDANA_LO, BANDANA, BANDANA_LO, BANDANA, BANDANA_LO)
    img.save("entity", "outfit", "job_hats.png")

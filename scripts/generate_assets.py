#!/usr/bin/env python3
"""Generate crisp Minecraft-authentic pixel-art PNG textures for Brewbound."""
import os
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "brewbound")


def write_png(path, width, height, pixels):
    """Write RGBA pixels (list of rows of (r, g, b, a) tuples) as PNG."""
    os.makedirs(os.path.dirname(path), exist_ok=True)
    raw = bytearray()
    for row in pixels:
        raw.append(0)
        for r, g, b, a in row:
            raw.extend((r & 255, g & 255, b & 255, a & 255))

    def chunk(ctype, data):
        c = ctype + data
        return struct.pack(">I", len(data)) + c + struct.pack(">I", zlib.crc32(c) & 0xFFFFFFFF)

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


def hex_rgba(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def draw_grid(pattern, palette):
    h = len(pattern)
    w = len(pattern[0])
    out = []
    for row in pattern:
        assert len(row) == w, f"Row length mismatch: {len(row)} != {w}: {row}"
        out.append([palette.get(ch, (0, 0, 0, 0)) for ch in row])
    return w, h, out


def scale_nearest(pixels, factor):
    out = []
    for row in pixels:
        srow = []
        for p in row:
            srow.extend([p] * factor)
        for _ in range(factor):
            out.append(list(srow))
    return out


def rect(pixels, x, y, w, h, color):
    for yy in range(y, y + h):
        for xx in range(x, x + w):
            if 0 <= yy < len(pixels) and 0 <= xx < len(pixels[0]):
                pixels[yy][xx] = color


def bevel_box(pixels, x, y, w, h, fill=hex_rgba("C6C6C6"), light=hex_rgba("FFFFFF"), dark=hex_rgba("555555")):
    rect(pixels, x, y, w, h, fill)
    for i in range(w):
        pixels[y][x + i] = light
        pixels[y + h - 1][x + i] = dark
    for j in range(h):
        pixels[y + j][x] = light
        pixels[y + j][x + w - 1] = dark
    pixels[y][x + w - 1] = fill
    pixels[y + h - 1][x] = fill


def slot_box(pixels, x, y):
    # Standard Minecraft 18x18 recessed item slot
    light = hex_rgba("FFFFFF")
    dark = hex_rgba("373737")
    mid = hex_rgba("8B8B8B")
    rect(pixels, x, y, 18, 18, mid)
    for i in range(17):
        pixels[y][x + i] = dark
        pixels[y + i][x] = dark
    for i in range(1, 18):
        pixels[y + 17][x + i] = light
        pixels[y + i][x + 17] = light


def make_pouches():
    # Leather base (neutral grayscale so minecraft:dye tints layer0 warmly & cleanly)
    leather_base = [
        "................",
        "......OOOO......",
        ".....OWWWWO.....",
        "....OWWWWWWO....",
        ".....OLWWLO.....",
        "....OLLLLLLO....",
        "...OLWLLLLWLO...",
        "..OLWWLLLLWWLO..",
        "..OLWWLLLLWWLO..",
        "..OLLLLLLLLLLO..",
        "..OLLLLLLLLLLO..",
        "..OLLDDDDDDLLO..",
        "...ODDDDDDDDO...",
        "....ODDDDDDO....",
        ".....OOOOOO.....",
        "................",
    ]
    leather_pal = {
        "O": hex_rgba("3A3A3A"),
        "W": hex_rgba("EFEFEF"),
        "L": hex_rgba("C8C8C8"),
        "D": hex_rgba("8F8F8F"),
    }
    w, h, p = draw_grid(leather_base, leather_pal)
    write_png(os.path.join(ASSETS, "textures/item/leather_potion_pouch.png"), w, h, p)

    # Leather overlay (untinted: rope tie, gold clasp, corked cyan/amber vial neck)
    leather_ov = [
        ".......TT.......",
        "......T..T......",
        "......PCC.......",
        ".......CC.......",
        ".....GGGGGG.....",
        "......GYYG......",
        ".......GG.......",
        "................",
        ".......GG.......",
        "......GYYG......",
        "......GDDG......",
        ".......GG.......",
        "................",
        "................",
        "................",
        "................",
    ]
    ov_pal = {
        "T": hex_rgba("A67C52"),
        "P": hex_rgba("D9B89C"),
        "C": hex_rgba("8C5A32"),
        "G": hex_rgba("C89B3C"),
        "Y": hex_rgba("F2D16B"),
        "D": hex_rgba("7A5518"),
    }
    w, h, p = draw_grid(leather_ov, ov_pal)
    write_png(os.path.join(ASSETS, "textures/item/leather_potion_pouch_overlay.png"), w, h, p)

    # Reinforced pouch (iron trim + slate leather + glowing amethyst vial)
    reinf = [
        "................",
        "......OOOO......",
        ".....OIAAIO.....",
        "....OIMAAIMO....",
        ".....OIIIIO.....",
        "....OILLLLIO....",
        "...OISSSSSSIO...",
        "..OISSSAAASSIO..",
        "..OISSMAAAMSIO..",
        "..OISSSSSSSSIO..",
        "..OISSDDDDDSIO..",
        "..OIIIDDDDIIIO..",
        "...OODDDDDDOO...",
        "....OODDDDOO....",
        ".....OOOOOO.....",
        "................",
    ]
    reinf_pal = {
        "O": hex_rgba("1E1F26"),
        "I": hex_rgba("B8C0CC"),
        "M": hex_rgba("7D8696"),
        "L": hex_rgba("6D554B"),
        "S": hex_rgba("4D3B35"),
        "D": hex_rgba("342724"),
        "A": hex_rgba("C485FF"),
    }
    w, h, p = draw_grid(reinf, reinf_pal)
    write_png(os.path.join(ASSETS, "textures/item/reinforced_potion_pouch.png"), w, h, p)

    # Netherite pouch (dark netherite + burnished gold clasp + crimson/emerald glow)
    neth = [
        "................",
        "......OOOO......",
        ".....OGFFGO.....",
        "....OGQFFQGO....",
        ".....OGGGGO.....",
        "....OGNNNNGO....",
        "...OGNLLLLNGO...",
        "..OGNLGFFGLNGO..",
        "..OGNLGYYGLNGO..",
        "..OGNLGGGGGLNGO.".replace("NGN", "NN").replace("O.", "O"),
        "..OGNDDDDDDNGO..",
        "..OGGGDDDDGGGO..",
        "...OOGDDDDGOO...",
        "....OOGGGGOO....",
        ".....OOOOOO.....",
        "................",
    ]
    neth[9] = "..OGNLGGGGGLNO.."
    neth_pal = {
        "O": hex_rgba("141013"),
        "N": hex_rgba("4A4246"),
        "L": hex_rgba("655A5F"),
        "D": hex_rgba("312B2E"),
        "G": hex_rgba("C99733"),
        "Y": hex_rgba("F8DF7B"),
        "F": hex_rgba("FF5F7E"),
        "Q": hex_rgba("9E2A45"),
    }
    w, h, p = draw_grid(neth, neth_pal)
    write_png(os.path.join(ASSETS, "textures/item/netherite_potion_pouch.png"), w, h, p)


def make_alchemy_table():
    # Top: dark spruce rim, warm bone parchment inlay, brass circle, glowing flask & gem spots
    wood_d = hex_rgba("3E2A1E")
    wood_m = hex_rgba("5B3E2A")
    wood_l = hex_rgba("745138")
    stone_d = hex_rgba("2A2C33")
    stone_m = hex_rgba("3C404A")
    gold = hex_rgba("D1A347")
    gold_l = hex_rgba("F4D378")
    amethyst = hex_rgba("B772F5")
    teal = hex_rgba("4CD2C6")

    top = [[wood_m for _ in range(16)] for _ in range(16)]
    for i in range(16):
        top[0][i] = wood_d
        top[15][i] = wood_d
        top[i][0] = wood_d
        top[i][15] = wood_d
        if 1 <= i <= 14:
            top[1][i] = wood_l
            top[14][i] = wood_d
    rect(top, 2, 2, 12, 12, stone_m)
    rect(top, 3, 3, 10, 10, stone_d)
    # Brass rim inlay
    for i in range(3, 13):
        top[3][i] = gold
        top[12][i] = gold
        top[i][3] = gold
        top[i][12] = gold
    top[3][3] = gold_l
    top[3][12] = gold_l
    # Three potion circles + center amethyst star
    rect(top, 5, 5, 2, 2, teal)
    rect(top, 9, 5, 2, 2, hex_rgba("FF6880"))
    rect(top, 7, 9, 2, 2, amethyst)
    top[7][7] = gold_l
    top[7][8] = gold_l
    top[8][7] = gold
    top[8][8] = gold
    write_png(os.path.join(ASSETS, "textures/block/alchemy_table_top.png"), 16, 16, top)

    # Bottom: sturdy cobbled deepslate base
    bottom = [[stone_m if (x + y) % 3 else stone_d for x in range(16)] for y in range(16)]
    for i in range(16):
        bottom[0][i] = wood_d
        bottom[15][i] = wood_d
        bottom[i][0] = wood_d
        bottom[i][15] = wood_d
    write_png(os.path.join(ASSETS, "textures/block/alchemy_table_bottom.png"), 16, 16, bottom)

    # Front: wood frame, carved arch with hanging potion vials & gold clasp
    front = [[wood_m for _ in range(16)] for _ in range(16)]
    rect(front, 0, 0, 16, 3, wood_l)
    rect(front, 0, 0, 16, 1, wood_d)
    rect(front, 0, 3, 16, 1, gold)
    rect(front, 0, 13, 16, 3, stone_d)
    rect(front, 0, 13, 16, 1, stone_m)
    rect(front, 0, 4, 2, 9, wood_d)
    rect(front, 14, 4, 2, 9, wood_d)
    # Recessed shelf with glowing vials
    rect(front, 2, 4, 12, 9, hex_rgba("221A18"))
    rect(front, 2, 8, 12, 1, wood_l)
    rect(front, 3, 5, 2, 3, teal)
    rect(front, 4, 4, 1, 1, hex_rgba("E0D5C5"))
    rect(front, 7, 5, 2, 3, hex_rgba("FF6880"))
    rect(front, 11, 5, 2, 3, amethyst)
    # Small brass mortar/cauldron basin bottom center
    rect(front, 5, 10, 6, 3, stone_m)
    rect(front, 6, 10, 4, 1, gold_l)
    write_png(os.path.join(ASSETS, "textures/block/alchemy_table_front.png"), 16, 16, front)

    # Side: wood planks with brass corner band & inlaid alembic bottle silhouette
    side = [[wood_m for _ in range(16)] for _ in range(16)]
    rect(side, 0, 0, 16, 3, wood_l)
    rect(side, 0, 0, 16, 1, wood_d)
    rect(side, 0, 3, 16, 1, gold)
    rect(side, 0, 13, 16, 3, stone_d)
    rect(side, 0, 13, 16, 1, stone_m)
    for x in (0, 1, 14, 15):
        for y in range(4, 13):
            side[y][x] = wood_d
    # Diamond emblem
    side[6][7] = gold_l
    side[6][8] = gold_l
    side[7][6] = gold
    side[7][7] = amethyst
    side[7][8] = amethyst
    side[7][9] = gold
    side[8][6] = gold
    side[8][7] = amethyst
    side[8][8] = amethyst
    side[8][9] = gold
    side[9][7] = gold
    side[9][8] = gold
    write_png(os.path.join(ASSETS, "textures/block/alchemy_table_side.png"), 16, 16, side)


def make_gui():
    # 256x256 sheet; main Alchemy Table GUI occupies (0,0)-(176,166)
    img = [[(0, 0, 0, 0) for _ in range(256)] for _ in range(256)]
    bevel_box(img, 0, 0, 176, 166)
    # 3 Potion input slots arranged cleanly left-of-center
    slot_box(img, 26, 22)
    slot_box(img, 48, 22)
    slot_box(img, 70, 22)
    # Catalyst slot underneath middle input slot
    slot_box(img, 48, 52)
    # Subtle gold plus sign between row and catalyst
    gold = hex_rgba("8A6A24")
    rect(img, 55, 43, 4, 2, gold)
    rect(img, 56, 42, 2, 4, gold)
    # Arrow from inputs (92..118, y=35..49) toward output
    arrow_dark = hex_rgba("6D6D6D")
    rect(img, 94, 34, 14, 6, arrow_dark)
    for step in range(8):
        rect(img, 108 + step, 30 + step, 1, 14 - 2 * step, arrow_dark)
    # Output slot (130, 29)
    slot_box(img, 128, 28)
    # Recipe book toggle button icon in sheet at (176, 0), 20x18 (normal) and (196, 0) (hover)
    bevel_box(img, 176, 0, 20, 18, hex_rgba("C6C6C6"), hex_rgba("FFFFFF"), hex_rgba("555555"))
    bevel_box(img, 196, 0, 20, 18, hex_rgba("DFCFA5"), hex_rgba("FFF5D6"), hex_rgba("80652E"))
    for bx in (180, 200):
        rect(img, bx, 3, 12, 12, hex_rgba("5E3422"))
        rect(img, bx + 1, 4, 10, 10, hex_rgba("8B4C30"))
        rect(img, bx + 2, 5, 8, 8, hex_rgba("F2E9D5"))
        rect(img, bx + 5, 5, 2, 8, hex_rgba("C7B28E"))
        rect(img, bx + 3, 7, 2, 1, hex_rgba("9E3A4B"))
        rect(img, bx + 7, 7, 2, 1, hex_rgba("3B8C84"))
    # Player inventory (3x9) at (7, 83) and hotbar (1x9) at (7, 141)
    for row in range(3):
        for col in range(9):
            slot_box(img, 7 + col * 18, 83 + row * 18)
    for col in range(9):
        slot_box(img, 7 + col * 18, 141)
    write_png(os.path.join(ASSETS, "textures/gui/alchemy_table.png"), 256, 256, img)


def make_effect_icons():
    # 18x18 crisp status effect icons
    icons = {
        "lifesteal": (
            [
                "..................",
                "..................",
                "....OOO....OOO....",
                "...ORWRO..ORRRO...",
                "..ORWWWRRORRRRRO..",
                "..ORWWWRRRRRRRDO..",
                "..ORRRRRRRRRRRDO..",
                "...ORRRRRRRRRDO...",
                "....ORRRRRRRDO....",
                ".....ORRRRRDO.....",
                "......ORRRDO......",
                ".......ORDO.......",
                "........OO..G.....",
                "...........GGG....",
                "............G.....",
                "..................",
                "..................",
                "..................",
            ],
            {"O": hex_rgba("3D0A16"), "R": hex_rgba("D92647"), "W": hex_rgba("FF9CAE"), "D": hex_rgba("9E142E"), "G": hex_rgba("F2D16B")},
        ),
        "frost_aura": (
            [
                "........OO........",
                "........CC........",
                "......O.CC.O......",
                "...O..CCWWCC..O...",
                "...CC..CWWC..CC...",
                "....CC.CWWC.CC....",
                "..O..CCWWWWCC..O..",
                ".CCC.CWWBBWWC.CCC.",
                "OCCCCWWBWWBWWCCCCO",
                "OCCCCWWBWWBWWCCCCO",
                ".CCC.CWWBBWWC.CCC.",
                "..O..CCWWWWCC..O..",
                "....CC.CWWC.CC....",
                "...CC..CWWC..CC...",
                "...O..CCWWCC..O...",
                "......O.CC.O......",
                "........CC........",
                "........OO........",
            ],
            {"O": hex_rgba("164C6E"), "C": hex_rgba("5CCBFF"), "W": hex_rgba("E8F9FF"), "B": hex_rgba("2B88C2")},
        ),
        "cleansing": (
            [
                "..................",
                "........GG........",
                ".......GWWG.......",
                ".......GWWG.......",
                "......GYYYYG......",
                "....OOOGYYGOOO....",
                "..OOWWWGGGGWWWOO..",
                "..OWWWYYYYYYWWWO..",
                "...OOWWWWWWWWOO...",
                ".....OGYYYYGO.....",
                "......GYYYYG......",
                ".......GWWG.......",
                ".......GWWG.......",
                "........GG........",
                "....G........G....",
                "...GWG......GWG...",
                "....G........G....",
                "..................",
            ],
            {"O": hex_rgba("7A6228"), "G": hex_rgba("E6B84C"), "Y": hex_rgba("FFF0A6"), "W": hex_rgba("FFFFFF")},
        ),
        "true_sight": (
            [
                "..................",
                "..................",
                "..................",
                "......OOOOOO......",
                "....OOTTTTTTOO....",
                "...OTWWTTTTWWTO...",
                "..OTWTTBBBBTTWTO..",
                ".OTTTTBWWWWBTTTTO.",
                ".OTTTTBWKKWBTTTTO.",
                ".OTTTTBWKKWBTTTTO.",
                ".OTTTTBWWWWBTTTTO.",
                "..OTWTTBBBBTTWTO..",
                "...OTWWTTTTWWTO...",
                "....OOTTTTTTOO....",
                "......OOOOOO......",
                "..................",
                "..................",
                "..................",
            ],
            {"O": hex_rgba("0E3D3A"), "T": hex_rgba("24C7B8"), "W": hex_rgba("E6FFFD"), "B": hex_rgba("137870"), "K": hex_rgba("0A1F24")},
        ),
        "corrosion": (
            [
                "..................",
                "....OOOOOOOOOO....",
                "...OLLGGGGGGDDO...",
                "..OLGGGGGGGGGDDO..",
                "..OLGG..GGGG.DDO..",
                "..OLG...GGGG.DDO..",
                "..OLGGGGGG...DDO..",
                "...OLGGGGG..DDO...",
                "...OLGG...GGDDO...",
                "....OLGGGGGDDDO...",
                ".....O.G..GGDO....",
                "......OG...GDO....",
                ".......O.G..O.....",
                ".......G..O.......",
                "........G...G.....",
                ".......GWG...G....",
                "........G.........",
                "..................",
            ],
            {"O": hex_rgba("233B10"), "L": hex_rgba("B8F255"), "G": hex_rgba("72C92E"), "D": hex_rgba("4A8A1C"), "W": hex_rgba("EBFFBE")},
        ),
    }
    for name, (pattern, pal) in icons.items():
        w, h, p = draw_grid(pattern, pal)
        write_png(os.path.join(ASSETS, f"textures/mob_effect/{name}.png"), w, h, p)


def make_icon():
    # 64x64 Brewbound mod icon: dark slate/indigo frame, golden border, corked potion pouch + glowing amber brew
    base = [
        "BBBBBBBBBBBBBBBB",
        "BGGGGGGGGGGGGGG B".replace(" ", ""),
        "BGPPPPPPPPPPPPGB",
        "BGP..OOOOOO..PGB",
        "BGP.OAAYYAAO.PGB",
        "BGP..OYYYYO..PGB",
        "BGP.OOLLLLOO.PGB",
        "BGPOLLLLLLLLOPGB",
        "BGPOILGGGGLLOPGB",
        "BGPOLGTTTTGLOPGB",
        "BGPOLGTWWTGLOPGB",
        "BGPOLGTTTTGLOPGB",
        "BGPOIDDDDDDDOPGB",
        "BGP.ODDDDDDO.PGB",
        "BGPPPPPPPPPPPPGB",
        "BGGGGGGGGGGGGGG B".replace(" ", ""),
    ]
    base[15] = "BBBBBBBBBBBBBBBB"
    base[14] = "BGGGGGGGGGGGGGGB"
    pal = {
        "B": hex_rgba("1B1921"),
        "G": hex_rgba("D1A347"),
        "P": hex_rgba("2C2634"),
        "O": hex_rgba("120E14"),
        "A": hex_rgba("B772F5"),
        "Y": hex_rgba("F4D378"),
        "L": hex_rgba("8C5532"),
        "I": hex_rgba("A66A43"),
        "D": hex_rgba("57311B"),
        "T": hex_rgba("38D1C4"),
        "W": hex_rgba("D9FFF9"),
    }
    _, _, p = draw_grid(base, pal)
    write_png(os.path.join(ASSETS, "icon.png"), 64, 64, scale_nearest(p, 4))


if __name__ == "__main__":
    make_pouches()
    make_alchemy_table()
    make_gui()
    make_effect_icons()
    make_icon()
    print("Generated all Brewbound textures.")

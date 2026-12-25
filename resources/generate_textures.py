import os.path
from pathlib import Path

from PIL import Image, ImageDraw, ImageEnhance
from PIL.Image import Transpose

from constants import *

_SCRIPT_DIR = Path(__file__).resolve().parent
path = str(_SCRIPT_DIR.parent / 'src' / 'main' / 'resources' / 'assets' / 'firmalife' / 'textures') + '/'
templates_path = str(_SCRIPT_DIR / 'texture_templates') + '/'

# Nightshade jam is tinted like TFC's blackberry jam rather than from its jar content color.
JAM_COLORS = {
    'nightshade_berry': (115, 84, 180),
}

# Existing grape jar blocks use a brighter hand-tuned palette than the jar color would give; leave them alone.
PRESERVED_BLOCK_JARS = ('red_grapes', 'white_grapes')

# Recolors firmalife's fig jar content to the blackberry palette, matching TFC's blackberry jar.
NIGHTSHADE_JAR_MAP = {
    (151, 63, 118): (63, 38, 101),
    (160, 67, 101): (87, 41, 109),
    (126, 64, 107): (53, 38, 81),
    (114, 60, 99): (46, 35, 71),
}

DRIED_NIGHTSHADE_MAP = {
    (4, 2, 2): (4, 3, 8),
    (27, 8, 19): (20, 9, 28),
    (27, 15, 17): (24, 16, 28),
    (40, 24, 31): (34, 26, 44),
    (43, 21, 23): (36, 22, 36),
    (44, 27, 35): (38, 28, 48),
    (49, 19, 37): (42, 20, 54),
    (66, 15, 39): (58, 20, 66),
    (66, 57, 62): (64, 58, 74),
    (106, 83, 88): (104, 90, 118),
}

ROASTED_ACORN_MAP = {
    (94, 66, 47): (70, 44, 24),
    (111, 79, 56): (94, 60, 32),
    (163, 126, 92): (190, 146, 82),
    (165, 113, 64): (158, 98, 42),
}
ROASTED_ACORN_HIGHLIGHTS = ((2, 5), (4, 7), (12, 6), (4, 11))

ROASTED_PECAN_MAP = {
    (85, 43, 21): (62, 34, 16),
    (106, 43, 21): (82, 38, 18),
    (106, 43, 43): (86, 42, 32),
    (106, 64, 43): (92, 54, 28),
    (128, 64, 43): (116, 64, 32),
    (149, 85, 64): (152, 92, 48),
    (170, 85, 64): (180, 106, 50),
    (170, 106, 64): (196, 138, 68),
}
ROASTED_PECAN_HIGHLIGHTS = ((7, 7), (11, 10), (12, 12), (4, 4))

ROASTED_PINE_NUT_MAP = {
    (124, 116, 89): (102, 76, 42),
    (160, 148, 107): (150, 114, 62),
    (169, 157, 116): (194, 158, 94),
}
ROASTED_PINE_NUT_HIGHLIGHTS = ((9, 9), (6, 11), (11, 13))

CHESTNUT_FLATBREAD_MAP = {
    (68, 54, 27): (26, 18, 8),
    (77, 62, 32): (38, 27, 12),
    (86, 69, 36): (52, 37, 17),
    (96, 77, 40): (66, 48, 22),
    (125, 99, 50): (88, 64, 30),
    (141, 114, 58): (104, 76, 36),
    (169, 130, 56): (124, 92, 44),
}
CHESTNUT_FLATBREAD_FLECKS = {
    (5, 11): (172, 146, 108),
    (9, 10): (168, 142, 104),
    (7, 12): (164, 138, 100),
    (4, 10): (76, 52, 24),
}
CHESTNUT_FLATBREAD_DOUGH_STOPS = (
    (82, 70, 58), (104, 88, 72), (130, 110, 88), (154, 130, 102), (176, 152, 122),
)
CHESTNUT_FLATBREAD_DOUGH_FLECKS = {
    (5, 10): (104, 74, 44),
    (8, 9): (116, 82, 48),
    (11, 11): (98, 70, 42),
    (6, 12): (166, 134, 92),
    (4, 13): (154, 120, 78),
}

# Striped sunflower seeds: D = shell, M = lit shell edge, H = stripe.
SUNFLOWER_SEED_ART = (
    '................',
    '...M.......M....',
    '..DHD.....DHD...',
    '..DMD.....DMD...',
    '...D.......D....',
    '.......M........',
    '......DHD...M...',
    '......DMD..DHD..',
    '.......D...DMD..',
    '...M........D...',
    '..DHD...........',
    '..DMD...M...M...',
    '...D...DHD.DHD..',
    '.......DMD.DMD..',
    '........D...D...',
    '................',
)
SUNFLOWER_SEED_COLORS = {
    'raw': {'D': (50, 44, 36), 'M': (98, 84, 66), 'H': (228, 214, 180)},
    'roasted': {'D': (74, 46, 24), 'M': (132, 90, 46), 'H': (238, 206, 130)},
}

# Roasted melon seeds: based on TFC's melon seed shape, recolored toasted.
ROASTED_MELON_SEED_ART = (
    '................',
    '................',
    '........MM......',
    '........DD......',
    '....DD..........',
    '....MM..DD..L...',
    '........DD..MM..',
    '........MM..DD..',
    '....L.D.DD......',
    '...MM.D.........',
    '...DD...L..DD...',
    '.......MM..DD...',
    '................',
    '................',
    '................',
    '................',
)
ROASTED_MELON_SEED_COLORS = {'D': (70, 40, 20), 'M': (128, 78, 36), 'L': (212, 166, 90)}

def save_png(img: Image, out: str):
    """Skips pixel-identical existing files so rerunning only writes actual changes."""
    if os.path.exists(out):
        existing = Image.open(out).convert('RGBA')
        if existing.size == img.size and existing.tobytes() == img.convert('RGBA').tobytes():
            return
    os.makedirs(os.path.dirname(out), exist_ok=True)
    img.save(out)


def save(img: Image, rel_path: str):
    out = path + rel_path + '.png'
    os.makedirs(os.path.dirname(out), exist_ok=True)
    save_png(img, out)


def get_jar_color(name: str):
    img = Image.open(path + 'item/jar/' + name + '.png').convert('RGBA')
    return img.getpixel((7, 7))

def easy_colorize(color, from_path, to_path, saturation: float = 1):
    img = Image.open(from_path + '.png')
    new_image = put_on_all_pixels(img, color)
    if saturation != 1:
        new_image = ImageEnhance.Color(new_image).enhance(saturation)
    save_png(new_image, to_path + '.png')

def put_on_all_pixels(img: Image, color) -> Image:
    if isinstance(color, int):
        color = (color, color, color, 255)
    img = img.convert('RGBA')
    for x in range(0, img.width):
        for y in range(0, img.height):
            dat = img.getpixel((x, y))
            grey = (dat[0] + dat[1] + dat[2]) / 3 / 255
            if dat[3] > 0:
                tup = (int(color[0] * grey), int(color[1] * grey), int(color[2] * grey))
                img.putpixel((x, y), tup)
    return img


def recolor_image(img: Image, mapping: dict, highlights=(), highlight_color=None) -> Image:
    out = img.convert('RGBA').copy()
    for x in range(out.width):
        for y in range(out.height):
            dat = out.getpixel((x, y))
            if dat[3] > 0:
                mapped = mapping.get(dat[:3])
                if mapped is not None:
                    out.putpixel((x, y), (*mapped, dat[3]))
    if highlight_color is not None:
        for x, y in highlights:
            if out.getpixel((x, y))[3] > 0:
                out.putpixel((x, y), (*highlight_color, 255))
    return out


def recolor_file(src_rel: str, dst_rel: str, mapping: dict, highlights=(), highlight_color=None):
    src = Image.open(path + src_rel + '.png').convert('RGBA')
    save(recolor_image(src, mapping, highlights, highlight_color), dst_rel)


def luminance_map(img: Image, stops) -> Image:
    out = img.convert('RGBA').copy()
    lum = []
    for x in range(out.width):
        for y in range(out.height):
            dat = out.getpixel((x, y))
            if dat[3] > 0:
                lum.append((0.299 * dat[0] + 0.587 * dat[1] + 0.114 * dat[2]) / 255)
    lo, hi = min(lum), max(lum)
    for x in range(out.width):
        for y in range(out.height):
            dat = out.getpixel((x, y))
            if dat[3] == 0:
                continue
            l = (0.299 * dat[0] + 0.587 * dat[1] + 0.114 * dat[2]) / 255
            t = (l - lo) / (hi - lo) if hi > lo else 0
            pos = t * (len(stops) - 1)
            i = min(int(pos), len(stops) - 2)
            f = pos - i
            a, b = stops[i], stops[i + 1]
            out.putpixel((x, y), (round(a[0] + (b[0] - a[0]) * f), round(a[1] + (b[1] - a[1]) * f), round(a[2] + (b[2] - a[2]) * f), dat[3]))
    return out


def apply_pixels(img: Image, pixels: dict) -> Image:
    out = img.convert('RGBA').copy()
    for (x, y), color in pixels.items():
        if out.getpixel((x, y))[3] > 0:
            out.putpixel((x, y), (*color, 255))
    return out


def draw_art(art, colors: dict) -> Image:
    assert all(len(row) == 16 for row in art), 'Seed art must be 16x16'
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(art):
        for x, c in enumerate(row):
            if c != '.':
                img.putpixel((x, y), (*colors[c], 255))
    return img


def big_barrel(wood: str):
    log = Image.open(templates_path + f'wood/log/{wood}.png').convert('RGBA')
    log_90 = Image.open(templates_path + f'wood/log/{wood}.png').convert('RGBA').transpose(Transpose.TRANSVERSE)
    sheet = Image.open(templates_path + f'wood/sheet/{wood}.png').convert('RGBA')
    plank = Image.open(templates_path + f'wood/planks/{wood}.png').convert('RGBA')
    plank_90 = Image.open(templates_path + f'wood/planks/{wood}.png').convert('RGBA').transpose(Transpose.TRANSVERSE)
    log_mask = Image.open(templates_path + f'bigbarrel/log_template.png').convert('L')
    sheet_mask = Image.open(templates_path + f'bigbarrel/sheet_template.png').convert('L')
    plank_mask = Image.open(templates_path + f'bigbarrel/planks_template.png').convert('L')
    side_plank_mask = Image.open(templates_path + f'bigbarrel/side_planks_template.png').convert('L')
    side_log_mask = Image.open(templates_path + f'bigbarrel/side_logs_template.png').convert('L')
    big_log = fill_image(log, 32, 32, 16, 16)
    big_log_90 = fill_image(log_90, 32, 32, 16, 16)
    big_sheet = fill_image(sheet, 32, 32, 16, 16)
    big_plank = fill_image(plank, 32, 32, 16, 16)
    big_plank_90 = fill_image(plank_90, 32, 32, 16, 16)

    base_img = Image.new('RGBA', (32, 32), color=(0, 0, 0, 0))
    base_img.paste(big_plank_90, mask=plank_mask)
    base_img.paste(big_sheet, mask=sheet_mask)
    base_img.paste(big_log, mask=log_mask)

    side_img = Image.new('RGBA', (32, 32), color=(0, 0, 0, 0))
    side_img.paste(big_plank, mask=side_plank_mask)
    side_img.paste(big_log, mask=side_log_mask)
    side_img2 = Image.new('RGBA', (32, 32), color=(0, 0, 0, 0))
    side_img2.paste(big_plank_90, mask=side_plank_mask)
    side_img2.paste(big_log_90, mask=side_log_mask)

    i = 0
    for x, y in ((0, 0), (16, 0), (0, 16), (16, 16)):
        img = base_img.copy().crop((x, y, x + 16, y + 16))
        save_png(img, path + 'block/wood/big_barrel/%s_%s.png' % (wood, i))
        img2 = side_img.copy().crop((x, y, x + 16, y + 16))
        save_png(img2, path + 'block/wood/big_barrel/%s_%s_side.png' % (wood, i))
        save_png(img2, path + 'block/wood/big_barrel/%s_%s_top.png' % (wood, i))
        i += 1


def fill_image(tile_instance, width: int, height: int, tile_width: int, tile_height: int):
    image_instance = Image.new('RGBA', (width, height))
    for i in range(0, int(width / tile_width)):
        for j in range(0, int(height / tile_height)):
            image_instance.paste(tile_instance, (i * tile_width, j * tile_height))
    return image_instance


def nightshade_jar():
    for src, dst in (('item/jar/fig', 'item/jar/nightshade_berry'), ('item/jar/fig_unsealed', 'item/jar/nightshade_berry_unsealed')):
        recolor_file(src, dst, NIGHTSHADE_JAR_MAP)


def roasted_nuts():
    recolor_file('item/food/acorns', 'item/food/roasted_acorns', ROASTED_ACORN_MAP, ROASTED_ACORN_HIGHLIGHTS, (226, 190, 102))
    recolor_file('item/food/pecans', 'item/food/roasted_pecans', ROASTED_PECAN_MAP, ROASTED_PECAN_HIGHLIGHTS, (228, 188, 100))
    recolor_file('item/food/pine_nuts', 'item/food/roasted_pine_nuts', ROASTED_PINE_NUT_MAP, ROASTED_PINE_NUT_HIGHLIGHTS, (226, 194, 122))


def chestnut_flatbreads():
    recolor_file('item/food/wheat_flatbread', 'item/food/chestnut_flatbread', CHESTNUT_FLATBREAD_MAP)
    flatbread = Image.open(path + 'item/food/chestnut_flatbread.png').convert('RGBA')
    save(apply_pixels(flatbread, CHESTNUT_FLATBREAD_FLECKS), 'item/food/chestnut_flatbread')

    dough = Image.open(path + 'item/food/wheat_flatbread_dough.png').convert('RGBA')
    dough = luminance_map(dough, CHESTNUT_FLATBREAD_DOUGH_STOPS)
    save(apply_pixels(dough, CHESTNUT_FLATBREAD_DOUGH_FLECKS), 'item/food/chestnut_flatbread_dough')


def seeds():
    save(draw_art(SUNFLOWER_SEED_ART, SUNFLOWER_SEED_COLORS['raw']), 'item/food/sunflower_seeds')
    save(draw_art(SUNFLOWER_SEED_ART, SUNFLOWER_SEED_COLORS['roasted']), 'item/food/roasted_sunflower_seeds')
    save(draw_art(ROASTED_MELON_SEED_ART, ROASTED_MELON_SEED_COLORS), 'item/food/roasted_melon_seeds')


def cracked_coconut():
    empty = Image.open(path + 'item/cracked_coconut_empty.png').convert('RGBA')
    fluid = Image.open(path + 'item/cracked_coconut_fluid.png').convert('RGBA')
    overlay = Image.open(path + 'item/cracked_coconut_overlay.png').convert('RGBA')
    water = {172: (184, 216, 186), 180: (206, 230, 208), 210: (232, 246, 234), 219: (248, 255, 250)}
    out = empty.copy()
    for x in range(16):
        for y in range(16):
            dat = fluid.getpixel((x, y))
            if dat[3] > 0:
                lum = round((dat[0] + dat[1] + dat[2]) / 3)
                nearest = min(water.keys(), key=lambda k: abs(k - lum))
                out.putpixel((x, y), (*water[nearest], 255))
    for x, y in ((9, 5), (8, 7)):
        if out.getpixel((x, y))[3] > 0:
            out.putpixel((x, y), (255, 255, 255, 255))
    for x in range(16):
        for y in range(16):
            dat = overlay.getpixel((x, y))
            if dat[3] > 0:
                out.putpixel((x, y), dat)
    save(out, 'item/cracked_coconut')


def dried_nightshade_berry():
    recolor_file('item/dried/dried_blackberry', 'item/dried/dried_nightshade_berry', DRIED_NIGHTSHADE_MAP)


def coconut_milk_pineapple_chunks():
    img = Image.open(path + 'item/food/pineapple_chunks.png').convert('RGBA')
    out = img.copy()
    for x in range(img.width):
        for y in range(img.height):
            r, g, b, a = img.getpixel((x, y))
            if a > 0:
                out.putpixel((x, y), (round(r * 0.55 + 252 * 0.45), round(g * 0.55 + 244 * 0.45), round(b * 0.55 + 205 * 0.45), a))
    for x, y, c in ((6, 9, (255, 252, 230, 230)), (7, 10, (255, 252, 230, 200)), (10, 6, (255, 250, 220, 210)), (5, 11, (250, 240, 200, 190)), (9, 12, (255, 250, 225, 200))):
        if 0 <= x < 16 and 0 <= y < 16 and out.getpixel((x, y))[3] > 0:
            out.putpixel((x, y), c)
    save(out, 'item/food/coconut_milk_pineapple_chunks')


def main():
    for wood in TFC_WOODS.keys():
        big_barrel(wood)
    nightshade_jar()
    for fruit in FL_FRUITS:
        jar_color = get_jar_color(fruit)
        if fruit not in PRESERVED_BLOCK_JARS:
            easy_colorize(jar_color, templates_path + 'jar_content', path + 'block/jar/%s' % fruit, 2)
        jam_color = JAM_COLORS.get(fruit, jar_color)
        easy_colorize(jam_color, templates_path + 'jam', path + 'item/food/%s_jam' % fruit, 2)
    roasted_nuts()
    chestnut_flatbreads()
    seeds()
    cracked_coconut()
    dried_nightshade_berry()
    coconut_milk_pineapple_chunks()


if __name__ == '__main__':
    main()

"""Icon options for Gany's Collection, flat front-on pixel art from the mod's own textures (releasekit STYLE.md 2).

a  Three worlds: a 50x50 badge split three ways like the banner's cut, endstone tiles (End) on top, fertilised soil
   (Surface) lower left, tilled netherrack (Nether) lower right, each holding one of the mod's items at 1x:
   the ender bag, a cup of tea and a lava berry. Ink seams, lit seam edges, a two-ring glow behind each item, an endium rim.
b  Hero: the reinforced ender scythe at 1x on a 20x20 End night (dithered purple sky, a few stars, a strip of endstone
   tiles) and a hard shadow, no frame.
c  Logo mark: the spritefade style (logokit/spritefade.py) with the cup of tea over a warm brown fade.
Round 3 (--round 3), no items, built from the approved banner (tools/make_banner.py) on an 80x80 grid, the banner's
own density at 400 px, with its teal Pixelify lettering:
a  An 80x80 crop of the banner's End / Surface / Nether strata with a big Pixelify "G" (6 grid pixels per font pixel).
b  The same crop with "Gany's" at the banner's own title size.
c  End | Surface | Nether as three upright strips with wavy ink seams and a small "GC" monogram on the soil.
Run from the repo root:
    python tools/make_icon_options.py <out dir> [--round 2|3]   -> icon_a.png, icon_b.png, icon_c.png at 400x400
"""
import math
import os
import sys

from PIL import Image

sys.path.insert(0, "H:/AI_MC_Modding/_toolkit/logokit")
from bannerkit import BAYER, Canvas, palette  # noqa: E402
from pixeltitle import pixel_mask  # noqa: E402
import spritefade as sf  # noqa: E402

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_banner as mb  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "ganyscollection", "textures")
B = lambda p: os.path.join(TEX, "block", p)
I = lambda p: os.path.join(TEX, "item", p)
INK = (24, 14, 18, 255)


def tex(path):
    return Image.open(path).convert("RGBA").crop((0, 0, 16, 16))


def scale(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


def on(x, y, t):
    """Ordered dither: True on a share t of pixels."""
    return BAYER[y % 4][x % 4] < t * 16


def teal_rim():
    teal = [c for c in palette(I("endium_ingot.png"), 8, top=24) if c[1] > 150][::-1]
    return teal[0], scale(teal[-1], 0.55)


def rim(im, lit, dark, r=3, ink=True):
    """Rounded 1-pixel endium rim, lit on the top and left, dark on the bottom and right, an ink line just inside."""
    w, h = im.size
    px = im.load()

    def inside(x, y):
        dx = max(0, r - x, x - (w - 1 - r))
        dy = max(0, r - y, y - (h - 1 - r))
        return dx * dx + dy * dy <= r * r + 0.5

    for y in range(h):
        for x in range(w):
            if not inside(x, y):
                px[x, y] = (0, 0, 0, 0)
    for y in range(h):
        for x in range(w):
            if not inside(x, y):
                continue
            nb = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))]
            out = [p for p in nb if not (0 <= p[0] < w and 0 <= p[1] < h) or not inside(*p)]
            if out:
                px[x, y] = lit if x + y < w - 1 else dark
    if ink:
        for y in range(1, h - 1):
            for x in range(1, w - 1):
                if px[x, y][3] and px[x, y] not in (lit, dark) and any(
                        px[x + dx, y + dy] in (lit, dark) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    px[x, y] = INK
    return im


def put_item(im, sprite, ox, oy, glow=None, glow_r=10.0, glow_k=0.35, outline=True):
    """Item at 1x with a two-ring glow behind it, a 1-pixel ink-dark outline of its own colours and a hard shadow."""
    px = im.load()
    w, h = im.size
    a = sprite.load()
    solid = {(x, y) for y in range(16) for x in range(16) if a[x, y][3] > 127}
    if glow:
        cx, cy = ox + 7.5, oy + 7.5
        for y in range(h):
            for x in range(w):
                d = math.hypot(x - cx, y - cy) / glow_r
                if d < 1:                                   # two hard rings, no dither, so it reads as light
                    px[x, y] = mix(px[x, y], glow, glow_k if d < 0.55 else glow_k * 0.45)
    ring = {(x + dx, y + dy) for x, y in solid for dx in (-1, 0, 1) for dy in (-1, 0, 1)} - solid
    for x, y in ring:                                         # hard shadow down-right
        p = (ox + x + 1, oy + y + 1)
        if (x + 1, y + 1) not in solid and 0 <= p[0] < w and 0 <= p[1] < h:
            px[p] = scale(px[p], 0.45)
    for x, y in (ring if outline else ()):
        nb = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (x + dx, y + dy) in solid]
        if not nb:
            nb = [(x + dx, y + dy) for dx in (-1, 1) for dy in (-1, 1) if (x + dx, y + dy) in solid]
        c = a[nb[0]]
        lit = any(p[0] > x or p[1] > y for p in nb) and not any(p[0] < x or p[1] < y for p in nb)
        o = mix(scale(c, 0.42 if lit else 0.28), (40, 20, 60), 0.25)
        if 0 <= ox + x < w and 0 <= oy + y < h:
            px[ox + x, oy + y] = o
    for x, y in solid:
        px[ox + x, oy + y] = a[x, y][:3] + (255,)


def icon_a():
    N = 50
    im = Image.new("RGBA", (N, N))
    px = im.load()
    rocks = [(tex(B("endstone_tiles.png")), 0.62), (tex(B("fertilised_soil_top.png")), 0.82),
             (tex(B("tilled_netherrack_top.png")).rotate(90), 0.5)]
    cx, cy = 25.0, 28.0

    def sector(x, y):
        ang = math.degrees(math.atan2(-(y + 0.5 - cy), x + 0.5 - cx)) % 360
        return 0 if 30 <= ang < 150 else (1 if 150 <= ang < 270 else 2)

    for y in range(N):
        for x in range(N):
            s = sector(x, y)
            t, f = rocks[s]
            d = math.hypot(x - 24.5, y - 24.5) / 34.0             # darken toward the rim
            px[x, y] = scale(t.getpixel((x % 16, y % 16)), f * (1.05 - 0.45 * d * d))
    base = [[sector(x, y) for x in range(N)] for y in range(N)]
    for y in range(N):
        for x in range(N):
            s = base[y][x]
            if (x + 1 < N and base[y][x + 1] != s) or (y + 1 < N and base[y + 1][x] != s):
                px[x, y] = INK
    for y in range(N):                                         # lit edge below and right of each seam, shadow above
        for x in range(N):
            if px[x, y] == INK:
                continue
            if (x > 0 and px[x - 1, y] == INK) or (y > 0 and px[x, y - 1] == INK):
                px[x, y] = scale(px[x, y], 1.3)
    r = 13.0
    spots = []
    for s, ang in ((0, 90), (1, 210), (2, 330)):
        spots.append((round(cx + r * math.cos(math.radians(ang)) - 7.5), round(cy - r * math.sin(math.radians(ang)) - 7.5)))
    put_item(im, tex(I("ender_bag.png")), *spots[0], glow=(150, 120, 200, 255), glow_r=11, glow_k=0.45)
    put_item(im, tex(I("cup_of_tea.png")), *spots[1], glow=(240, 220, 170, 255), glow_r=11, glow_k=0.45)
    put_item(im, tex(I("lava_berry.png")), *spots[2], glow=(255, 170, 60, 255), glow_r=11, glow_k=0.6)
    lit, dark = teal_rim()
    return rim(im, lit, dark, r=3)


def icon_b():
    N = 20
    im = Image.new("RGBA", (N, N))
    px = im.load()
    sky = [(58, 34, 78, 255), (40, 22, 58, 255), (26, 14, 40, 255), (16, 9, 26, 255)]
    for y in range(N):
        t = y / (N - 1) * (len(sky) - 1)
        i = min(len(sky) - 2, int(t))
        for x in range(N):
            px[x, y] = sky[i + 1] if on(x, y, t - i) else sky[i]
    ground = tex(B("endstone_tiles.png"))
    for y in range(16, N):
        for x in range(N):
            px[x, y] = scale(ground.getpixel((x % 16, (y - 16 + 4) % 16)), 0.8 - 0.07 * (y - 16))
    for x in range(N):
        px[x, 16] = scale(px[x, 16], 1.2)                      # lit top of the endstone
        px[x, 15] = mix(px[x, 15], INK, 0.5)                   # its shadow line on the sky
    for x, y, c in ((4, 3, (230, 220, 245)), (15, 6, (200, 180, 230)), (3, 10, (170, 150, 210)), (12, 2, (190, 170, 225))):
        px[x, y] = c + (255,)
    put_item(im, tex(I("reinforced_ender_scythe.png")), 2, 1, outline=False)
    return im


def icon_c():
    return sf.icon(I("cup_of_tea.png"), tint=(150, 95, 60), seed=5)


R3 = 80   # same density as the banner: 80 grid pixels at x5 = 400


def banner_crop(x0):
    cv = Canvas(mb.W, mb.H)
    mb.strata(cv)
    out = Canvas(R3, R3)
    out.im.paste(cv.im.crop((x0, 0, x0 + R3, R3)))
    return out


def corners(cv, r=4):
    """Round the corners and run a 1-pixel ink line round the edge, lit teal inside on the top and left."""
    px = cv.im.load()
    def inside(x, y):
        dx = max(0, r - x, x - (R3 - 1 - r)); dy = max(0, r - y, y - (R3 - 1 - r))
        return dx * dx + dy * dy <= r * r + 0.5
    edge = []
    for y in range(R3):
        for x in range(R3):
            if not inside(x, y):
                px[x, y] = (0, 0, 0, 0)
            elif any(not (0 <= x + a < R3 and 0 <= y + b < R3) or not inside(x + a, y + b)
                     for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edge.append((x, y))
    for x, y in edge:
        px[x, y] = mb.INK
    return cv


GRAIN = [[1.0, 1.04, 0.97, 1.0], [0.96, 1.0, 1.03, 0.98], [1.03, 0.98, 1.0, 1.04], [1.0, 0.96, 1.02, 0.97]]


def grain(cv, m, ox, oy, k):
    """A barely-there tone pattern inside a big letter, one cell per font pixel, so the wide teal faces aren't flat.
    The lit and shadowed edge pixels keep their colours."""
    px = cv.im.load()
    pts = {(ox + x, oy + y) for x, y in m}
    for x, y in pts:
        if all((x + a, y + b) in pts for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            f = GRAIN[((y - oy) // k + (x - ox) // k) % 4][((x - ox) + (y - oy)) % 4]
            px[x, y] = mb.scale(px[x, y], f)


def r3_a(x0=88, k=6):
    cv = banner_crop(x0)
    m, w, h = pixel_mask("G", k)
    ox, oy = (R3 - w) // 2 - 1, (R3 - h) // 2 + 2
    mb.title(cv, m, ox, oy, drop=(2, 3))
    grain(cv, m, ox, oy, k)
    return corners(cv).im


def r3_b(x0=88):
    cv = banner_crop(x0)
    m, w, h = pixel_mask("Gany's", 2, gap=2)
    mb.title(cv, m, (R3 - w) // 2, 38 - h // 2)
    return corners(cv).im


def r3_c(k=2):
    """End | Surface | Nether as three upright strips with wavy ink seams, the GC monogram across the middle."""
    cv = Canvas(R3, R3)
    order = ["end", "surface", "nether"]
    bright = {b: f for b, _, _, _, f in mb.BANDS}
    def seam(i, y):
        base = (24, 56)[i - 1]
        return base + 2.0 * math.sin(y / 11.0 + i * 1.9) + 1.2 * math.sin(y / 5.0 + i)
    for y in range(R3):
        tops = [-99, seam(1, y), seam(2, y)]
        for x in range(R3):
            i = max(j for j in range(3) if x >= tops[j])
            band = order[i]
            t = mb.ROCK[band] if band != "nether" else mb.ROCK["nether"].rotate(-90)
            col = mb.scale(t.getpixel((x % 16, y % 16)), bright[band])
            d = x - tops[i]
            if i and d < 1:
                col = mb.INK
            elif i and d < 2:
                col = mb.scale(col, 1.3)
            elif i < 2 and tops[i + 1] - x <= 1:
                col = mb.scale(col, 0.5)
            elif i < 2 and tops[i + 1] - x <= 2.5:
                col = mb.scale(col, 0.72)
            col = mb.scale(col, 1.0 - 0.18 * (y / R3))              # a little darker toward the foot
            cv.put(x, y, col)
    m, w, h = pixel_mask("GC", k, gap=k)
    mb.title(cv, m, (R3 - w) // 2, (R3 - h) // 2, drop=(1, 2))
    return corners(cv).im


def save(im, path):
    k = 400 // im.width
    im.resize((im.width * k, im.height * k), Image.NEAREST).save(path)


if __name__ == "__main__":
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("out", nargs="?", default=os.path.join(ROOT, "build", "icon_options"))
    ap.add_argument("--round", choices=("2", "3"), default="3")
    a = ap.parse_args()
    out, rnd = a.out, a.round
    os.makedirs(out, exist_ok=True)
    sets = {"2": (icon_a, icon_b, icon_c), "3": (r3_a, r3_b, r3_c)}[rnd]
    for name, fn in zip("abc", sets):
        save(fn(), os.path.join(out, "icon_%s.png" % name))
    print("wrote", out)

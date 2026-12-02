"""Icon options for Gany's Collection, flat front-on pixel art from the mod's own textures (releasekit STYLE.md 2).

a  Three worlds: a 50x50 badge split three ways like the banner's cut, endstone tiles (End) on top, fertilised soil
   (Surface) lower left, tilled netherrack (Nether) lower right, each holding one of the mod's items at 1x:
   the ender bag, a cup of tea and a lava berry. Ink seams, lit seam edges, a two-ring glow behind each item, an endium rim.
b  Hero: the reinforced ender scythe at 1x on a 20x20 End night (dithered purple sky, a few stars, a strip of endstone
   tiles) and a hard shadow, no frame.
c  Logo mark: the spritefade style (logokit/spritefade.py) with the cup of tea over a warm brown fade.
Run from the repo root:
    python tools/make_icon_options.py <out dir>   -> icon_a.png, icon_b.png, icon_c.png at 400x400
"""
import math
import os
import sys

from PIL import Image

sys.path.insert(0, "H:/AI_MC_Modding/_toolkit/logokit")
from bannerkit import BAYER, palette  # noqa: E402
import spritefade as sf  # noqa: E402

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


def save(im, path):
    k = 400 // im.width
    im.resize((im.width * k, im.height * k), Image.NEAREST).save(path)


if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "build", "icon_options")
    os.makedirs(out, exist_ok=True)
    for name, fn in (("a", icon_a), ("b", icon_b), ("c", icon_c)):
        save(fn(), os.path.join(out, "icon_%s.png" % name))
    print("wrote", out)

"""Gany's Collection's CurseForge banner and icon, pixel art with _toolkit/logokit (releasekit STYLE.md).

Banner: a cut down through the three dimensions the mod covers, drawn from the mod's own block textures at 1x, front-on:
endstone tiles for the End on top, fertilised soil for the Surface in the middle and tilled netherrack for the Nether at
the bottom. Each band is lit along its top edge and shadowed under the band above. The title is set in a real typeface
cut to pixels, filled with the endium ingot's teal, with a 1-pixel ink outline and a hard drop shadow, resting on the
Surface band.
Icon: the spritefade style, the endium ingot over a fade in its own teal.
Run from the repo root:
    python tools/make_banner.py [face]   -> branding/banner_*.png, branding/icon_*.png
    python tools/make_banner.py --font PirataOne-Regular.ttf --text "Gany's Collection" --out x.png
        -> only the banner, 1280x400, at x.png (font options; branding/ is left alone)
    --variation Bold picks a named instance of a variable font; --height and --tracking size the title;
    --pixel 2 sets Pixelify Sans on its own font grid instead.
"""
import math
import os
import sys

from PIL import Image

sys.path.insert(0, "H:/AI_MC_Modding/_toolkit/logokit")
from bannerkit import Canvas, ttf_mask, ttf_mask_var, mask_title, up, save_all, palette  # noqa: E402
import spritefade as sf  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "ganyscollection", "textures")
B = lambda p: os.path.join(TEX, "block", p)
I = lambda p: os.path.join(TEX, "item", p)
FONTS = "H:/AI_MC_Modding/_toolkit/logokit/fonts/"
W, H = 256, 80


def frame0(path):
    return Image.open(path).convert("RGBA").crop((0, 0, 16, 16))


ROCK = {
    "end": frame0(B("endstone_tiles.png")),
    "surface": frame0(B("fertilised_soil_top.png")),
    "nether": frame0(B("tilled_netherrack_top.png")).rotate(90),   # furrows run along the band
}
# top to bottom: (band, mean top edge, wave amplitude, phase, brightness)
BANDS = [("end", 0, 0, 0.0, 0.92), ("surface", 22, 2.5, 0.6, 0.6), ("nether", 58, 2.5, 2.4, 0.9)]
INK = (24, 14, 18, 255)


def edge(i, x):
    _, y, a, p, _ = BANDS[i]
    if i == 0:
        return -99
    return y + a * math.sin(x / 23.0 + p) + 0.8 * a * math.sin(x / 9.0 + p * 1.7)


def scale(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)


def strata(cv):
    for x in range(W):
        tops = [edge(i, x) for i in range(len(BANDS))]
        for y in range(H):
            i = max(k for k in range(len(BANDS)) if y >= tops[k])
            band, _, _, _, bright = BANDS[i]
            c = scale(ROCK[band].getpixel((x % 16, y % 16)), bright)
            d = y - tops[i]
            if i and d < 1:
                c = INK                                  # crisp ink seam between bands
            elif i and d < 2:
                c = scale(c, 1.3)                        # lit top edge of each band
            elif i == 1:
                c = scale(c, 1.0 - 0.25 * min(1.0, (d - 2) / 30.0))   # soil darkens with depth
            elif i < len(BANDS) - 1 and tops[i + 1] - y <= 1:
                c = scale(c, 0.5)                        # shadow along the bottom of each band
            elif i < len(BANDS) - 1 and tops[i + 1] - y <= 2.5:
                c = scale(c, 0.72)
            cv.put(x, y, c)


def banner(face, text="GANY'S COLLECTION", variation=None, max_h=24, tracking=2, thresh=0.47, pixel=0):
    cv = Canvas(W, H)
    strata(cv)
    teal = [c for c in palette(I("endium_ingot.png"), 8, top=24) if c[1] > 150][::-1]   # the ingot's teals, lightest first
    fill = teal + [scale(teal[-1], 0.82), scale(teal[-1], 0.68)]
    path = face if os.path.isabs(face) else FONTS + face
    if pixel:                                    # a pixel font kept on its own grid, pixel grid pixels per font pixel
        from pixeltitle import pixel_mask
        m, tw, th = pixel_mask(text, pixel, face="pixelify", variation=variation or "Bold", gap=pixel + tracking - 2)
    elif variation:
        m, tw, th = ttf_mask_var(path, text, variation, max_w=212, max_h=max_h, tracking=tracking, thresh=thresh)
    else:
        m, tw, th = ttf_mask(path, text, max_w=212, max_h=max_h, tracking=tracking, thresh=thresh)
    ox, oy = (W - tw) // 2, 40 - th // 2
    mask_title(cv, m, ox, oy, fill, INK, shadow=(12, 6, 8, 255), bottom=scale(teal[-1], 0.5), drop=(1, 2))
    return cv.im


def icon():
    return sf.icon(I("endium_ingot.png"))


def font_option(argv):
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("--font", required=True)
    ap.add_argument("--text", default="GANY'S COLLECTION")
    ap.add_argument("--variation")
    ap.add_argument("--height", type=int, default=24)
    ap.add_argument("--tracking", type=int, default=2)
    ap.add_argument("--thresh", type=float, default=0.47)
    ap.add_argument("--pixel", type=int, default=0, help="Pixelify Sans on its own grid at this scale")
    ap.add_argument("--out", required=True)
    a = ap.parse_args(argv)
    im = banner(a.font, a.text, a.variation, a.height, a.tracking, a.thresh, a.pixel)
    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)
    up(im, 5).save(a.out)
    print("wrote", a.out)


if __name__ == "__main__":
    if any(x.startswith("--") for x in sys.argv[1:]):
        font_option(sys.argv[1:])
        sys.exit()
    face = sys.argv[1] if len(sys.argv) > 1 else "RussoOne-Regular.ttf"
    out = os.path.join(ROOT, "branding")
    ic = icon()
    save_all(banner(face), ic, out)
    sf.save_sizes(ic, out)
    for n in (200, 500):
        p = os.path.join(out, "icon_%dx%d.png" % (n, n))
        if os.path.exists(p):
            os.remove(p)
    print("wrote", out)

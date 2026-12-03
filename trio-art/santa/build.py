#!/usr/bin/env python3
"""Santa trio art for Christmas Week (Mon 21 to Sun 27 Dec 2026), Purrcast and Maps and Cats.
For each Noto cat face Purrcast uses as a weather glyph (Glyphs.catFor; "black" is the night cat) it draws:
  trio-<mood>     plain Noto cat + Santa cat (same face with a Santa hat, white beard, red coat) + Noto Santa Claus (1F385)
  pair-<mood>     plain Noto cat + Santa cat
  santacat-<mood> the Santa cat alone
  santa           Noto Santa Claus alone
  mood "day" is Christmas Day (Fri 25): a heart-eyes cat beside a kissing Santa cat.
Sources are the Google Noto Emoji faces (Apache-2.0) via svgmoji (MIT), kept as plain SVG in noto/. Only the hat, beard and coat are drawn here.
Outputs: svg/*.svg (viewBox in 128-unit cells) and png/512, png/256 (height-based, transparent, palette-quantised).
Run: python3 build.py   (needs node + playwright for the PNGs, and Pillow)"""
import re, pathlib, subprocess, shutil, tempfile
from PIL import Image
HERE = pathlib.Path(__file__).parent
NOTO = HERE / "noto"

def inner(name, uid):
    """The Noto face as bare shapes, with its gradient ids made unique so several faces can share one SVG."""
    s = (NOTO / f"{name}.svg").read_text()
    s = re.sub(r"^.*?<svg[^>]*>|</svg>\s*$", "", s, flags=re.S)
    ids = set(re.findall(r'id="([^"]+)"', s))
    for i in ids:
        s = s.replace(f'id="{i}"', f'id="{uid}{i}"').replace(f"url(#{i})", f"url(#{uid}{i})").replace(f'href="#{i}"', f'href="#{uid}{i}"')
    return s

HAT = ('<path d="M26 32C28 8 54 -4 84 2C104 6 116 22 118 42L26 38Z" fill="#e5484d" stroke="#a3201f" stroke-width="2" stroke-linejoin="round"/>'
       '<path d="M40 22C52 10 70 6 86 8" stroke="#fff" stroke-opacity=".4" stroke-width="3" fill="none" stroke-linecap="round"/>'
       '<rect x="18" y="30" width="92" height="16" rx="8" fill="#fff" stroke="#d9d4c8" stroke-width="2"/>'
       '<circle cx="118" cy="44" r="9" fill="#fff" stroke="#d9d4c8" stroke-width="2"/>')
BEARD = ('<path d="M28 94C22 114 42 130 64 130C86 130 106 114 100 94C92 104 80 106 64 106C48 106 36 104 28 94Z" fill="#fff" stroke="#d9d4c8" stroke-width="2"/>'
         '<path d="M44 112Q54 118 64 112Q74 118 84 112" stroke="#d9d4c8" stroke-width="2" fill="none" stroke-linecap="round"/>')
COAT = ('<path d="M10 140C12 120 34 112 64 112C94 112 116 120 118 140Z" fill="#e5484d" stroke="#a3201f" stroke-width="2"/>'
        '<path d="M26 118C40 126 88 126 102 118" stroke="#fff" stroke-width="7" fill="none" stroke-linecap="round"/><rect x="56" y="128" width="16" height="12" fill="#ffd34d"/>')

# Purrcast's weather cats (Glyphs.catFor; "black" is the night cat) -> the Noto face file; "day" is the Christmas Day pair
MOODS = {"smile": "smile", "grin": "grin", "smirk": "smirk", "kiss": "kiss", "plain": "plain", "pout": "pout", "cry": "cry", "weary": "weary", "love": "love", "joy": "joy", "black": "black"}
DAY = ("love", "kiss")   # plain cat with heart eyes, Santa cat blowing a kiss

# night (Purrcast's MOON glyph is the Noto black cat, a side view): a small hat on the head and a red scarf instead of beard and coat
BLACK_HAT = ('<g transform="rotate(-10 52 22)"><path d="M34 22C34 6 48 -4 64 -2C78 0 86 10 86 24L34 24Z" fill="#e5484d" stroke="#a3201f" stroke-width="1.6" stroke-linejoin="round"/>'
             '<path d="M42 12C50 5 60 3 70 5" stroke="#fff" stroke-opacity=".4" stroke-width="2.4" fill="none" stroke-linecap="round"/>'
             '<rect x="29" y="20" width="62" height="11" rx="5.5" fill="#fff" stroke="#d9d4c8" stroke-width="1.6"/><circle cx="88" cy="10" r="6.5" fill="#fff" stroke="#d9d4c8" stroke-width="1.6"/></g>')
BLACK_SCARF = ('<path d="M44 52Q62 64 84 52L88 62Q64 76 40 62Z" fill="#e5484d" stroke="#a3201f" stroke-width="1.6" stroke-linejoin="round"/>'
               '<path d="M52 58L55 68M64 61L67 71M76 58L79 68" stroke="#fff" stroke-width="3" stroke-linecap="round"/>'
               '<path d="M80 58Q92 62 88 86L78 84Q82 70 74 62Z" fill="#e5484d" stroke="#a3201f" stroke-width="1.6" stroke-linejoin="round"/>')

def santa_cat(face, uid):
    if face == "black":
        return inner(face, uid) + BLACK_SCARF + BLACK_HAT
    return COAT + inner(face, uid) + BEARD + HAT

def doc(w, body): return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} 140" width="{w}" height="140">{body}</svg>'
def plain_cell(face, x, uid): return f'<g transform="translate({x} 8) scale(.92)">{inner(face, uid)}</g>'
def santa_fig(x, uid): return f'<g transform="translate({x} 12) scale(.96)">{inner("santa", uid)}</g>'

def build():
    out = HERE / "svg"
    shutil.rmtree(out, ignore_errors=True); out.mkdir()
    jobs = {m: (f, f) for m, f in MOODS.items()}
    jobs["day"] = DAY
    for m, (pf, sf) in jobs.items():
        (out / f"santacat-{m}.svg").write_text(doc(128, santa_cat(sf, "b")))
        pair = plain_cell(pf, 0, "a") + f'<g transform="translate(120 0)">{santa_cat(sf, "b")}</g>'
        (out / f"pair-{m}.svg").write_text(doc(248, pair))
        (out / f"trio-{m}.svg").write_text(doc(372, pair + santa_fig(248, "c")))
    (out / "santa.svg").write_text(doc(128, f'<g transform="translate(0 6) scale(1.02)">{inner("santa", "c")}</g>'))

def render():
    """PNGs through Chromium, drawn big then shrunk (clean edges), then palette-quantised to keep them small."""
    tmp = pathlib.Path(tempfile.mkdtemp())
    subprocess.run(["node", str(HERE / "render.js"), str(HERE / "svg"), str(tmp)], check=True)
    for h in (512, 256):
        d = HERE / "png" / str(h)
        shutil.rmtree(d, ignore_errors=True); d.mkdir(parents=True)
        for f in sorted(tmp.glob("*.png")):
            im = Image.open(f).convert("RGBA")
            w = round(im.width * h / im.height)
            im = im.resize((w, h), Image.LANCZOS)
            im.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE).save(d / f.name, optimize=True)

if __name__ == "__main__":
    build(); render()
    print("wrote", len(list((HERE / "png" / "256").glob("*.png"))), "pictures x 2 sizes")

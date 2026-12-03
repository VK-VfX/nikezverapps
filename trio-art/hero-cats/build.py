#!/usr/bin/env python3
"""Builds the hero-cat SVGs (viewBox 0 0 512 512): one superhero cat, nine emotions, plus a locked silhouette.
The head, ears, whiskers and nose are the Noto cat from mapsandcats/assets/cats; the mask, cape and the faces are drawn on top
in the same style. The hero is always the same character (red mask, red cape, gold clasp); only the face and a few extras change.
Run: python3 build.py"""
import re, pathlib
HERE = pathlib.Path(__file__).parent
CATS = HERE.parent.parent / "mapsandcats" / "assets" / "cats"

def elements(name):
    s = (CATS / name).read_text()
    return re.findall(r"<(?:path|ellipse|circle)[^>]*?/>", s)

GRIN = elements("grin-cat.svg")
GRIN_SMILE = elements("grin-smile-cat.svg")
SMIRK = elements("smirk-cat.svg")
# head parts (same in every Noto cat face): ears and head, stripes, whiskers, inner ears, nose
HEAD = "".join([GRIN[0], GRIN[1], GRIN[2], GRIN[4], GRIN[10]])
NOSE = GRIN[5]
TEETH = "".join(GRIN_SMILE[5:8])               # the big toothy grin from the smiling cat
SMIRK_MOUTH = SMIRK[4] + SMIRK[5]              # the one-sided smirk and its tongue flick

GOLD = "#ffd34d"
INK = "#2b2b33"

# Five hero looks: each pairs a mask shape with its own colour, and the cape and collar follow the colour.
THEMES = [
    dict(shape="domino",  c="#e5484d", dark="#a3201f", light="#ff8a8e", cape="#c92f2f"),   # red domino
    dict(shape="wing",    c="#3a86ff", dark="#1d4fb8", light="#8fbaff", cape="#2b63d6"),   # blue wing (bat)
    dict(shape="visor",   c="#9b5de5", dark="#6330ad", light="#c9a0f5", cape="#7c3fc4"),   # purple visor
    dict(shape="goggles", c="#12b886", dark="#0a7a58", light="#6fe3bf", cape="#0e9a70"),   # green goggles
    dict(shape="cateye",  c="#ec407a", dark="#a81b4f", light="#ff9fbf", cape="#c2185b"),   # rose cat-eye
]
T = THEMES[0]
SHAPES = {
    "domino": "M14 67C14 52 34 47 50 55C58 59 70 59 78 55C94 47 114 52 114 67C114 84 94 87 82 77C75 72 53 72 46 77C34 87 14 84 14 67Z",
    "wing": "M5 52L24 55C32 47 44 48 52 55C59 60 69 60 76 55C84 48 96 47 104 55L123 52C124 70 117 90 98 86C90 84 84 78 76 76C68 73 60 73 52 76C44 78 38 84 30 86C11 90 4 70 5 52Z",
    "visor": "M7 60C28 46 100 46 121 60L121 76C100 91 28 91 7 76Z",
    "cateye": "M7 73C9 58 26 50 46 55C56 58 72 58 82 55C102 50 119 58 121 73C113 68 107 68 102 71C106 85 92 89 80 80C72 75 56 75 48 80C36 89 22 85 26 71C21 68 15 68 7 73Z",
}

def mix(a, b, t):
    pa = [int(a[i:i+2], 16) for i in (1, 3, 5)]
    pb = [int(b[i:i+2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(x + (y - x) * t):02x}" for x, y in zip(pa, pb))

def defs():
    c, d, l, cp = T["c"], T["dark"], T["light"], T["cape"]
    return ('<defs>'
            f'<linearGradient id="mg" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{l}"/><stop offset=".42" stop-color="{c}"/><stop offset="1" stop-color="{d}"/></linearGradient>'
            f'<linearGradient id="cg" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{c}"/><stop offset="1" stop-color="{cp}"/></linearGradient>'
            '<linearGradient id="gold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff0a0"/><stop offset=".5" stop-color="#ffd34d"/><stop offset="1" stop-color="#e0a000"/></linearGradient>'
            '<radialGradient id="fur" cx=".5" cy=".28" r=".6"><stop offset="0" stop-color="#fff" stop-opacity=".22"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>'
            '<radialGradient id="chin" cx=".5" cy=".98" r=".55"><stop offset="0" stop-color="#b85a00" stop-opacity=".2"/><stop offset="1" stop-color="#b85a00" stop-opacity="0"/></radialGradient>'
            '</defs>')

def svg(body):
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">' + defs() +
            f'<g transform="translate(0 4) scale(4)">{body}</g></svg>')

def cape_back():
    cp, c = T["cape"], T["c"]
    dk = mix(cp, "#000000", .18)
    return (f'<path d="M30 90C12 88 1 102 4 124C10 113 19 108 31 109Z" fill="{dk}"/><path d="M30 90C20 92 12 100 10 112C16 106 22 103 31 103Z" fill="url(#cg)"/>'
            f'<path d="M98 90C116 88 127 102 124 124C118 113 109 108 97 109Z" fill="{dk}"/><path d="M98 90C108 92 116 100 118 112C112 106 106 103 97 103Z" fill="url(#cg)"/>'
            '<path d="M13 106C15 100 19 96 24 94M115 106C113 100 109 96 104 94" fill="none" stroke="#fff" stroke-opacity=".28" stroke-width="1.6" stroke-linecap="round"/>')

def collar():
    c, d = T["c"], T["dark"]
    return (f'<path d="M38 112Q64 126 90 112V120Q64 134 38 120Z" fill="url(#cg)" stroke="{d}" stroke-width="1.2" stroke-linejoin="round"/>'
            '<path d="M42 114.5Q64 127 86 114.5" fill="none" stroke="#fff" stroke-opacity=".35" stroke-width="1.3" stroke-linecap="round"/>'
            '<circle cx="64" cy="122.5" r="5.2" fill="url(#gold)" stroke="#c98f00" stroke-width="1.3"/>'
            '<path d="M64 119.5l1.1 2.2 2.4.3-1.8 1.7.5 2.4-2.2-1.2-2.2 1.2.5-2.4-1.8-1.7 2.4-.3z" fill="#fff6a8"/>')

def mask(hole=1.0, hole_fill="#fff7e0"):
    c, d, l = T["c"], T["dark"], T["light"]
    shape = T["shape"]
    shadow = ""
    if shape == "goggles":
        strap = mix(d, "#000000", .35)
        return (f'<path d="M3 60H125V74H3Z" fill="{strap}"/><path d="M3 62H125" stroke="#fff" stroke-opacity=".18" stroke-width="1.2"/>'
                f'<rect x="54" y="63" width="20" height="7" rx="3" fill="{d}"/>'
                f'<circle cx="41" cy="66.5" r="17.5" fill="url(#mg)" stroke="{d}" stroke-width="1.8"/><circle cx="87" cy="66.5" r="17.5" fill="url(#mg)" stroke="{d}" stroke-width="1.8"/>'
                f'<ellipse cx="41" cy="66.5" rx="{13.8*hole}" ry="{12.4*min(hole,1.05)}" fill="{hole_fill}"/><ellipse cx="87" cy="66.5" rx="{13.8*hole}" ry="{12.4*min(hole,1.05)}" fill="{hole_fill}"/>'
                '<path d="M28 59Q34 53 43 52M74 59Q80 53 89 52" fill="none" stroke="#fff" stroke-opacity=".55" stroke-width="2" stroke-linecap="round"/>')
    path = SHAPES[shape]
    return (f'<path d="{path}" transform="translate(0 2.2)" fill="#5a2a00" opacity=".16"/>'
            f'<path d="{path}" fill="url(#mg)" stroke="{d}" stroke-width="1.6" stroke-linejoin="round"/>'
            '<path d="M20 62C28 54 40 53 47 57M81 57C88 53 100 54 108 62" fill="none" stroke="#fff" stroke-opacity=".55" stroke-width="2.2" stroke-linecap="round"/>'
            f'<ellipse cx="41" cy="66.5" rx="{13.5*hole}" ry="{9.2*hole}" fill="{hole_fill}"/><ellipse cx="87" cy="66.5" rx="{13.5*hole}" ry="{9.2*hole}" fill="{hole_fill}"/>')

def blush(op=".35"):
    return f'<ellipse cx="27" cy="82" rx="8" ry="5" fill="#ff6f91" opacity="{op}"/><ellipse cx="101" cy="82" rx="8" ry="5" fill="#ff6f91" opacity="{op}"/>'

def sparkle(x, y, r, fill="#fff"):
    return f'<path d="M{x} {y-r}Q{x} {y} {x+r} {y}Q{x} {y} {x} {y+r}Q{x} {y} {x-r} {y}Q{x} {y} {x} {y-r}Z" fill="{fill}"/>'

def round_eye(cx, cy, r=5.6, shine=True, ry=None):
    ry = ry or r * 1.15
    s = f'<ellipse cx="{cx}" cy="{cy}" rx="{r}" ry="{ry}" fill="#1c1c22"/>'
    return s + (f'<circle cx="{cx-r*.35}" cy="{cy-ry*.4}" r="{max(1.4, r*.34)}" fill="#fff"/>' if shine else "")

def stroke(d, w=4, color=INK, extra=""):
    return f'<path d="{d}" fill="none" stroke="{color}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" {extra}/>'

def drop(x, y, s=1.0, fill="#7fd3ff", edge="#3fa6e0"):
    return (f'<path d="M{x} {y-6*s}c{2.6*s} {4.2*s} {4.4*s} {6.6*s} {4.4*s} {9*s}a{4.4*s} {4.4*s} 0 0 1-{8.8*s} 0c0-{2.4*s} {1.8*s}-{4.8*s} {4.4*s}-{9*s}z" fill="{fill}" stroke="{edge}" stroke-width="1.1"/>')

def head_base():
    # the cape behind, the Noto cat head, a soft fur highlight on the forehead and shade under the chin, then blush
    return (cape_back() + HEAD + '<ellipse cx="64" cy="44" rx="30" ry="14" fill="url(#fur)"/><ellipse cx="64" cy="100" rx="40" ry="22" fill="url(#chin)"/>' + blush())

EMOTIONS = ["smile", "grin", "smirk", "confident", "angry", "shocked", "sad", "scared", "loaf"]

def designs():
    D = {}

    # smile: closed happy eyes, a gentle smile, a gold star on the mask
    D["smile"] = svg(head_base() + mask() +
        stroke("M32 69Q41 57 50 69", 4.2) + stroke("M78 69Q87 57 96 69", 4.2) + NOSE +
        stroke("M46 88Q55 97 64 89Q73 97 82 88", 3.8) + collar() +
        f'<path d="M64 31l3.2 6.6 7.2 1-5.2 5.1 1.2 7.2L64 47.4l-6.4 3.5 1.2-7.2-5.2-5.1 7.2-1z" fill="url(#gold)" stroke="#e0a800" stroke-width="1.2" stroke-linejoin="round"/>' +
        sparkle(108, 38, 7) + sparkle(20, 40, 5))

    # grin: round bright eyes and the big toothy grin
    D["grin"] = svg(head_base() + mask() + round_eye(41, 67) + round_eye(87, 67) + NOSE + TEETH + collar() +
        sparkle(108, 36, 7) + sparkle(18, 44, 5) + sparkle(112, 62, 4))

    # smirk: half-closed eyes, a sideways smirk, one raised brow
    D["smirk"] = svg(head_base() + mask() +
        '<circle cx="42.5" cy="68.5" r="5.2" fill="#1c1c22"/><circle cx="88.5" cy="68.5" r="5.2" fill="#1c1c22"/>'
        f'<path d="M27.5 66.5A13.5 9.2 0 0 1 54.5 66.5Z" fill="{T['c']}"/><path d="M73.5 66.5A13.5 9.2 0 0 1 100.5 66.5Z" fill="{T['c']}"/>' +
        stroke("M28 66.5H55", 3) + stroke("M73 66.5H100", 3) + stroke("M28 52Q40 46 53 52", 3.2) + NOSE + stroke("M46 91Q58 97 70 91Q80 88 86 80", 4.2) + stroke("M86 80q3 0 4-3", 2.6) + collar() + sparkle(110, 56, 6))

    # confident: dark shades over the mask, a proud smile, a gold star
    D["confident"] = svg(head_base() + mask() +
        '<rect x="25" y="57" width="32" height="19" rx="9" fill="#15151b"/><rect x="71" y="57" width="32" height="19" rx="9" fill="#15151b"/>'
        '<path d="M57 63H71" stroke="#15151b" stroke-width="3.2" stroke-linecap="round"/>'
        '<path d="M31 62L38 71M36 60L46 72M77 62L84 71M82 60L92 72" stroke="#fff" stroke-opacity=".6" stroke-width="2" stroke-linecap="round"/>' +
        NOSE + stroke("M44 88Q64 105 84 88", 4.2) + stroke("M84 88q4-1 6-5", 2.6) + collar() +
        f'<path d="M64 24l3.2 6.6 7.2 1-5.2 5.1 1.2 7.2L64 40.4l-6.4 3.5 1.2-7.2-5.2-5.1 7.2-1z" fill="url(#gold)" stroke="#e0a800" stroke-width="1.2" stroke-linejoin="round"/>' + sparkle(108, 40, 6))

    # angry: slanted brows, a scowl with two small fangs, steam and an anger mark
    D["angry"] = svg(head_base() + mask() +
        round_eye(46, 69.5, 4.6, False) + round_eye(82, 69.5, 4.6, False) +
        f'<path d="M27 56L55 56L55 67Z" fill="{T['c']}"/><path d="M101 56L73 56L73 67Z" fill="{T['c']}"/>' +
        stroke("M25 54L56 65", 4.4) + stroke("M103 54L72 65", 4.4) + NOSE +
        stroke("M46 100Q64 84 82 100", 4.2) + '<path d="M54.5 93.5l3 6 3-4.6z M73.5 93.5l-3 6-3-4.6z" fill="#fff" stroke="#2b2b33" stroke-width="1.1" stroke-linejoin="round"/>' + collar() +
        '<g fill="none" stroke="#ff3b3b" stroke-width="3.4" stroke-linecap="round"><path d="M92 17q6 0 6 6M108 17q-6 0-6 6M92 33q6 0 6-6M108 33q-6 0-6-6"/></g>')

    # shocked: huge eyes with tiny pupils, an open mouth, bristling lines
    D["shocked"] = svg(head_base() + mask(1.12) +
        '<circle cx="41" cy="66.5" r="2.9" fill="#1c1c22"/><circle cx="87" cy="66.5" r="2.9" fill="#1c1c22"/>' + NOSE +
        '<ellipse cx="64" cy="96" rx="8.5" ry="11" fill="#3a1f24"/><ellipse cx="64" cy="102" rx="5.2" ry="4.2" fill="#ef7f9d"/>' + collar() +
        stroke("M18 30L8 22M112 30L122 22M64 20V8M30 20L24 8M98 20L104 8", 3.4, "#ffd34d") +
        f'<path d="M69 22 54 42h9l-4 14 17-24h-9z" fill="url(#gold)" stroke="#e0a800" stroke-width="1.2" stroke-linejoin="round" transform="translate(0 6) scale(.85) translate(10 -2)"/>')

    # sad: shiny worried eyes, tilted brows, a small frown and tears
    D["sad"] = svg(head_base() + mask() +
        round_eye(41, 68, 6.4, True, 7) + round_eye(87, 68, 6.4, True, 7) +
        '<circle cx="45" cy="71.5" r="1.7" fill="#fff" opacity=".8"/><circle cx="91" cy="71.5" r="1.7" fill="#fff" opacity=".8"/>' +
        stroke("M27 58L52 51", 4) + stroke("M101 58L76 51", 4) + NOSE + stroke("M52 99Q64 90 76 99", 3.8) + collar() +
        '<path d="M32 76Q28 90 31 100M96 76Q100 90 97 100" fill="none" stroke="#7fd3ff" stroke-width="5" stroke-linecap="round" opacity=".85"/>' +
        drop(31, 107, .9) + drop(97, 107, .9) + drop(48, 14, .8))

    # scared: tiny pupils in wide eyes, a wobbly mouth, sweat drops and shiver lines
    D["scared"] = svg(head_base() + mask(1.1) +
        '<circle cx="41" cy="67" r="2.3" fill="#1c1c22"/><circle cx="87" cy="67" r="2.3" fill="#1c1c22"/>' +
        stroke("M27 56L52 51", 3.6) + stroke("M101 56L76 51", 3.6) + NOSE +
        stroke("M46 96l6 -5 6 5 6 -5 6 5 6 -5 6 5", 3.4) + collar() +
        drop(22, 42, 1) + drop(106, 36, .9) + drop(100, 54, .7) +
        stroke("M8 70l-5 3 5 3-5 3M120 70l5 3-5 3 5 3", 3, "#8cc4ff"))

    # loaf: the hero as a bread loaf, paws tucked, the cape hanging down both sides and a collar under the chin
    LOAF_HEAD = f'<g transform="translate(17 -2) scale(.74)">{HEAD}{blush()}{mask()}' + stroke("M32 69Q41 57 50 69", 4.6) + stroke("M78 69Q87 57 96 69", 4.6) + NOSE + stroke("M50 89Q57 96 64 90Q71 96 78 89", 4.2) + '</g>'
    D["loaf"] = svg(
        '<path d="M112 114Q128 110 124 90" fill="none" stroke="#ffc022" stroke-width="7" stroke-linecap="round"/><path d="M124 90q-1-5-4-6" fill="none" stroke="#ff9b31" stroke-width="7" stroke-linecap="round"/>'
        '<path d="M8 104C8 80 32 64 64 64C96 64 120 80 120 104L120 112C120 120 112 124 102 124H26C16 124 8 120 8 112Z" fill="#ffc022"/>'
        '<path d="M28 74Q34 84 32 94M100 74Q94 84 96 94M64 66V78" fill="none" stroke="#ff9b31" stroke-opacity=".6" stroke-width="3.4" stroke-linecap="round"/>' +
        LOAF_HEAD +
        f'<path d="M12 94Q30 92 38 108L30 124H20C10 118 8 106 12 94Z" fill="url(#cg)"/><path d="M12 94Q24 94 30 104Q26 108 24 118Q14 112 12 94Z" fill="{mix(T['cape'], '#000000', .15)}"/>'
        f'<path d="M116 94Q98 92 90 108L98 124H108C118 118 120 106 116 94Z" fill="url(#cg)"/><path d="M116 94Q104 94 98 104Q102 108 104 118Q114 112 116 94Z" fill="{mix(T['cape'], '#000000', .15)}"/>'
        f'<path d="M44 82Q64 96 84 82V90Q64 104 44 90Z" fill="url(#cg)" stroke="{T['dark']}" stroke-width="1.2" stroke-linejoin="round"/>'
        f'<circle cx="64" cy="94" r="4.6" fill="url(#gold)" stroke="#e0a800" stroke-width="1.3"/>'
        '<ellipse cx="50" cy="119" rx="10" ry="5" fill="#ffc022" stroke="#ff9b31" stroke-width="1.2"/><ellipse cx="78" cy="119" rx="10" ry="5" fill="#ffc022" stroke="#ff9b31" stroke-width="1.2"/>' + sparkle(112, 46, 5))

    return D

# locked: only the outline of the hero, with a question mark
_hl = (HEAD.replace('style="fill:#ffc022"', 'style="fill:#101014;stroke:#3df5d0;stroke-opacity:.85;stroke-width:2.4;stroke-linejoin:round"')
               .replace("#ff7043", "#101014").replace("#ffd1d1", "#101014"))
LOCKED = svg(_hl +
    f'<path d="{SHAPES["domino"]}" fill="#3df5d0" fill-opacity=".14" stroke="#3df5d0" stroke-opacity=".6" stroke-width="1.6" stroke-dasharray="3 3"/>'
    '<text x="64" y="76" text-anchor="middle" font-family="Arial Rounded MT Bold, Arial, sans-serif" font-weight="800" font-size="30" fill="#3df5d0" fill-opacity=".9">?</text>')


for old in HERE.glob("hero-*.svg"):
    old.unlink()
for v, theme in enumerate(THEMES):
    T = theme
    for name, body in designs().items():
        (HERE / f"hero-{name}-{v}.svg").write_text(body)
(HERE / "hero-locked.svg").write_text(LOCKED)

# ---------------------------------------------------------------------------------------------------------------------------------
# Festive looks (2026): 5 = claus, 6 = doom, 7 = santa. Same file names as the five above (hero-<emotion>-<look>.svg), nine emotions each.
#   5 claus (season)        green hood and cloak with white fur, riveted iron faceplate with teal-ringed lit eye slits, floppy red Santa
#                           peak with a white pom, red collar with a gold bell
#   6 doom (Doomsday Week)  iron faceplate, green hood and cloak, glowing teal eye slits, no Santa parts, no red, iron-grey clasp
#   7 santa (Christmas Week) the red hero cat (look 0) plus a red Santa hat with a white band and pom, cape kept
# In looks 5 and 6 the eyes are lit slits, so the mood is carried by the slit shape, the brows, the mouth and the extras.
# ---------------------------------------------------------------------------------------------------------------------------------
import math
FEST_LOOKS = 3
TEAL = "#3DF5D0"
GREEN, GREEN_D, GREEN_L = "#16a06c", "#0b5e41", "#2fc88e"
IRON_EDGE, IRON_INK, IRON_GREY = "#4b515c", "#23262d", "#B7BDC8"
SANTA_RED, SANTA_RED_D = "#e5484d", "#a3201f"
FUR_WHITE, FUR_EDGE = "#ffffff", "#d9d4c8"
PLATE = "M9 58C28 45 100 45 119 58L120 76C110 94 92 92 80 81C72 75 56 75 48 81C36 92 18 94 8 76Z"

def fdefs(kind):
    lining = "#7a1616" if kind == "claus" else "#06261a"
    return ('<defs>'
            '<linearGradient id="mt" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#e3e7ee"/><stop offset=".45" stop-color="#a9b0bd"/><stop offset="1" stop-color="#6b7280"/></linearGradient>'
            f'<linearGradient id="hg" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{GREEN_L if kind == "claus" else GREEN}"/><stop offset="1" stop-color="{GREEN_D}"/></linearGradient>'
            '<linearGradient id="gold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff0a0"/><stop offset=".5" stop-color="#ffd34d"/><stop offset="1" stop-color="#e0a000"/></linearGradient>'
            f'<radialGradient id="gl"><stop offset="0" stop-color="{TEAL}" stop-opacity="{".9" if kind == "doom" else ".6"}"/><stop offset="1" stop-color="{TEAL}" stop-opacity="0"/></radialGradient>'
            '<radialGradient id="fur" cx=".5" cy=".28" r=".6"><stop offset="0" stop-color="#fff" stop-opacity=".22"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>'
            '<radialGradient id="chin" cx=".5" cy=".98" r=".55"><stop offset="0" stop-color="#b85a00" stop-opacity=".2"/><stop offset="1" stop-color="#b85a00" stop-opacity="0"/></radialGradient>'
            f'<linearGradient id="lining" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{lining}"/><stop offset="1" stop-color="{lining}"/></linearGradient>'
            '</defs>')

def fsvg(kind, body):
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">' + fdefs(kind) +
            f'<g transform="translate(0 4) scale(4)">{body}</g></svg>')

def fur_tufts(pts, r=4.2):
    return "".join(f'<circle cx="{x}" cy="{y}" r="{r}" fill="{FUR_WHITE}" stroke="{FUR_EDGE}" stroke-width="1.2"/>' for x, y in pts)

def hood_back(kind):
    """The green cloak behind the head: two cloak wings, the hood, and (claus) the white fur trim plus the floppy red peak."""
    lining = "#7a1616" if kind == "claus" else "#06261a"
    s = (f'<path d="M26 92C6 92-2 112 2 128L40 126Z" fill="{lining}"/><path d="M26 92C10 96 6 112 8 124L34 122Z" fill="url(#hg)"/>'
         f'<path d="M102 92C122 92 130 112 126 128L88 126Z" fill="{lining}"/><path d="M102 92C118 96 122 112 120 124L94 122Z" fill="url(#hg)"/>')
    if kind == "claus":
        s += fur_tufts([(5, 120), (10, 127), (123, 120), (118, 127)], 3.6)
        hood_top = 12
    else:
        hood_top = 8
    s += (f'<path d="M64 {hood_top}C28 {hood_top} 4 40 4 74C4 108 28 126 64 126C100 126 124 108 124 74C124 40 100 {hood_top} 64 {hood_top}Z" fill="url(#hg)" stroke="{GREEN_D}" stroke-width="2"/>')
    if kind == "claus":
        # the white fur trim around the face opening
        s += (f'<ellipse cx="64" cy="72" rx="53" ry="51" fill="{GREEN_D}" opacity=".5"/><ellipse cx="64" cy="72" rx="54" ry="52" fill="none" stroke="#f6f2ea" stroke-width="6"/>'
              '<path d="M14 60C14 40 32 24 52 20M114 60C114 40 96 24 76 20" stroke="#fff" stroke-width="2" fill="none" stroke-linecap="round" opacity=".7"/>')
    else:
        s += (f'<path d="M64 20C36 20 14 44 14 74C14 104 34 118 64 118C94 118 114 104 114 74C114 44 92 20 64 20Z" fill="{GREEN_D}" opacity=".55"/>'
              '<path d="M18 58C20 40 34 26 50 20M110 58C108 40 94 26 78 20" stroke="#5fe0ae" stroke-width="2" fill="none" stroke-linecap="round" opacity=".45"/>')
    return s

def santa_peak():
    """Floppy red Santa peak with a white pom: a band of white fur across the hood top, the red cone flopping over the right side (behind the ears)."""
    return (f'<path d="M58 14C84 0 116 10 124 36C128 44 122 54 117 52C112 50 112 46 110 42C106 36 98 30 86 28C74 26 64 26 56 28Z" fill="{SANTA_RED}" stroke="{SANTA_RED_D}" stroke-width="1.8" stroke-linejoin="round"/>'
            '<path d="M70 10C84 6 98 8 108 16" stroke="#fff" stroke-opacity=".4" stroke-width="3" fill="none" stroke-linecap="round"/>'
            f'<path d="M46 22C58 14 84 14 98 24C102 28 98 34 92 33C78 28 60 28 50 33C44 34 41 26 46 22Z" fill="{FUR_WHITE}" stroke="{FUR_EDGE}" stroke-width="1.4" stroke-linejoin="round"/>')

def santa_pom():
    return f'<circle cx="117" cy="50" r="8.5" fill="{FUR_WHITE}" stroke="{FUR_EDGE}" stroke-width="1.6"/>'

def iron_mask(kind, hole=1.0):
    """Riveted iron faceplate. The eyes are dark cut-outs; the lit slit is drawn by slits()."""
    s = (f'<path d="{PLATE}" transform="translate(0 2.2)" fill="#000" opacity=".25"/>'
         f'<path d="{PLATE}" fill="url(#mt)" stroke="{IRON_EDGE}" stroke-width="1.8" stroke-linejoin="round"/>'
         '<path d="M22 55C34 50 46 51 54 55M74 55C82 51 94 50 106 55" stroke="#fff" stroke-opacity=".7" stroke-width="2" fill="none" stroke-linecap="round"/>'
         f'<path d="M64 49V62" stroke="{IRON_EDGE}" stroke-width="2" stroke-linecap="round"/>')
    for cx in (41, 87):
        s += f'<ellipse cx="{cx}" cy="67" rx="{14*hole}" ry="{9.6*hole}" fill="#07100e"/>'
        s += f'<ellipse cx="{cx}" cy="67" rx="{20*hole}" ry="{14*hole}" fill="url(#gl)"/>'
        s += f'<ellipse cx="{cx}" cy="67" rx="{14*hole}" ry="{9.6*hole}" fill="none" stroke="{TEAL if kind == "claus" else IRON_EDGE}" stroke-width="2.2"/>'
    for x, y in ((14, 64), (114, 64), (22, 78), (106, 78)):
        s += f'<circle cx="{x}" cy="{y}" r="2.2" fill="#e8ebf0" stroke="{IRON_EDGE}" stroke-width=".8"/>'
    return s

# lit eye slits, drawn for the left eye (centre 41,67) and mirrored for the right one
SLITS = {
    "calm":   '<path d="M28 67Q41 58 54 67Q41 75 28 67Z" fill="{c}"/>',
    "smile":  '<path d="M30 71Q41 57 52 71" fill="none" stroke="{c}" stroke-width="5" stroke-linecap="round"/>',
    "grin":   '<path d="M27.5 66Q41 55 54.5 66Q41 78 27.5 66Z" fill="{c}"/><circle cx="41" cy="66.5" r="3" fill="#07100e"/>',
    "smirk":  '<path d="M28 64.5H54Q41 76 28 64.5Z" fill="{c}"/>',
    "confident": '<path d="M27 64H55L53 71H29Z" fill="{c}"/><path d="M31 66H44" stroke="#fff" stroke-opacity=".8" stroke-width="1.6" stroke-linecap="round"/>',
    "angry":  '<path d="M28 60L54 68Q47 77 36 74Q28 71 28 60Z" fill="{c}"/>',
    "shocked": '<circle cx="41" cy="67" r="9.6" fill="{c}"/><circle cx="41" cy="67" r="3.2" fill="#07100e"/>',
    "sad":    '<path d="M28 73Q40 67 54 61Q52 74 40 76Q31 77 28 73Z" fill="{c}"/><circle cx="43" cy="70.5" r="1.8" fill="#fff" opacity=".9"/>',
    "scared": '<ellipse cx="41" cy="67" rx="2.8" ry="9.2" fill="{c}"/>',
    "sleep":  '<path d="M30 64Q41 74 52 64" fill="none" stroke="{c}" stroke-width="5" stroke-linecap="round"/>',
}

def slits(mood, kind, mirror_mood=None):
    c = TEAL
    left = SLITS[mood].format(c=c)
    right = SLITS[mirror_mood or mood].format(c=c)
    # a white-hot core makes the slit read as a light, not as paint
    core = lambda sl: sl.replace(c, "#e9fffb") .replace('stroke-width="5"', 'stroke-width="1.8"')
    s = left + f'<g transform="translate(128 0) scale(-1 1)">{right}</g>'
    if mood in ("smile", "sleep"):
        s += core(left) + f'<g transform="translate(128 0) scale(-1 1)">{core(right)}</g>'
    return s

def f_brow(d, w=4.2):
    return stroke(d, w, IRON_INK)

def f_collar(kind):
    if kind == "claus":
        return (f'<path d="M36 112Q64 126 92 112V121Q64 135 36 121Z" fill="{SANTA_RED}" stroke="{SANTA_RED_D}" stroke-width="1.2" stroke-linejoin="round"/>'
                '<path d="M40 114Q64 127 88 114" stroke="#fff" stroke-opacity=".4" stroke-width="1.3" fill="none" stroke-linecap="round"/>'
                '<circle cx="64" cy="123" r="5.8" fill="url(#gold)" stroke="#c98f00" stroke-width="1.3"/>'
                '<path d="M58.6 122.6h10.8" stroke="#c98f00" stroke-width="1.2"/><path d="M64 122.6v2.6" stroke="#c98f00" stroke-width="1.2"/><circle cx="64" cy="126.4" r="1.2" fill="#c98f00"/>'
                '<path d="M61.4 119.6Q63 118.4 64.8 118.8" stroke="#fff6a8" stroke-width="1.2" fill="none" stroke-linecap="round"/>')
    return (f'<path d="M36 112Q64 126 92 112V121Q64 135 36 121Z" fill="#0f7a4f" stroke="{GREEN_D}" stroke-width="1.2" stroke-linejoin="round"/>'
            f'<path d="M40 114Q64 127 88 114" stroke="{IRON_GREY}" stroke-opacity=".5" stroke-width="1.3" fill="none" stroke-linecap="round"/>'
            f'<circle cx="64" cy="123" r="5.8" fill="{IRON_GREY}" stroke="{IRON_EDGE}" stroke-width="1.4"/><circle cx="64" cy="123" r="2.4" fill="{TEAL}"/>')

def f_star(y):
    return f'<path d="M64 {y}l3.2 6.6 7.2 1-5.2 5.1 1.2 7.2L64 {y+16.4}l-6.4 3.5 1.2-7.2-5.2-5.1 7.2-1z" fill="url(#gold)" stroke="#e0a800" stroke-width="1.2" stroke-linejoin="round"/>'

def f_designs(kind):
    """The nine emotions for look 5 (claus) or 6 (doom)."""
    doom = kind == "doom"
    mark = TEAL if doom else "#ff3b3b"          # anger marks: teal for doom (no red there)
    spark = TEAL if doom else "#fff"
    def S(body, hole=1.0, extras="", blushing=None):
        b = hood_back(kind) + (santa_peak() if kind == "claus" else "") + HEAD + (santa_pom() if kind == "claus" else "")
        b += '<ellipse cx="64" cy="44" rx="30" ry="14" fill="url(#fur)"/><ellipse cx="64" cy="100" rx="40" ry="22" fill="url(#chin)"/>'
        if blushing: b += blush(blushing)
        return fsvg(kind, b + iron_mask(kind, hole) + body + f_collar(kind) + extras)
    D = {}
    D["smile"] = S(slits("smile", kind) + NOSE + stroke("M46 88Q55 97 64 89Q73 97 82 88", 3.8),
                   extras=sparkle(108, 38, 7, spark) + sparkle(20, 40, 5, spark), blushing=".3" if not doom else None)
    D["grin"] = S(slits("grin", kind) + NOSE + TEETH, extras=sparkle(108, 36, 7, spark) + sparkle(18, 44, 5, spark) + sparkle(112, 62, 4, spark))
    D["smirk"] = S(slits("smirk", kind) + f_brow("M26 50Q40 43 54 50", 3.6) + NOSE + stroke("M46 91Q58 97 70 91Q80 88 86 80", 4.2) + stroke("M86 80q3 0 4-3", 2.6) + f_brow("M74 52H102", 3.6),
                   extras=sparkle(110, 56, 6, spark))
    D["confident"] = S(slits("confident", kind) + NOSE + stroke("M44 88Q64 105 84 88", 4.2) + stroke("M84 88q4-1 6-5", 2.6), extras=f_star(24) + sparkle(108, 40, 6, spark) + sparkle(20, 44, 4, spark))
    D["angry"] = S(slits("angry", kind) + f_brow("M24 51L56 61", 4.8) + f_brow("M104 51L72 61", 4.8) + NOSE + stroke("M46 100Q64 84 82 100", 4.2) +
                   '<path d="M54.5 93.5l3 6 3-4.6z M73.5 93.5l-3 6-3-4.6z" fill="#fff" stroke="#2b2b33" stroke-width="1.1" stroke-linejoin="round"/>',
                   extras=f'<g fill="none" stroke="{mark}" stroke-width="3.6" stroke-linecap="round"><path d="M92 17q6 0 6 6M108 17q-6 0-6 6M92 33q6 0 6-6M108 33q-6 0-6-6"/></g>')
    D["shocked"] = S(slits("shocked", kind) + NOSE + '<ellipse cx="64" cy="96" rx="8.5" ry="11" fill="#3a1f24"/><ellipse cx="64" cy="102" rx="5.2" ry="4.2" fill="#ef7f9d"/>', hole=1.12,
                     extras=stroke("M18 30L8 22M112 30L122 22M64 20V8M30 20L24 8M98 20L104 8", 3.4, TEAL if doom else GOLD) +
                            f'<path d="M69 22 54 42h9l-4 14 17-24h-9z" fill="{TEAL if doom else "url(#gold)"}" stroke="{"#16b895" if doom else "#e0a800"}" stroke-width="1.2" stroke-linejoin="round" transform="translate(0 6) scale(.85) translate(10 -2)"/>')
    D["sad"] = S(slits("sad", kind) + f_brow("M26 56L52 47", 4) + f_brow("M102 56L76 47", 4) + NOSE + stroke("M52 99Q64 90 76 99", 3.8) +
                 '<path d="M32 77Q28 90 31 100M96 77Q100 90 97 100" fill="none" stroke="#7fd3ff" stroke-width="5" stroke-linecap="round" opacity=".85"/>' + drop(31, 107, .9) + drop(97, 107, .9),
                 extras=drop(48, 14, .8))
    D["scared"] = S(slits("scared", kind) + f_brow("M27 54L52 47", 3.8) + f_brow("M101 54L76 47", 3.8) + NOSE + stroke("M46 96l6 -5 6 5 6 -5 6 5 6 -5 6 5", 3.4), hole=1.1,
                    extras=drop(22, 42, 1) + drop(106, 36, .9) + drop(100, 54, .7) + stroke("M8 70l-5 3 5 3-5 3M120 70l5 3-5 3 5 3", 3, "#8cc4ff"))
    # loaf: the cat as a bread loaf under the hood, cloak wings hanging down both sides
    head = (f'<g transform="translate(17 -2) scale(.74)">{hood_back(kind).split("</g>")[0] if False else ""}' )
    hb = hood_back(kind) if kind == "doom" else hood_back(kind) + santa_peak()
    LH = (f'<g transform="translate(17 -2) scale(.74)">{hb}{HEAD}{santa_pom() if not doom else ""}' + (blush(".3") if not doom else "") + iron_mask(kind) + slits("sleep", kind) + NOSE +
          stroke("M50 89Q57 96 64 90Q71 96 78 89", 4.2) + '</g>')
    wing_d = mix(GREEN_D, "#000000", .1)
    D["loaf"] = fsvg(kind,
        '<path d="M112 114Q128 110 124 90" fill="none" stroke="#ffc022" stroke-width="7" stroke-linecap="round"/><path d="M124 90q-1-5-4-6" fill="none" stroke="#ff9b31" stroke-width="7" stroke-linecap="round"/>'
        '<path d="M8 104C8 80 32 64 64 64C96 64 120 80 120 104L120 112C120 120 112 124 102 124H26C16 124 8 120 8 112Z" fill="#ffc022"/>'
        '<path d="M28 74Q34 84 32 94M100 74Q94 84 96 94M64 66V78" fill="none" stroke="#ff9b31" stroke-opacity=".6" stroke-width="3.4" stroke-linecap="round"/>' +
        LH +
        f'<path d="M12 94Q30 92 38 108L30 124H20C10 118 8 106 12 94Z" fill="url(#hg)"/><path d="M12 94Q24 94 30 104Q26 108 24 118Q14 112 12 94Z" fill="{wing_d}"/>'
        f'<path d="M116 94Q98 92 90 108L98 124H108C118 118 120 106 116 94Z" fill="url(#hg)"/><path d="M116 94Q104 94 98 104Q102 108 104 118Q114 112 116 94Z" fill="{wing_d}"/>' +
        (f'<path d="M44 82Q64 96 84 82V90Q64 104 44 90Z" fill="{SANTA_RED}" stroke="{SANTA_RED_D}" stroke-width="1.2" stroke-linejoin="round"/><circle cx="64" cy="94" r="4.8" fill="url(#gold)" stroke="#c98f00" stroke-width="1.3"/>' if not doom else
         f'<path d="M44 82Q64 96 84 82V90Q64 104 44 90Z" fill="#0f7a4f" stroke="{GREEN_D}" stroke-width="1.2" stroke-linejoin="round"/><circle cx="64" cy="94" r="4.8" fill="{IRON_GREY}" stroke="{IRON_EDGE}" stroke-width="1.3"/><circle cx="64" cy="94" r="2" fill="{TEAL}"/>') +
        '<ellipse cx="50" cy="119" rx="10" ry="5" fill="#ffc022" stroke="#ff9b31" stroke-width="1.2"/><ellipse cx="78" cy="119" rx="10" ry="5" fill="#ffc022" stroke="#ff9b31" stroke-width="1.2"/>' + sparkle(112, 46, 5, spark))
    return D

# santa look: the red hero cat (look 0) with a red Santa hat (white band and pom); the cape stays
SANTA_HAT = ('<path d="M24 40C26 12 52 -2 82 2C106 6 120 24 118 46C116 52 108 52 106 46C104 32 98 24 86 22C62 18 40 28 38 42Z" fill="#e5484d" stroke="#a3201f" stroke-width="2" stroke-linejoin="round"/>'
             '<path d="M42 24C54 12 70 8 84 10" stroke="#fff" stroke-opacity=".4" stroke-width="3" fill="none" stroke-linecap="round"/>'
             '<path d="M22 36C24 28 32 26 40 30C58 38 84 38 104 30C110 28 114 32 112 38C110 44 100 48 64 48C34 48 22 44 22 36Z" fill="#fff" stroke="#d9d4c8" stroke-width="2" stroke-linejoin="round"/>'
             '<circle cx="119" cy="52" r="9" fill="#fff" stroke="#d9d4c8" stroke-width="2"/>')

def santa_designs():
    global T, head_base
    T = THEMES[0]
    orig = head_base
    head_base = lambda: orig() + SANTA_HAT
    try:
        D = designs()
    finally:
        head_base = orig
    # the hat sits where the gold star was; drop the stars
    D = {k: re.sub(r'<path d="M64 (?:31|24)l3\.2 6\.6[^>]*/>', "", v) for k, v in D.items()}
    # the loaf wears the hat too (on its scaled head, before the cape wings)
    mark = '<path d="M12 94Q30 92 38 108'
    D["loaf"] = D["loaf"].replace(mark, f'<g transform="translate(17 -2) scale(.74)">{SANTA_HAT}</g>' + mark, 1)
    return D

for name, body in f_designs("claus").items():
    (HERE / f"hero-{name}-5.svg").write_text(body)
for name, body in f_designs("doom").items():
    (HERE / f"hero-{name}-6.svg").write_text(body)
for name, body in santa_designs().items():
    (HERE / f"hero-{name}-7.svg").write_text(body)
print("wrote", (len(THEMES) + FEST_LOOKS) * len(EMOTIONS) + 1, "svgs")

#!/usr/bin/env python3
"""Weather reaction cats for Purrcast: Noto cat emoji + accessories drawn here, in four looks.

Faces are the untouched Google Noto Emoji (Apache-2.0, via svgmoji 3.2.0, kept as plain SVG in noto/):
  cat 1F408, black cat 1F408 200D 2B1B, paw prints 1F43E, yarn 1F9F6 and the faces plain/smile/grin/smirk/kiss/love/pout/cry/weary.
Everything else (hoods, mask, hats, scarves, clouds, umbrella ...) is drawn in this file.

Looks (the file suffix):  n = normal   s = season + afterglow (Doom Claus: hood, iron mask, Santa peak, red collar with bell)
                          d = Doomsday Week (iron mask + green hood, teal and iron ONLY: no red, no Santa, no snow)
                          x = Christmas Week (red Santa hat and scarf)
Output: svg/rx-<state>-<look>.svg and png/256/rx-<state>-<look>.png (square, transparent, palette-quantised), the Purrcast
drawables are cat_rx_<state>_<look>.png (see export.py). Run: python3 build.py   (needs node + playwright, and Pillow)"""
import re, math, pathlib, shutil, subprocess, tempfile, colorsys
from PIL import Image
HERE = pathlib.Path(__file__).parent
NOTO = HERE / "noto"

TEAL="#3DF5D0"
IRON="#B7BDC8"
IRON_D="#5f6672"
GREEN="#2f6b3d"
GREEN_D="#1d4429"
def cloud(x,y,s=1,fill="#cfd8dc"):
    return (f'<g transform="translate({x} {y}) scale({s})" fill="{fill}"><circle cx="20" cy="22" r="14"/><circle cx="40" cy="14" r="18"/>'
            f'<circle cx="62" cy="22" r="13"/><rect x="8" y="22" width="66" height="14" rx="7"/></g>')
def drop(x,y,s=1,fill="#29b6f6"): return f'<path transform="translate({x} {y}) scale({s})" d="M0 -9C4 -3 7 1 7 5A7 7 0 0 1 -7 5C-7 1 -4 -3 0 -9Z" fill="{fill}"/>'
def sparkle(x,y,s=1,fill=TEAL): return f'<path transform="translate({x} {y}) scale({s})" d="M0 -9C1 -3 3 -1 9 0C3 1 1 3 0 9C-1 3 -3 1 -9 0C-3 -1 -1 -3 0 -9Z" fill="{fill}"/>'
def sun(x,y,r=13,fill="#ffc400"):
    rays="".join(f'<line x1="0" y1="{-r-4}" x2="0" y2="{-r-10}" transform="rotate({a})"/>' for a in range(0,360,45))
    return f'<g transform="translate({x} {y})"><circle r="{r}" fill="{fill}"/><g stroke="{fill}" stroke-width="4" stroke-linecap="round">{rays}</g></g>'
def moon(x,y): return f'<path transform="translate({x} {y})" d="M0 0A18 18 0 1 0 18 26A15 15 0 0 1 0 0Z" fill="#ffd34d"/>'
def streaks(pts,col="#6ec6ff",w=3.2,dx=-7,dy=16):
    return "".join(f'<path d="M{x} {y}l{dx} {dy}" stroke="{col}" stroke-width="{w}" stroke-linecap="round"/>' for x,y in pts)
def rainbow_shades(y=67):
    lens=lambda x:(f'<rect x="{x}" y="{y-12}" width="44" height="26" rx="10" fill="#ff5fa2"/><path d="M{x} {y+1}H{x+44}V{y+4}A10 10 0 0 1 {x+34} {y+14}H{x+10}A10 10 0 0 1 {x} {y+4}Z" fill="#4dd0ff"/>')
    return f'<g>{lens(18)}{lens(66)}<rect x="58" y="{y-4}" width="12" height="5" fill="#101010"/></g>'
def fan():
    return ('<g transform="translate(112 102)"><circle r="14" fill="#10161a" stroke="#3DF5D0" stroke-width="2.5"/><g fill="#3DF5D0">'
            '<ellipse cx="0" cy="-7" rx="3.5" ry="6"/><ellipse cx="6" cy="4" rx="3.5" ry="6" transform="rotate(120 6 4)"/><ellipse cx="-6" cy="4" rx="3.5" ry="6" transform="rotate(-120 -6 4)"/></g></g>')
def heat():
    p='stroke="#ffb74d" stroke-width="3.4" fill="none" stroke-linecap="round"'
    return f'<path d="M40 -4q-6 -8 0 -14t0 -14" {p}/><path d="M64 -8q-6 -8 0 -14t0 -14" {p}/><path d="M88 -4q-6 -8 0 -14t0 -14" {p}/>'
def beanie():
    return ('<path d="M22 44C20 4 108 4 106 44Z" fill="#4aa3ff" stroke="#2a73c4" stroke-width="2" stroke-linejoin="round"/>'
            '<rect x="16" y="36" width="96" height="16" rx="8" fill="#9ccfff" stroke="#2a73c4" stroke-width="2"/><circle cx="64" cy="8" r="9" fill="#fff" stroke="#cfd8dc" stroke-width="2"/>')
def scarf(tail=True):
    t='<path d="M84 108Q100 112 96 136L84 134Q88 120 78 114Z" fill="#4aa3ff" stroke="#2a73c4" stroke-width="2" stroke-linejoin="round"/>' if tail else ''
    return ('<path d="M22 100Q64 122 106 100L110 116Q64 140 18 116Z" fill="#4aa3ff" stroke="#2a73c4" stroke-width="2" stroke-linejoin="round"/>'
            '<path d="M40 112L43 124M56 117L58 129M72 117L74 129M88 112L90 124" stroke="#9ccfff" stroke-width="3" stroke-linecap="round"/>'+t)
def puff(x,y): return f'<g fill="#e8f4ff" stroke="#b9d4ea" stroke-width="1.5"><circle cx="{x}" cy="{y}" r="6"/><circle cx="{x+8}" cy="{y-5}" r="8"/><circle cx="{x+18}" cy="{y+1}" r="6"/></g>'
def mask():
    return ('<path d="M26 82Q64 74 102 82L98 112Q64 124 30 112Z" fill="#e9f2f6" stroke="#9db2bd" stroke-width="2" stroke-linejoin="round"/>'
            '<path d="M32 92Q64 86 96 92M32 101Q64 95 96 101" stroke="#b8cad3" stroke-width="2" fill="none"/>'
            '<path d="M26 84Q10 80 8 70M102 84Q118 80 120 70" stroke="#9db2bd" stroke-width="2.4" fill="none" stroke-linecap="round"/>')
def cap():
    star=lambda x,y:f'<path transform="translate({x} {y})" d="M0 -5L1.5 -1.5L5 -1.5L2.3 .8L3.2 4.5L0 2.4L-3.2 4.5L-2.3 .8L-5 -1.5L-1.5 -1.5Z" fill="#ffd34d"/>'
    return ('<path d="M20 44C20 6 76 -4 108 30C116 40 120 50 120 58L90 54Z" fill="#3f51b5" stroke="#283593" stroke-width="2" stroke-linejoin="round"/>'
            '<path d="M18 46L96 58" stroke="#e8eaf6" stroke-width="9" stroke-linecap="round"/><circle cx="118" cy="62" r="8" fill="#ffd34d" stroke="#e0a400" stroke-width="1.5"/>'+star(50,24)+star(78,22)+star(66,38))
def zzz(x=104,y=22): return f'<g fill="{TEAL}" font-family="Roboto Condensed, Arial Narrow, sans-serif" font-weight="800"><text x="{x}" y="{y}" font-size="22">Z</text><text x="{x+12}" y="{y-14}" font-size="15">z</text></g>'
def bolt(x,y,s=1,fill="#ffd34d",st="#e0a400"): return f'<path transform="translate({x} {y}) scale({s})" d="M12 0L-8 26H3L-3 48L19 19H8Z" fill="{fill}" stroke="{st}" stroke-width="1.8" stroke-linejoin="round"/>'
def umbrella(c1=TEAL,c2="#17b596"):
    return (f'<g><path d="M98 22V118" stroke="#9aa0a6" stroke-width="4" stroke-linecap="round"/><path d="M98 118q0 9 -9 9q-5 0 -6 -5" stroke="#9aa0a6" stroke-width="4" fill="none" stroke-linecap="round"/>'
            f'<path d="M30 28C34 -8 94 -14 128 28Q112 20 98 28Q82 20 64 28Q46 20 30 28Z" fill="{c1}" stroke="{c2}" stroke-width="2" stroke-linejoin="round"/></g>')
def wind():
    p='stroke="#d6ecff" stroke-width="5" fill="none" stroke-linecap="round"'
    return (f'<path d="M-18 40H20a9 9 0 1 0 -9 -9" {p}/><path d="M-22 78H8" {p}/><path d="M146 52H112a9 9 0 1 1 9 9" {p}/><path d="M150 92H124" {p}/>'
            '<path d="M10 120c6 -10 16 -10 20 -2c-8 4 -14 4 -20 2Z" fill="#66bb6a"/><path d="M104 14c8 -8 18 -6 20 2c-8 3 -14 3 -20 -2Z" fill="#8bc34a"/>')
def disaster_rings():
    p='fill="none" stroke="#90a4ae" stroke-width="6" stroke-linecap="round"'
    return (f'<ellipse cx="64" cy="26" rx="76" ry="15" {p}/><ellipse cx="64" cy="62" rx="82" ry="17" {p}/><ellipse cx="64" cy="100" rx="76" ry="15" {p}/>'
            '<circle cx="-14" cy="12" r="4" fill="#8d6e63"/><rect x="134" y="2" width="11" height="6" rx="2" fill="#8d6e63" transform="rotate(25 140 5)"/><circle cx="142" cy="108" r="4" fill="#8d6e63"/><rect x="-18" y="96" width="10" height="6" rx="2" fill="#8d6e63" transform="rotate(-20 -13 99)"/>')
def rainbow():
    cols=["#ff7043","#ffca28","#66bb6a","#42a5f5"]
    arcs="".join(f'<path d="M{64-r} 74A{r} {r} 0 0 1 {64+r} 74" stroke="{c}" stroke-width="7" fill="none"/>' for r,c in zip([86,79,72,65],cols))
    return arcs+cloud(-34,60,.55,"#eceff1")+cloud(104,60,.55,"#eceff1")
def motion_bounce():
    p='stroke="#cfd8dc" stroke-width="3.6" fill="none" stroke-linecap="round"'
    return f'<path d="M30 130q-8 4 -12 12M64 134v12M98 130q8 4 12 12" {p}/>'
def shake():
    p='stroke="#cfd8dc" stroke-width="3.6" fill="none" stroke-linecap="round"'
    return f'<path d="M-6 50q-6 4 0 8t0 8M-14 46q-6 4 0 8t0 8M134 50q6 4 0 8t0 8M142 46q6 4 0 8t0 8" {p}/>'
def sweat(x,y,s=1.3): return drop(x,y,s,"#4fc3f7")
def haze_dots(): return "".join(f'<circle cx="{x}" cy="{y}" r="{r}" fill="#9aa0a6"/>' for x,y,r in [(10,26,3),(26,10,2),(112,14,3),(122,36,2),(6,50,2),(120,58,3),(-6,84,3),(134,90,2)])
def respirator():
    return (f'<path d="M34 90Q64 82 94 90L90 112Q64 124 38 112Z" fill="{IRON}" stroke="{IRON_D}" stroke-width="3" stroke-linejoin="round"/>'
            +"".join(f'<path d="M{x} 96V110" stroke="{IRON_D}" stroke-width="3" stroke-linecap="round"/>' for x in (46,56,66,76,86)))

EY={"weary":50,"cry":55}
def mask2(f):
    ey=EY.get(f,67)
    hole=lambda cx:f'<ellipse cx="{cx}" cy="{ey}" rx="15" ry="13.5"/>'
    plates=''.join(f'<rect x="{x}" y="{ey-23}" width="50" height="38" rx="15"/>' for x in (12,66))
    # evenodd via path: draw plates iron, then holes cut by drawing face-coloured? use mask for true see-through
    pid=f"mk{ey}"
    return (f'<defs><mask id="{pid}" maskUnits="userSpaceOnUse" x="0" y="0" width="128" height="128"><rect width="128" height="128" fill="#fff"/>'
            f'<g fill="#000">{hole(40)}{hole(88)}</g></mask></defs>'
            f'<g mask="url(#{pid})"><g fill="{IRON}" stroke="{IRON_D}" stroke-width="3">{plates}<rect x="58" y="{ey-14}" width="12" height="9" stroke="none"/></g></g>'
            f'<g fill="none" stroke="{TEAL}" stroke-width="3.5"><ellipse cx="40" cy="{ey}" rx="15" ry="13.5"/><ellipse cx="88" cy="{ey}" rx="15" ry="13.5"/></g>'
            f'<path d="M18 {ey-17}Q40 {ey-23} 56 {ey-17}M72 {ey-17}Q88 {ey-23} 110 {ey-17}" stroke="#fff" stroke-opacity=".5" stroke-width="3" fill="none" stroke-linecap="round"/>'
            +"".join(f'<circle cx="{x}" cy="{y}" r="2.4" fill="{IRON_D}"/>' for x,y in [(20,ey-12),(108,ey-12),(20,ey+8),(108,ey+8)]))

G=lambda x,y,s,body:f'<g transform="translate({x} {y}) scale({s})">{body}</g>'
RED="#e5484d"
REDD="#a3201f"
WHITE="#f4f1ea"
GOLD="#ffd34d"
def santa_hat(s=1,x=0,y=0):
    return (f'<g transform="translate({x} {y}) scale({s})"><path d="M26 32C28 8 54 -4 84 2C104 6 116 22 118 42L26 38Z" fill="{RED}" stroke="{REDD}" stroke-width="2" stroke-linejoin="round"/>'
            f'<rect x="18" y="30" width="92" height="16" rx="8" fill="#fff" stroke="#d9d4c8" stroke-width="2"/><circle cx="118" cy="44" r="9" fill="#fff" stroke="#d9d4c8" stroke-width="2"/></g>')
def hood2(phase):
    outer="M8 150C-2 100 6 56 16 36L20 2Q23 -6 31 -1L58 22Q64 20 70 22L97 -1Q105 -6 108 2L112 36C122 56 130 100 120 150Z"
    op="M16 80C14 48 36 32 64 32C92 32 114 48 112 80C112 108 90 122 64 122C38 122 16 108 16 80Z"
    s=(f'<path fill-rule="evenodd" d="{outer} {op}" fill="{GREEN}" stroke="{GREEN_D}" stroke-width="2.5" stroke-linejoin="round"/><path d="M26 20L28 4L44 18Z M102 20L100 4L84 18Z" fill="{GREEN_D}"/>')
    if phase=="season":
        s+=(f'<path d="{op}" fill="none" stroke="{WHITE}" stroke-width="5"/>'
            f'<path d="M20 128Q64 148 108 128L112 142Q64 164 16 142Z" fill="{RED}" stroke="{REDD}" stroke-width="2"/><circle cx="64" cy="150" r="7" fill="{GOLD}" stroke="#e0a400" stroke-width="2"/><path d="M64 144v6" stroke="#e0a400" stroke-width="2"/>')
    else:
        s+=(f'<path d="{op}" fill="none" stroke="{GREEN_D}" stroke-width="4"/><circle cx="64" cy="136" r="9" fill="{IRON}" stroke="{IRON_D}" stroke-width="2.5"/><circle cx="64" cy="136" r="4" fill="{TEAL}"/>')
    return s
def red_scarf():
    return (f'<path d="M22 100Q64 122 106 100L110 116Q64 140 18 116Z" fill="{RED}" stroke="{REDD}" stroke-width="2" stroke-linejoin="round"/>'
            f'<path d="M40 112L43 124M56 117L58 129M72 117L74 129M88 112L90 124" stroke="#fff" stroke-width="3" stroke-linecap="round"/>'
            f'<path d="M84 108Q100 112 96 136L84 134Q88 120 78 114Z" fill="{RED}" stroke="{REDD}" stroke-width="2" stroke-linejoin="round"/>')
def stand_gear(phase):
    if phase=="none": return ""
    hat=(f'<g transform="rotate(14 54 24)"><path d="M32 30C34 12 52 4 72 10C82 14 82 24 80 30Z" fill="{RED}" stroke="{REDD}" stroke-width="1.8" stroke-linejoin="round"/>'
         f'<rect x="28" y="27" width="56" height="10" rx="5" fill="#fff" stroke="#d9d4c8" stroke-width="1.6"/><circle cx="84" cy="14" r="6" fill="#fff" stroke="#d9d4c8" stroke-width="1.6"/></g>')
    scarf_=(f'<path d="M50 62Q64 72 80 62L82 72Q64 84 48 72Z" fill="{RED}" stroke="{REDD}" stroke-width="1.8" stroke-linejoin="round"/>'
            f'<path d="M58 70l1 8M68 72l1 8" stroke="#fff" stroke-width="2.5" stroke-linecap="round"/>')
    visor=(f'<circle cx="43" cy="45" r="12" fill="#14181d" fill-opacity=".25" stroke="{IRON}" stroke-width="5"/><circle cx="43" cy="45" r="9.5" fill="none" stroke="{TEAL}" stroke-width="2.5"/>'
           f'<path d="M54 40C60 36 66 34 74 36" stroke="{IRON_D}" stroke-width="4.5" fill="none" stroke-linecap="round"/><circle cx="43" cy="33" r="1.8" fill="{IRON_D}"/>')
    cape=(f'<path d="M60 56C80 54 102 68 104 98L98 116C92 96 80 84 60 78Z" fill="{GREEN}" stroke="{GREEN_D}" stroke-width="2.5" stroke-linejoin="round"/>'
          f'<circle cx="60" cy="68" r="6" fill="{IRON}" stroke="{IRON_D}" stroke-width="2"/><circle cx="60" cy="68" r="2.6" fill="{TEAL}"/>')
    if phase=="christmas": return scarf_+hat
    if phase=="doomsday": return cape+visor
    return cape+visor+f'<path d="M48 58Q62 70 76 58L78 68Q62 82 46 70Z" fill="{RED}" stroke="{REDD}" stroke-width="1.8"/><circle cx="60" cy="76" r="5" fill="{GOLD}" stroke="#e0a400" stroke-width="1.6"/>'+hat

def glyph(f, uid, hue=None):
    """A Noto glyph as bare shapes with unique gradient ids; hue (degrees) recolours it (the Doomsday props go teal)."""
    s = (NOTO / f).read_text()
    s = re.sub(r"^.*?<svg[^>]*>|</svg>\s*$", "", s, flags=re.S)
    for i in set(re.findall(r'id="([^"]+)"', s)):
        s = s.replace(f'id="{i}"', f'id="{uid}{i}"').replace(f"url(#{i})", f"url(#{uid}{i})").replace(f'href="#{i}"', f'href="#{uid}{i}"')
    if hue is not None:
        def rc(mo):
            h = mo.group(1); r, g, b = [int(h[i:i + 2], 16) / 255 for i in (0, 2, 4)]
            _, l, sat = colorsys.rgb_to_hls(r, g, b); r, g, b = colorsys.hls_to_rgb(hue / 360, l, sat)
            return "#%02x%02x%02x" % (int(r * 255), int(g * 255), int(b * 255))
        s = re.sub(r"#([0-9a-fA-F]{6})", rc, s)
    return f'<g data-noto="1">{s}</g>'

def face2(name, uid):
    """The Noto face; sleep and squint are the plain cat with its eyes redrawn (Noto has no sleeping or squinting cat)."""
    if name == "sleep":
        return (glyph("plain.svg", uid) + '<ellipse cx="40" cy="67" rx="11" ry="13.5" fill="#ffc022"/><ellipse cx="88.5" cy="67" rx="11" ry="13.5" fill="#ffc022"/>'
                '<path d="M29 66Q40 77 51 66M77 66Q88.5 77 100 66" stroke="#1a1a1a" stroke-width="4.5" fill="none" stroke-linecap="round"/>'
                '<circle cx="80" cy="88" r="7" fill="#bfe9ff" stroke="#6fb8e6" stroke-width="2"/><path d="M76 85q2 -3 5 -2" stroke="#fff" stroke-width="2" fill="none" stroke-linecap="round"/>')
    if name == "squint":
        return (glyph("plain.svg", uid) + '<ellipse cx="40" cy="67" rx="11" ry="13.5" fill="#ffc022"/><ellipse cx="88.5" cy="67" rx="11" ry="13.5" fill="#ffc022"/>'
                '<path d="M30 57L50 67L30 77M98 57L78 67L98 77" stroke="#1a1a1a" stroke-width="5" fill="none" stroke-linecap="round" stroke-linejoin="round"/>')
    return glyph(name + ".svg", uid)

R = lambda d: f"rotate({d} 64 64)"
def paws(uid, x, y, s, hue=None): return G(x, y, s, glyph("paws.svg", uid, hue))
def yarn(uid, x, y, s, hue=None): return G(x, y, s, glyph("yarn.svg", uid, hue))

def gear(phase, f):
    """The festive layer in face coordinates: (behind the face, in front of it)."""
    if phase == "none": return "", ""
    if phase == "christmas": return "", red_scarf() + santa_hat(.92, 5, -4)
    if phase == "doomsday": return "", hood2("doom") + mask2(f)
    return "", hood2("season") + santa_hat(.78, 14, -4) + mask2(f)

def facecat(f, uid, phase, behind="", front="", tf="", gb="", gf="", pf=""):
    """front = accessories of the normal look only (hat, scarf, mask ...); pf = props kept in every look (umbrella, bolt ...)."""
    _, gf2 = gear(phase, f)
    return f'{gb}<g transform="{tf}">{behind}{face2(f, uid)}{front if phase == "none" else ""}{gf2}{pf}</g>{gf}'

def standcat(kind, uid, phase, gb="", gf="", tf=""):
    f = "cat.svg" if kind == "cat" else "blackcat.svg"
    return (f'{gb}<ellipse cx="64" cy="132" rx="52" ry="5" fill="#1a1a1a"/><g transform="translate(0 4) {tf}">{glyph(f, uid)}{stand_gear(phase)}</g>{gf}')

LOOK = {"none": "n", "season": "s", "doomsday": "d", "christmas": "x"}

def states(phase):
    """id -> svg body for one look."""
    d = phase == "doomsday"; hue = 168 if d else None
    cl = lambda x, y, s, c: cloud(x, y, s, "#6b7684" if d else c)
    rn = "#9aa4b2" if d else "#6ec6ff"
    gold = TEAL if d else "#ffc400"
    S = {}
    S["perfect"] = standcat("cat", "a", phase, gf=paws("p", -22, 84, .22, hue) + paws("q", -6, 110, .2, hue) + sparkle(2, 16, 1.1) + sparkle(136, 0, .8))
    S["sunpatch"] = standcat("cat", "a", phase, gb='<path d="M-14 134L146 134L128 148L-28 148Z" fill="#ffd34d" fill-opacity=".28"/>' + sun(124, -14, 12, gold))
    S["cozy"] = standcat("cat", "a", phase, gb=cl(10, -44, 1.1, "#90a4ae") + streaks([(24, -8), (52, -4), (86, -8), (112, -4)], rn, 3.2, -6, 14), gf=yarn("y", 78, 92, .36, hue))
    S["night"] = standcat("blackcat", "a", phase, gb=moon(108, -36).replace("#ffd34d", IRON if d else "#ffd34d"), gf=sparkle(0, -20, .8, "#fff") + sparkle(36, -38, .6, "#fff") + zzz(104, 30))
    S["fair"] = facecat("smile", "a", phase, gf=sparkle(-8, 14, 1) + sparkle(134, 6, .8), tf=R(-6))
    S["partly"] = facecat("grin", "a", phase, behind=sun(98, 10, 12, gold) + cl(62, -10, .62, "#f4f7fb"), tf=R(-4))
    S["sunny"] = facecat("grin", "a", phase, behind=sun(110, 10, 13, gold), front=rainbow_shades(), tf=R(-5))
    S["sunset"] = facecat("love", "a", phase, behind=sun(104, 38, 16, TEAL if d else "#ff9800"), gf=sparkle(-8, 10, .9, "#ffd34d"), tf=R(4))
    S["rainbow"] = facecat("smile", "a", phase, behind=rainbow2([TEAL, IRON, "#2f8f6b", IRON_D] if d else None), gf=sparkle(-6, -18, .8, "#ffd34d") + sparkle(136, -10, .8, "#ffd34d"), tf=R(-3))
    S["overcast"] = facecat("plain", "a", phase, behind=cl(28, -16, 1.0, "#cfd8dc"), tf=R(5))
    S["foggy"] = facecat("plain", "a", phase, behind='<rect x="-14" y="22" width="156" height="9" rx="4.5" fill="#b0bec5" fill-opacity=".6"/>',
                         pf='<rect x="-14" y="96" width="156" height="10" rx="5" fill="#cfd8dc" fill-opacity=".6"/><rect x="-6" y="114" width="140" height="10" rx="5" fill="#cfd8dc" fill-opacity=".5"/>', tf=R(3))
    S["breezy"] = facecat("kiss", "a", phase, behind='<path d="M-14 50H18a8 8 0 1 0 -8 -8M-16 84H10M146 62H116a8 8 0 1 1 8 8" stroke="#d6ecff" stroke-width="4.5" fill="none" stroke-linecap="round"/>', tf=R(-6))
    S["chilly"] = facecat("smirk", "a", phase, front=scarf(), tf=R(-5))
    S["angry"] = facecat("pout", "a", phase, pf=f'<g transform="translate(108 18)"><path d="M-6 -8Q-2 -2 -8 0M6 -8Q2 -2 8 0M-6 8Q-2 2 -8 0M6 8Q2 2 8 0" stroke="{TEAL if d else "#ff7043"}" stroke-width="4" stroke-linecap="round" fill="none"/></g>',
                        gf=shake().replace("#cfd8dc", IRON if d else "#cfd8dc"), tf=R(4))
    S["sad"] = facecat("cry", "a", phase, behind=cl(30, -16, 1.0, "#90a4ae"), pf=drop(48, 26, .9) + drop(66, 34, .9) + drop(84, 24, .9), tf=R(-4))
    S["rainy"] = facecat("cry", "a", phase, pf=umbrella(), gf=streaks([(-8, -8), (8, 10), (124, -10), (140, 6), (134, 40)], rn, 3.2), tf=R(-4))
    S["storm"] = facecat("weary", "a", phase, pf=bolt(50, -14, .9, TEAL, "#17b596") if d else bolt(50, -14, .9), gf=cl(8, -46, 1.25, "#78909c"), tf=R(-4))
    S["hot"] = facecat("grin", "a", phase, behind=heat().replace("#ffb74d", IRON if d else "#ffb74d"), pf=sweat(14, 40) + sweat(114, 34) + fan(), tf=R(-5))
    S["haze"] = facecat("plain", "a", phase, behind=haze_dots(), front=mask(), pf=respirator() if d else "", tf=R(3))
    S["snowy"] = (facecat("plain", "a", phase, pf=puff(86, 98), tf=R(4)) if d else
                  facecat("plain", "a", phase, front=beanie() + scarf() + puff(86, 98), gb=paws("s", -22, 104, .2), tf=R(4)))
    S["windy"] = facecat("squint", "a", phase, behind=wind().replace("#66bb6a", IRON if d else "#66bb6a").replace("#8bc34a", IRON if d else "#8bc34a"), tf=R(-9))
    S["disaster"] = facecat("weary", "a", phase, behind=disaster_rings(), tf=R(6))
    S["sleepy"] = facecat("sleep", "a", phase, front=cap(), pf=zzz(), tf=R(8))
    return S

def rainbow2(cols=None):
    cols = cols or ["#ff7043", "#ffca28", "#66bb6a", "#42a5f5"]
    arcs = "".join(f'<path d="M{64 - r} 74A{r} {r} 0 0 1 {64 + r} 74" stroke="{c}" stroke-width="7" fill="none"/>' for r, c in zip([86, 79, 72, 65], cols))
    return arcs + cloud(-34, 60, .55, "#eceff1") + cloud(104, 60, .55, "#eceff1")

def doc(body): return f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="-36 -46 200 200" width="200" height="200">{body}</svg>'

def build():
    out = HERE / "svg"
    shutil.rmtree(out, ignore_errors=True); out.mkdir()
    for ph, code in LOOK.items():
        for sid, body in states(ph).items():
            (out / f"rx-{sid}-{code}.svg").write_text(doc(body))

def render():
    """PNGs through Chromium, drawn big then shrunk (clean edges), then palette-quantised to keep them small."""
    tmp = pathlib.Path(tempfile.mkdtemp())
    subprocess.run(["node", str(HERE / "render.js"), str(HERE / "svg"), str(tmp)], check=True)
    d = HERE / "png" / "256"
    shutil.rmtree(d, ignore_errors=True); d.mkdir(parents=True)
    for f in sorted(tmp.glob("*.png")):
        im = Image.open(f).convert("RGBA").resize((256, 256), Image.LANCZOS)
        im.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE).save(d / f.name, optimize=True)

if __name__ == "__main__":
    build(); render()
    print("wrote", len(list((HERE / "svg").glob("*.svg"))), "pictures")

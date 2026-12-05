#!/usr/bin/env python3
"""contact-sheet.png: every state in every look (rows = looks), for a quick visual check."""
import pathlib
from PIL import Image, ImageDraw
HERE = pathlib.Path(__file__).parent
states = sorted({f.name.rsplit("-", 1)[0][3:] for f in (HERE / "png/256").glob("rx-*.png")})
C = 96
sheet = Image.new("RGBA", (C * len(states), C * 4), (0, 0, 0, 255))
for r, code in enumerate("nsdx"):
    for c, st in enumerate(states):
        im = Image.open(HERE / "png/256" / f"rx-{st}-{code}.png").convert("RGBA").resize((C, C), Image.LANCZOS)
        sheet.alpha_composite(im, (c * C, r * C))
sheet.convert("RGB").save(HERE / "contact-sheet.png", optimize=True)
print(len(states), "states x 4 looks")

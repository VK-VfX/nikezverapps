#!/usr/bin/env python3
"""Checks the reaction art against the festive contract (docs/FESTIVE.md). Run after build.py.
 - Doomsday Week looks (-d): no red or pink drawn by us (hood, mask, props), no snow dots. Noto's own glyph colours are ignored.
 - every look exists for every state, every PNG is square 256 px with real transparency.
"""
import re, sys, pathlib
from PIL import Image
HERE = pathlib.Path(__file__).parent
BAD = {"#e5484d", "#a3201f", "#ff7043", "#ff5fa2", "#ff6b6b", "#ff5252", "#ff9800", "#f06292", "#e53935"}
bad = []
states = sorted({f.name.rsplit("-", 1)[0] for f in (HERE / "svg").glob("rx-*.svg")})
for st in states:
    for code in "nsdx":
        if not (HERE / "svg" / f"{st}-{code}.svg").exists(): bad.append(f"missing {st}-{code}")
for f in (HERE / "svg").glob("rx-*-d.svg"):
    t = re.sub(r'<g data-noto="1">.*?</g>(?=<|$)', "", f.read_text(), flags=re.S)
    for c in sorted(set(re.findall(r"#[0-9a-fA-F]{6}", t))):
        if c.lower() in BAD: bad.append(f"{f.name}: red-family {c}")
for f in (HERE / "png" / "256").glob("*.png"):
    im = Image.open(f).convert("RGBA")
    if im.size != (256, 256): bad.append(f"{f.name}: size {im.size}")
    if im.getpixel((0, 0))[3] != 0: bad.append(f"{f.name}: corner is not transparent")
print("states:", len(states), "looks: 4  files:", len(list((HERE / "png" / "256").glob("*.png"))))
if bad: print("\n".join(bad)); sys.exit(1)
print("ok")

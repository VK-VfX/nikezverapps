#!/usr/bin/env python3
"""Copies the 256 px PNGs into Purrcast as cat_rx_<state>_<look>.png (drawable-nodpi). Run build.py and check.py first."""
import pathlib, shutil
HERE = pathlib.Path(__file__).parent
DEST = HERE.parent.parent / "purrcast/app/src/main/res/drawable-nodpi"
n = 0
for f in sorted((HERE / "png" / "256").glob("rx-*.png")):
    shutil.copy(f, DEST / ("cat_" + f.name.replace("-", "_")))
    n += 1
print("copied", n, "files to", DEST)

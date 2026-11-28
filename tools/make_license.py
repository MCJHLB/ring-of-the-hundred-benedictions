# -*- coding: utf-8 -*-
import io

BODY = r"C:\mcbuild\gpl-3.0.txt"
OUT = r"C:\Users\Admin\Desktop\Ring of the Hundred benedictions-1.0\LICENSE"

with io.open(BODY, encoding="utf-8") as f:
    body = f.read().rstrip()

header = """Ring of the Hundred Benedictions (AHB) — modId: ring_of_the_hundred_benedictions
Copyright (C) 2026 M_JLB

This mod is a derivative work based on "Ring of the Hundred Curses" (modId: ring_of_the_hundred_curses).
Original work author: KalebLangly.

The original work was licensed under the GNU General Public License v3.0.
This derivative work remains licensed under the GNU General Public License v3.0 (GPL-3.0).
The full license text follows below.

================================================================================
"""

with io.open(OUT, "w", encoding="utf-8", newline="\n") as f:
    f.write(header + body + "\n")

print("LICENSE written:", OUT)

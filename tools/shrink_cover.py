# -*- coding: utf-8 -*-
import os
from PIL import Image

SRC = r"C:\Users\Admin\Desktop\神祝之戒-模组封面.png"
ICON = r"C:\Users\Admin\Desktop\Ring of the Hundred benedictions-1.0\icon.png"
SIZE = 512

img = Image.open(SRC).convert("RGBA")
img = img.resize((SIZE, SIZE), Image.LANCZOS)

# quantize to adaptive palette to shrink PNG while keeping the holy palette
q = img.quantize(colors=256, method=Image.FASTOCTREE, dither=Image.FLOYDSTEINBERG)

for out in (SRC, ICON):
    q.save(out, format="PNG", optimize=True, compress_level=9)
    print(out, os.path.getsize(out) / 1024, "KB")

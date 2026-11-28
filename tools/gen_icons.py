# -*- coding: utf-8 -*-
"""Generate a distinct 16x16 blessing icon for every entry, plus copy into asset tree."""
import json, os, colorsys
from PIL import Image, ImageDraw

DATA = r'C:\mcbuild\gen\benedictions.json'
ASSET_DIR = r'C:\Users\Admin\Desktop\Ring of the Hundred benedictions-1.0\assets\ring_of_the_hundred_benedictions\textures\icons'
os.makedirs(ASSET_DIR, exist_ok=True)

# 7x7 glyph bitmaps, 1 = filled
GLYPHS = {
    'drop': [
        '0011100',
        '0111110',
        '1111111',
        '1111111',
        '1111111',
        '0111110',
        '0011100',
    ],
    'heart': [
        '0110110',
        '1111111',
        '1111111',
        '1111111',
        '0111110',
        '0011100',
        '0001000',
    ],
    'coin': [
        '0111110',
        '1101011',
        '1101011',
        '1111111',
        '1101011',
        '1101011',
        '0111110',
    ],
    'wheat': [
        '0001000',
        '0011100',
        '0111110',
        '0011100',
        '0111110',
        '0011100',
        '0001000',
    ],
    'sword': [
        '0001000',
        '0011100',
        '0111110',
        '1111111',
        '0111110',
        '0011100',
        '0001000',
    ],
    'shield': [
        '1111111',
        '1111111',
        '1111111',
        '1111111',
        '0111110',
        '0011100',
        '0001000',
    ],
    'star': [
        '0001000',
        '0011100',
        '1111111',
        '0011100',
        '0101010',
        '1001001',
        '0000000',
    ],
    'book': [
        '1111111',
        '1101011',
        '1101011',
        '1101011',
        '1101011',
        '1101011',
        '1111111',
    ],
    'flame': [
        '0001000',
        '0011100',
        '0111110',
        '1111111',
        '1111111',
        '0111110',
        '0011100',
    ],
    'bubble': [
        '0011100',
        '0111110',
        '1101011',
        '1101011',
        '1101011',
        '0111110',
        '0011100',
    ],
    'moon': [
        '0011100',
        '0111110',
        '1111100',
        '1111100',
        '1111100',
        '0111110',
        '0011100',
    ],
    'bolt': [
        '0001110',
        '0011100',
        '0111000',
        '1111111',
        '0011100',
        '0111000',
        '1110000',
    ],
    'portal': [
        '0111110',
        '1001001',
        '1010101',
        '1011101',
        '1010101',
        '1001001',
        '0111110',
    ],
    'ghost': [
        '0111110',
        '1101011',
        '1111111',
        '1111111',
        '1111111',
        '1111111',
        '1010101',
    ],
    'bone': [
        '0000000',
        '1100011',
        '1111111',
        '0111110',
        '1111111',
        '1100011',
        '0000000',
    ],
    'gem': [
        '0011100',
        '0111110',
        '1111111',
        '0111110',
        '0011100',
        '0001000',
        '0000000',
    ],
    'sun': [
        '0001000',
        '0111110',
        '1111111',
        '1111111',
        '1111111',
        '0111110',
        '0001000',
    ],
    'cloud': [
        '0011100',
        '0111110',
        '1111111',
        '1111111',
        '0111110',
        '0000000',
        '0000000',
    ],
}

CATEGORY_RULES = [
    ('water', ['poseidon', 'sea', 'swim', 'water', 'entanglement', 'leviathan', 'rink', 'guardian', 'ocean']),
    ('food', ['diet', 'eatin', 'stomach', 'feast', 'coma', 'cafeteria', 'cook', 'lactose', 'milk', 'rot', 'hollow']),
    ('trade', ['bargain', 'merchant', 'thief', 'trader', 'buyer', 'customs', 'unfair']),
    ('farm', ['harvest', 'farmer', 'growth', 'flora']),
    ('craft', ['artisan', 'grind', 'tool', 'warrior', 'weapon', 'armor', 'hand', 'arm']),
    ('heal', ['wound', 'flesh', 'life', 'heal', 'overheal', 'regener', 'soul']),
    ('luck', ['luck', 'fortune']),
    ('offense', ['strike', 'combat', 'assault', 'wrath', 'enemy', 'foe', 'weakened']),
    ('defense', ['shield', 'body', 'wall', 'collapse']),
    ('magic', ['magic', 'phantom', 'mirage', 'mind', 'paradox', 'neurolog', 'suppression', 'pulse']),
    ('light', ['lit', 'starry', 'eye', 'master', 'light', 'portal']),
    ('fire', ['lava', 'thunder', 'flame', 'sacrifice']),
    ('time', ['time', 'rift', 'distortion']),
]

CATEGORY_GLYPH = {
    'water': 'drop', 'food': 'wheat', 'trade': 'coin', 'farm': 'wheat',
    'craft': 'sword', 'heal': 'heart', 'luck': 'star', 'offense': 'sword',
    'defense': 'shield', 'magic': 'ghost', 'light': 'sun', 'fire': 'flame',
    'time': 'moon',
}

def category_of(b):
    blob = (b['id'] + ' ' + b['name']).lower()
    for cat, keys in CATEGORY_RULES:
        if any(k in blob for k in keys):
            return cat
    return 'default'

def hsv(h, s, v):
    r, g, b = colorsys.hsv_to_rgb(h, s, v)
    return (int(r * 255), int(g * 255), int(b * 255))

def make_icon(index, blessing):
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # background: dark rounded square, ring accent tinted by index
    hue = (index * 0.618) % 1.0
    accent = hsv(hue, 0.75, 0.95)
    center = hsv(hue, 0.55, 0.85)
    # border
    for x in range(16):
        for y in range(16):
            if x == 0 or y == 0 or x == 15 or y == 15:
                img.putpixel((x, y), accent)
    # inner base
    for x in range(2, 14):
        for y in range(2, 14):
            img.putpixel((x, y), (34, 34, 42, 255))
    glyph = GLYPHS[CATEGORY_GLYPH.get(category_of(blessing), 'gem')]
    ox, oy = (16 - 7) // 2, (16 - 7) // 2
    for r, row in enumerate(glyph):
        for c, ch in enumerate(row):
            if ch == '1':
                img.putpixel((ox + c, oy + r), center)
    # highlight pixel
    img.putpixel((3, 3), (255, 255, 255, 180))
    return img

def main():
    data = json.load(open(DATA, encoding='utf-8'))
    for b in data['blessings']:
        img = make_icon(b['index'], b)
        img.save(os.path.join(ASSET_DIR, f'b{b["index"]}.png'))
    print('icons written:', len(data['blessings']))

if __name__ == '__main__':
    main()

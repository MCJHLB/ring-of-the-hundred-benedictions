# -*- coding: utf-8 -*-
"""Regenerate Patchouli book: overview category + 100 blessings + 100 curses."""
import json, os, glob

BLESS = r'C:\mcbuild\gen\benedictions.json'
CURSE_LANG = r'C:\Users\Admin\Desktop\Ring of the Hundred curses-1.0_原版备份\assets\ring_of_the_hundred_curses\lang\zh_cn.json'
ROOT = r'C:\Users\Admin\Desktop\Ring of the Hundred benedictions-1.0'
MOD = 'ring_of_the_hundred_benedictions'
BOOK = 'benedictions'
OUR_RING = f"{MOD}:ring_of_the_hundred_benedictions"
CURSE_RING = "ring_of_the_hundred_curses:ring_of_the_hundred_curses"

def p(*parts):
    return os.path.join(ROOT, *parts)

# clean previous generated patchouli content
for stale in glob.glob(p('assets', MOD, 'patchouli_books', BOOK, 'en_us', 'entries', '*')):
    os.remove(stale)
for stale in glob.glob(p('assets', MOD, 'patchouli_books', BOOK, 'en_us', 'categories', '*')):
    os.remove(stale)

blessings = json.load(open(BLESS, encoding='utf-8'))['blessings']

lang = json.load(open(CURSE_LANG, encoding='utf-8'))
curses = {}
for k, v in lang.items():
    if '.curses.' not in k:
        continue
    if k.endswith('.title'):
        cid = k.split('.curses.')[1][:-6]
        curses.setdefault(cid, {})['title'] = v
    elif k.endswith('.description'):
        cid = k.split('.curses.')[1][:-12]
        curses.setdefault(cid, {})['desc'] = v

# book.json
book_dir = p('data', MOD, 'patchouli_books', BOOK)
os.makedirs(book_dir, exist_ok=True)
book_json = {
    "name": "神明启示录",
    "landing_text": "记载百种神祝与百种恶咒的启示典籍。$(br2)戴上神祝之戒者，接受百种神祝；戴上百咒之戒者，承受百种恶咒。",
    "version": 1,
    "creative_tab": f"{MOD}:cursed_ring_tab",
    "i18n": False,
    "book_texture": "patchouli:textures/gui/book_gray.png",
    "text_color": "5A4632",
    "header_color": "7A5A1E",
    "nameplate_color": "C9A227",
    "progress_bar_color": "E8D9A0",
    "show_progress": True,
    "use_resource_pack": True
}
json.dump(book_json, open(os.path.join(book_dir, 'book.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

# categories
cat_dir = p('assets', MOD, 'patchouli_books', BOOK, 'en_us', 'categories')
os.makedirs(cat_dir, exist_ok=True)
json.dump({"name": "总章节", "description": "神祝与恶咒的总览说明。", "icon": OUR_RING, "sortnum": 0},
          open(os.path.join(cat_dir, 'overview.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
json.dump({"name": "神祝", "description": "佩戴神祝之戒后生效的一百条神祝。", "icon": OUR_RING, "sortnum": 1},
          open(os.path.join(cat_dir, 'blessings.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
json.dump({"name": "恶咒", "description": "百咒之戒附带的一百个诅咒。", "icon": CURSE_RING, "sortnum": 2},
          open(os.path.join(cat_dir, 'curses.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

ent_dir = p('assets', MOD, 'patchouli_books', BOOK, 'en_us', 'entries')
os.makedirs(ent_dir, exist_ok=True)

overview_entry = {
    "name": "典籍总览",
    "icon": OUR_RING,
    "category": f"{MOD}:overview",
    "read_by_default": True,
    "sortnum": 0,
    "pages": [
        {"type": "text", "text": "$(#C9A227)神祝之戒：$()戴上之人将接受一百条神祝，详见「神祝」章节。$(br2)$(#AA2222)百咒之戒：$()戴上之人将承受一百个恶咒，详见「恶咒」章节。"},
        {"type": "spotlight", "title": "神祝之戒", "item": OUR_RING, "scale": 1.0,
         "text": "无尽的混沌终焉之物，戴上之人必要接受百种神祝。"},
        {"type": "text", "text": "$(#C9A227)现作者：$()M_JLB（与 MC 百科中发布本模组之人为同一人）$(br)$(#C9A227)原作：$()Ring of the Hundred Curses，原作者 KalebLangly$(br)许可证：GPL-3.0（见包内 LICENSE）"}
    ]
}
json.dump(overview_entry, open(os.path.join(ent_dir, 'overview.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

for b in blessings:
    entry = {
        "name": b['name'],
        "icon": OUR_RING,
        "category": f"{MOD}:blessings",
        "read_by_default": True,
        "sortnum": b['index'],
        "pages": [
            {"type": "spotlight", "title": b['name'], "item": OUR_RING, "scale": 1.0,
             "text": f"$(#C9A227)触发：$(){b['trigger']}"},
            {"type": "text", "text": f"$(#C9A227)神祝内容：$(){b['effect']}"}
        ]
    }
    json.dump(entry, open(os.path.join(ent_dir, f'b{b["index"]:03d}.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

for i, (cid, d) in enumerate(sorted(curses.items(), key=lambda kv: kv[0]), start=1):
    entry = {
        "name": d.get('title', cid),
        "icon": CURSE_RING,
        "category": f"{MOD}:curses",
        "read_by_default": True,
        "sortnum": i,
        "pages": [
            {"type": "spotlight", "title": d.get('title', cid), "item": CURSE_RING, "scale": 1.0,
             "text": f"$(#AA2222)触发恶咒：$(){d.get('desc', '')}"}
        ]
    }
    json.dump(entry, open(os.path.join(ent_dir, f'c{i:03d}.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=2)

print('blessings', len(blessings), 'curses', len(curses))

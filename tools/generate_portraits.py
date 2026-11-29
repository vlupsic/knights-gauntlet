"""Original pixel-art portraits for Knight's Gauntlet (drawn from scratch, CC0 by the author).
Each sprite is a 24x24 grid; '.' is background. Rendered at 9x with a dark vignette background."""
from PIL import Image, ImageDraw
import sys, os

OUT = sys.argv[1] if len(sys.argv) > 1 else "frontend/public/monsters"
SCALE = 9
BG_TOP, BG_BOT = (24, 22, 40), (12, 11, 22)

P = {
    'K': (20, 16, 28),    # outline
    'W': (236, 236, 244), # white
    # metals
    's': (120, 128, 150), 'S': (176, 184, 204), 'L': (222, 228, 240),
    # reds
    'r': (150, 36, 44), 'R': (214, 64, 64), 'o': (240, 140, 60), 'y': (250, 214, 90),
    # greens
    'g': (58, 110, 52), 'G': (104, 168, 74), 'h': (160, 210, 110),
    # browns
    'b': (92, 58, 36), 'B': (140, 92, 54), 'n': (186, 136, 84),
    # purples / blues
    'p': (62, 36, 92), 'P': (110, 64, 150), 'v': (168, 120, 210),
    'u': (40, 52, 110), 'U': (70, 96, 180), 'c': (120, 200, 240),
    # skin
    'k': (232, 196, 160), 'q': (196, 150, 118),
    'x': (255, 60, 60),   # glowing eye
}

SPRITES = {
'knight': [
"........................",
"..........rRR...........",
".........rRRRr..........",
"........KKrRrKK.........",
".......KSSSSSSSK........",
"......KSLLLLLLSSK.......",
"......KSLKKKKKLSK.......",
"......KSLKcKcKLSK...L...",
"......KSSKKKKKSSK..KLK..",
".......KSSSSSSSK...KLK..",
"......KKsSSSSSsKK..KLK..",
".....KSSKsSSSsKSSK.KLK..",
"....KSLSSKrRrKSSLSKKLK..",
"....KSLSSKRRRKSSLSKKSK..",
"....KSSKSSKRKSSKSSKyyyK.",
"....KsK.KSSSSSSK.KsKbK..",
"....KkK.KsSSSSsK.KkKbK..",
".........KsSSSsK....K...",
".........KSSKSSK........",
".........KSSKSSK........",
".........KsSKSsK........",
"........KsSSKSSsK.......",
"........KKKK.KKKK.......",
"........................",
],
'goblin_warrior': [
"........................",
"........................",
"..........KKKK..........",
"...KK...KKGGGGKK...KK...",
"...KGK.KGGGGGGGGK.KGK...",
"....KGKGGGGGGGGGGKGK....",
".....KGGKKGGGGKKGGK.....",
".....KGGKyKGGKyKGGK.....",
"......KGGGGGGGGGGK......",
"......KGGGKWKWKGGK..KK..",
".......KGGGGGGGGK..KBBK.",
"........KKgggggK..KBBBK.",
".......KbBBBBBBbK.KBBK..",
"......KGKbBnnBbKGKKBK...",
".....KGGKbBBBBbKGGKBK...",
".....KGKKbbbbbbKKGGK....",
".....KGK.KbBBbK.KGK.....",
"......K..KBBBBK..K......",
".........KgKKgK.........",
".........KGK.KGK........",
"........KGGK.KGGK.......",
"........KbbK.KbbK.......",
"........KKKK.KKKK.......",
"........................",
],
'goblin_mage': [
"........................",
"...........KK......yo...",
"..........KPPK....yoRy..",
".........KPPPPK....oR...",
"........KPPvPPPK...KbK..",
".......KPPPPPPPPK..KbK..",
".....KKKKKKKKKKKKKKKbK..",
"......KGGKGGGGGGKGGKbK..",
".......KGKyGGGGyKGK.KbK.",
".......KGGGGGGGGGGK.KbK.",
"........KGGKWWKGGK..KbK.",
".........KKGGGGKK..KGbK.",
"........KPPPPPPPPKKGGbK.",
".......KPPvPPPPvPPKKKbK.",
"......KPPPvPPPPvPPPK.KbK",
"......KPPPPvyyvPPPPK.KbK",
"......KPPPPPvvPPPPPK.KbK",
".......KPPPPPPPPPPK..KbK",
".......KPPPPPPPPPPK..KbK",
"........KPPPPPPPPK...KbK",
"........KbbK..KbbK...KKK",
"........KKKK..KKKK......",
"........................",
"........................",
],
'giant_spider': [
"........................",
"........................",
"..U.......KKKK.......U..",
"..UU....KKpPPpKK....UU..",
"...UU..KpPPPPPPpK..UU...",
"....UU.KpPPvvPPpK.UU....",
".....UUKpPvPPvPpKUU.....",
".U....UKpPPPPPPpKU....U.",
".UU..UUKKpPPPPpKKUU..UU.",
"..UUUU..KKppppKK..UUUU..",
"....UUUKpKxKKxKpKKUU....",
"...UU..KpPKxKxKPpK..UU..",
"..UU..UKKpPPPPPpKKU..UU.",
".UU..UU.KKpKKpKK.UU..UU.",
".U..UU..KpPKKPpK..UU..U.",
"....U..UKpPPPPpKU..U....",
"...UU.UU.KKppKK.UU.UU...",
"...U..U....KK....U..U...",
"..UU.UU..........UU.UU..",
"..U..U............U..U..",
"........................",
"........................",
"........................",
"........................",
],
'witch': [
"........................",
"...........KK...........",
"..........KpPK..........",
".........KpPPK..........",
"........KpPPPPK.........",
".......KpPPPPPPK....KK..",
"......KpPPyyPPPPK..KcK..",
"....KKKKKKKKKKKKKKKKcK..",
"......KSShhhhhSSK.KbK...",
"......KShKhhKhhSK.KbK...",
"......KShhhhhhhSK.KbK...",
"......KSShhrhhSSK.KbK...",
".......KShhhhhSK.KhbK...",
"......KpKKkkkKKpKKkKK...",
".....KpPPKKKKKPPpKKbK...",
"....KpPPvPPPPPvPPpKbK...",
"....KpPPPvPPPvPPPpKbK...",
"....KpPPPPvyvPPPPpKbK...",
".....KpPPPPvPPPPpK.KbK..",
".....KpPPPPPPPPPpK.KbK..",
"....KpPPPPPPPPPPPpKKbK..",
"....KKKKKKKKKKKKKKK.KK..",
"........................",
"........................",
],
'dragon': [
"........................",
"..KK..............KK....",
"..KrK....KK......KrRK...",
"..KrRK..KyyK....KrRRK...",
"...KrRK.KRyRK..KrRRRK...",
"...KKrRKKRRRRKKrRRRRK...",
"..KRRKrRRRRRRRRrRRRRK...",
".KRRRRKRRKRRRRRKrRRK....",
"KRRyKRRRKxKRRRRRKrK.....",
"KRRRRRRRRKKRRRRRRK......",
".KWKWKRRRRRRRRRRRRK.....",
"..KKKKKRRRRRyyyRRRRK....",
"......KRRRRyyyyyRRRRK...",
".....KRRKRRyyyyyRRKRRK..",
"....KRRK.KRRyyyRRK.KRRK.",
"....KRK..KRRRRRRRK..KRK.",
".....K..KRRKRRRKRRK..K..",
"........KRK.KRK.KRK.....",
"........KWWK.KWWK.KK....",
"...............KRRK.....",
".................KRRK...",
"..................KRRK..",
"...................KyK..",
"....................K...",
],
}

def render(name, grid):
    h, w = len(grid), max(len(r) for r in grid)
    assert h == 24 and all(len(r) == 24 for r in grid), (name, [len(r) for r in grid])
    size = w * SCALE
    img = Image.new('RGB', (size, size))
    d = ImageDraw.Draw(img)
    for yy in range(size):  # vertical gradient background
        t = yy / size
        col = tuple(int(BG_TOP[i] * (1 - t) + BG_BOT[i] * t) for i in range(3))
        d.line([(0, yy), (size, yy)], fill=col)
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch != '.':
                d.rectangle([x*SCALE, y*SCALE, (x+1)*SCALE-1, (y+1)*SCALE-1], fill=P[ch])
    img.save(os.path.join(OUT, f'{name}.png'), optimize=True)
    return img

os.makedirs(OUT, exist_ok=True)
imgs = [render(n, g) for n, g in SPRITES.items()]
sheet = Image.new('RGB', (216*6 + 50, 216), (255, 255, 255))
for i, im in enumerate(imgs):
    sheet.paste(im, (i*226, 0))
sheet.save('portraits_preview.png')
print('ok')

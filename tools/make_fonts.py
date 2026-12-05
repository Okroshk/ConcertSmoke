"""Builds the LED dot-matrix fonts. Usage: make_fonts.py <Spectral-Bold.ttf> <output dir>
File format, one glyph per line: codepoint width then 40 hex row masks (bit 0 = leftmost dot)."""
import sys
from PIL import Image, ImageDraw, ImageFont
ROWS, TOP, CAP = 40, 7, 28
CHARS = ''.join(map(chr, range(33, 127))) + 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя«»—№'

# ---- own ultra condensed heavy font ("Zhirnost"): 28 dots high, strokes of 3 dots
S, H = 3, 28
def R(x, y, w, h): return [(x, y), (x + w, y), (x + w, y + h), (x, y + h)]
def P(*p): return list(p)
def L(x, y0=0, y1=H): return R(x, y0, S, y1 - y0)          # vertical stroke
def B(y, x0=0, x1=10): return R(x0, y, x1 - x0, S)          # horizontal stroke
M, W = 12, 10
def O(): return [L(0), L(7), B(0), B(25)]
def Pp(): return [L(0), B(0), B(13), L(7, 0, 16)]
def E(): return [L(0), B(0), B(12, 0, 8), B(25)]
def Hh(): return [L(0), L(7), B(12)]
def Cc(): return [L(0), B(0), B(25), L(7, 0, 7), L(7, 21)]
def Yy(x=0): return [L(x), R(x, 13, 10, 3), L(x + 7, 13), R(x, 25, 10, 3)]
def diag(x0, y0, x1, y1): return P((x0, y0), (x0 + S, y0), (x1 + S, y1), (x1, y1))
G = {
 'А': (W, Hh() + [B(0)]), 'Б': (W, [L(0), B(0), B(12), B(25), L(7, 12)]),
 'В': (W, [L(0), B(0, 0, 9), B(12), B(25), L(6, 0, 13), L(7, 13)]), 'Г': (9, [L(0), B(0, 0, 9)]),
 'Д': (M, [L(2, 0, 25), L(7, 0, 25), B(0, 2, 10), B(23, 0, 12), L(0, 23), L(9, 23)]),
 'Е': (9, [L(0), B(0, 0, 9), B(12, 0, 8), B(25, 0, 9)]),
 'Ж': (15, [L(0), L(6), L(12), B(12, 0, 15)]), 'З': (W, [B(0), B(12, 2, 10), B(25), L(7)]),
 'И': (W, [L(0), L(7), P((0, 28), (0, 21), (10, 0), (10, 7))]),
 'К': (W, [L(0), diag(0, 15, 7, 0), diag(0, 11, 7, 28)]),
 'Л': (W, [L(2, 0, 28), L(7), B(0, 2, 10), L(0, 23), B(25, 0, 5)]),
 'М': (13, [L(0), L(10), diag(0, 0, 5, 16), diag(10, 0, 5, 16)]),
 'Н': (W, Hh()), 'О': (W, O()), 'П': (W, [L(0), L(7), B(0)]), 'Р': (W, Pp()), 'С': (W, Cc()),
 'Т': (W, [B(0), R(3.5, 0, 3, 28)]), 'У': (W, [L(0, 0, 16), L(7), B(13), B(25)]),
 'Ф': (13, [R(5, 0, 3, 28), L(0, 4, 20), L(10, 4, 20), B(4, 0, 13), B(17, 0, 13)]),
 'Х': (W, [diag(0, 0, 7, 28), diag(7, 0, 0, 28)]),
 'Ц': (M, [L(0, 0, 25), L(7, 0, 25), B(22, 0, 12), L(9, 22)]),
 'Ч': (W, [L(0, 0, 15), L(7), B(12)]), 'Ш': (15, [L(0), L(6), L(12), B(25, 0, 15)]),
 'Щ': (17, [L(0), L(6), L(12), B(23, 0, 17), L(14, 23)]),
 'Ъ': (13, [B(0, 0, 6), L(3), B(13, 3, 13), B(25, 3, 13), L(10, 13)]),
 'Ы': (15, Yy() + [L(12)]), 'Ь': (W, Yy()),
 'Э': (W, [B(0), B(12, 2, 10), B(25), L(7)] + [L(0, 0, 7), L(0, 21)]),
 'Ю': (16, [L(0), B(12, 0, 8), L(6), L(13), B(0, 6, 16), B(25, 6, 16)]),
 'Я': (W, [L(7), B(0), B(13), L(0, 0, 16), diag(0, 28, 5, 15)]),
 'B': (W, [L(0), B(0, 0, 9), B(12), B(25), L(6, 0, 13), L(7, 13)]),
 'D': (W, [L(0), B(0, 0, 8), B(25, 0, 8), P((7, 0), (10, 4), (10, 24), (7, 28))]),
 'F': (9, [L(0), B(0, 0, 9), B(12, 0, 8)]), 'G': (W, [L(0), B(0), B(25), L(7, 0, 7), L(7, 13), B(13, 4, 10)]),
 'I': (3, [L(0)]), 'J': (W, [L(7), B(25), L(0, 19)]), 'L': (9, [L(0), B(25, 0, 9)]),
 'N': (W, [L(0), L(7), diag(0, 0, 7, 28)]), 'Q': (W, O() + [diag(4, 17, 7, 28)]),
 'R': (W, Pp() + [diag(2, 14, 7, 28)]), 'S': (W, [B(0), B(12), B(25), L(0, 0, 15), L(7, 12), L(7, 0, 7), L(0, 21)]),
 'U': (W, [L(0), L(7), B(25)]), 'V': (W, [diag(0, 0, 3.5, 28), diag(7, 0, 3.5, 28)]),
 'W': (15, [L(0), L(6, 8), L(12), B(25, 0, 15)]), 'Y': (W, [diag(0, 0, 3.5, 15), diag(7, 0, 3.5, 15), R(3.5, 13, 3, 15)]),
 'Z': (W, [B(0), B(25), P((7, 0), (10, 0), (3, 28), (0, 28))]),
 '0': (W, O()), '1': (7, [R(4, 0, 3, 28), B(0, 1, 7)]),
 '2': (W, [B(0), B(12), B(25), L(7, 0, 15), L(0, 12)]), '3': (W, [B(0), B(12, 2, 10), B(25), L(7)]),
 '4': (W, [L(0, 0, 18), L(7), B(15)]), '5': (W, [B(0), B(12), B(25), L(0, 0, 15), L(7, 12)]),
 '6': (W, [L(0), B(0), B(12), B(25), L(7, 12)]), '7': (W, [B(0), L(7)]),
 '8': (W, O() + [B(12)]), '9': (W, [L(7), B(0), B(12), B(25), L(0, 0, 15)]),
 '!': (3, [L(0, 0, 20), L(0, 24)]), '.': (3, [L(0, 25)]), ',': (3, [P((0, 24), (3, 24), (3, 28), (0, 33))]),
 ':': (3, [L(0, 7, 10), L(0, 19, 22)]), ';': (3, [L(0, 7, 10), P((0, 20), (3, 20), (3, 24), (0, 29))]),
 '-': (7, [B(13, 0, 7)]), '—': (12, [B(13, 0, 12)]), '+': (9, [B(13, 0, 9), R(3, 8, 3, 13)]),
 '=': (9, [B(9, 0, 9), B(17, 0, 9)]), '_': (10, [B(28)]), "'": (3, [L(0, 0, 8)]), '"': (8, [L(0, 0, 8), L(5, 0, 8)]),
 '?': (W, [B(0), L(7, 0, 15), B(12, 3, 10), R(3, 12, 3, 8), R(3, 24, 3, 4)]),
 '(': (6, [L(0), B(0, 0, 6), B(25, 0, 6)]), ')': (6, [L(3), B(0, 0, 6), B(25, 0, 6)]),
 '/': (9, [P((6, 0), (9, 0), (3, 28), (0, 28))]), '*': (9, [B(7, 0, 9), diag(0, 3, 6, 15), diag(6, 3, 0, 15)]),
 '#': (13, [L(2), L(8), B(7, 0, 13), B(18, 0, 13)]), '№': (18, [L(0), L(7), diag(0, 0, 7, 28), L(12, 0, 13), L(15, 0, 13), B(0, 12, 18), B(10, 12, 18), B(16, 12, 18)]),
 '«': (11, [diag(4, 8, 0, 14), diag(0, 14, 4, 20), diag(8, 8, 4, 14), diag(4, 14, 8, 20)]),
 '»': (11, [diag(0, 8, 4, 14), diag(4, 14, 0, 20), diag(4, 8, 8, 14), diag(8, 14, 4, 20)]),
}
# Latin letters that look like Cyrillic ones
for latin, cyr in zip('ACEHKMOPTX', 'АСЕНКМОРТХ'): G[latin] = G[cyr]

def own_glyph(ch):
    base, extra = ch.upper(), []
    if base == 'Ё': base, extra = 'Е', [R(1, -6, 3, 3), R(6, -6, 3, 3)]
    if base == 'Й': base, extra = 'И', [R(2, -6, 6, 3)]
    if base not in G: return None
    w, polys = G[base]
    k = 8  # supersampling, then threshold
    im = Image.new('L', (w * k, ROWS * k), 0); d = ImageDraw.Draw(im)
    for p in polys + extra:
        d.polygon([(x * k, (y + TOP) * k - (0 if y < H else 0)) for x, y in p], fill=255)
    return im.resize((w, ROWS), Image.BOX).point(lambda v: 255 if v >= 128 else 0)

def spectral_glyph(font, ch):
    k = 4
    left, _, right, _ = font.getbbox(ch, anchor='ls')
    w = max(1, (right - left + k - 1) // k)
    if w > 62: w = 62
    im = Image.new('L', (w * k, ROWS * k), 0)
    ImageDraw.Draw(im).text((-left, (TOP + CAP) * k), ch, font=font, fill=255, anchor='ls')
    return im.resize((w, ROWS), Image.BOX).point(lambda v: 255 if v >= 105 else 0)

def write(path, glyphs):
    with open(path, 'w', encoding='ascii') as f:
        for ch, im in glyphs:
            px = im.load()
            rows = ['%x' % sum(1 << x for x in range(im.width) if px[x, y]) for y in range(ROWS)]
            f.write('%d %d %s\n' % (ord(ch), im.width, ' '.join(rows)))

ttf, out = sys.argv[1], sys.argv[2]
size = 100
while ImageFont.truetype(ttf, size).getbbox('Н', anchor='ls')[1] > -CAP * 4: size += 1
font = ImageFont.truetype(ttf, size)
write(out + '/zhirnost.txt', [(c, g) for c in CHARS for g in [own_glyph(c)] if g])
write(out + '/spectral.txt', [(c, spectral_glyph(font, c)) for c in CHARS])
print('missing in zhirnost:', ''.join(c for c in CHARS if own_glyph(c) is None))

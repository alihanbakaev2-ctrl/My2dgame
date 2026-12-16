"""Generates the placeholder 16x16 pixel-art sprites used by the game.
Run from the repo root: python3 tools/gen_sprites.py  (needs Pillow)"""
import os
from PIL import Image

PAL = {
    '.': (0, 0, 0, 0), 'k': (0, 0, 0, 255), 'h': (96, 56, 12, 255),
    's': (237, 183, 165, 255), 'e': (30, 30, 60, 255), 'b': (40, 90, 200, 255),
    'B': (25, 60, 150, 255), 'p': (60, 50, 40, 255), 'o': (40, 25, 15, 255),
    'w': (255, 255, 255, 255), 'g': (90, 200, 90, 255), 'G': (50, 140, 60, 255),
    'v': (120, 70, 160, 255), 'r': (230, 30, 30, 255), 'y': (250, 210, 40, 255),
    'Y': (200, 150, 20, 255), 'c': (90, 200, 250, 255), 'C': (40, 120, 220, 255),
    'n': (110, 160, 70, 255), 'N': (70, 110, 40, 255), 'l': (120, 80, 40, 255),
    'L': (90, 55, 25, 255),
}

def mirror(half):
    return [r + r[::-1] for r in half]

def save(rows, path, pal=PAL):
    assert len(rows) == 16, (path, len(rows))
    img = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, (path, y, row, len(row))
        for x, ch in enumerate(row):
            img.putpixel((x, y), pal[ch])
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

def flip(rows):
    return [r[::-1] for r in rows]

# ---------- player ----------
front_top = mirror([
    "........", ".....kkk", "....khhh", "...khhhh", "...khhss", "...khsss",
    "...ksess", "...kssss", "....ksss", "...kbbbb", "..ksbbbb", "..ksbbBb", "...kpppp",
])
back_top = mirror([
    "........", ".....kkk", "....khhh", "...khhhh", "...khhhh", "...khhhh",
    "...khhhh", "...kshhh", "....ksss", "...kbbbb", "..ksbbbb", "..ksbbBb", "...kpppp",
])
legs1 = ["...kppk..kppk...", "...kook..kppk...", "....kk...kook..."]
legs2 = ["...kppk..kppk...", "...kppk..kook...", "...kook...kk...."]
side_top = [
    "................", "......kkkkk.....", ".....khhhhhk....", "....khhhhhhhk...",
    "....khsshhhhk...", "....ksssshhhk...", "....ksesshhhk...", "...kssssshhk....",
    "....kksssk......", ".....kbbbbk.....", "....kbbsbbk.....", "....kbbsbbk.....",
    ".....kppppk.....",
]
side1 = ["....kppkppk.....", "...kook.kook....", "...kkk...kkk...."]
side2 = [".....kppppk.....", "......kook......", "......kkk......."]
save(front_top + legs1, "res/player/boy_down_1.png")
save(front_top + legs2, "res/player/boy_down_2.png")
save(back_top + legs1, "res/player/boy_up_1.png")
save(back_top + legs2, "res/player/boy_up_2.png")
save(side_top + side1, "res/player/boy_left_1.png")
save(side_top + side2, "res/player/boy_left_2.png")
save(flip(side_top + side1), "res/player/boy_right_1.png")
save(flip(side_top + side2), "res/player/boy_right_2.png")

# ---------- slime ----------
slime = mirror([
    "........", "........", "........", "........", "........", "......kk",
    "....kkgg", "...kgggg", "..kggwgg", "..kgwggg", ".kggggeg", ".kggggeg",
    ".kgggggg", ".kGGGGGG", "..kkkkkk", "........",
])
save(slime, "res/monster/slime_1.png")
save(["................"] + slime[:15], "res/monster/slime_2.png")

# ---------- bat ----------
bat1 = mirror([
    "........", "........", "k.......", "kk......", "kvk.....", "kvvk..kk",
    "kvvvkkvv", ".kvvvvvv", "..kvvvvr", "...kvvvv", "....kvvv", ".....kvw",
    "......kk", "........", "........", "........",
])
bat2 = mirror([
    "........", "........", "........", "........", "........", "......kk",
    "..kkkkvv", ".kvvvvvv", "kvvvvvvr", "kvvkvvvv", "kvk.kvvv", "kk...kvw",
    "k.....kk", "........", "........", "........",
])
save(bat1, "res/monster/bat_1.png")
save(bat2, "res/monster/bat_2.png")

# ---------- orc ----------
orc_top = mirror([
    "........", "....kkkk", "...kNNNN", "..knnnnn", "..knnrnn", "..knnnnn",
    "..knnwkk", "...knnnn", ".kkllll l".replace(" ", "")[:8], "knkllLll", "knklllll", "knklllll",
    ".k.kpppp",
])
orc1 = ["...kppk..kppk...", "...kook..kppk...", "....kk...kook..."]
orc2 = ["...kppk..kppk...", "...kppk..kook...", "...kook...kk...."]
save(orc_top + orc1, "res/monster/orc_1.png")
save(orc_top + orc2, "res/monster/orc_2.png")
boss_pal = dict(PAL)
boss_pal['n'] = (200, 60, 60, 255)
boss_pal['N'] = (120, 20, 30, 255)
boss_pal['l'] = (60, 60, 70, 255)
boss_pal['L'] = (30, 30, 40, 255)
boss_pal['r'] = (255, 230, 40, 255)
save(orc_top + orc1, "res/monster/boss_1.png", boss_pal)
save(orc_top + orc2, "res/monster/boss_2.png", boss_pal)

# ---------- xp gem ----------
gem = mirror([
    "........", "........", "........", "......kk", ".....kcc", "....kcwc",
    "...kcwcc", "...kcccc", "...kCCCC", "....kCCC", ".....kCC", "......kk",
    "........", "........", "........", "........",
])
save(gem, "res/objects/gem.png")


# ---------- coin ----------
coin = mirror([
    "........", "........", "........", ".....kkk", "....kyyy", "...kyywy",
    "...kywyy", "...kyyyY", "...kyyyY", "...kyyyY", "....kYYY", ".....kkk",
    "........", "........", "........", "........",
])
save(coin, "res/objects/coin.png")

# ---------- fireball ----------
FIRE = dict(PAL)
FIRE['r'] = (240, 80, 20, 255)
FIRE['y'] = (255, 220, 60, 255)
fire1 = mirror([
    "........", "........", "........", "......rr", ".....rry", "....rryy",
    "....ryyw", "...rryyw", "...rryyw", "....ryyw", "....rryy", ".....rry",
    "......rr", "........", "........", "........",
])
save(fire1, "res/projectile/fireball_1.png", FIRE)
save(["................"] + fire1[:15], "res/projectile/fireball_2.png", FIRE)

# ---------- items ----------
ITEM = dict(PAL)
ITEM['a'] = (180, 180, 190, 255)
ITEM['A'] = (120, 120, 140, 255)
sword = [
    "............kkk.", "...........kwak.", "..........kwak..", ".........kwak...",
    "........kwak....", ".......kwak.....", "......kwak......", "..kk.kwak.......",
    "..kykwak........", "...kyak.........", "...kLyk.........", "..kLkkyk........",
    ".kLk..kk........", "kLk.............", "kk..............", "................",
]
save(sword, "res/objects/sword_normal.png", ITEM)
IRON = dict(ITEM)
IRON['w'] = (200, 240, 255, 255)
IRON['a'] = (90, 160, 230, 255)
save(sword, "res/objects/sword_iron.png", IRON)
shield = mirror([
    "........", "........", "..kkkkkk", "..klllll", "..klLlll", "..klLlyy",
    "..klLlyy", "..klLlll", "...klLll", "...kllll", "....klll", ".....kll",
    "......kk", "........", "........", "........",
])
save(shield, "res/objects/shield_wood.png")
BLUE = dict(PAL)
BLUE['l'] = PAL['c']
BLUE['L'] = PAL['C']
save(shield, "res/objects/shield_blue.png", BLUE)
potion = mirror([
    "........", "........", ".....kkk", ".....kLL", ".....kkk", "......kw",
    ".....kww", "....kwrr", "...kwrrr", "...krrrr", "...krrrr", "...krrrr",
    "....krrr", ".....kkk", "........", "........",
])
save(potion, "res/objects/potion_red.png")
print("sprites written")

# =============== content for maps, merchant, dungeon and final boss ===============
import random as _r
_r.seed(7)

def noise_tile(base, var, path, edge=None):
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = _r.randint(-var, var)
            c = tuple(max(0, min(255, b + d)) for b in base) + (255,)
            if edge and (x in (0, 15) or y in (0, 15)):
                c = edge
            img.putpixel((x, y), c)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

# dungeon floor: dark stone with grout lines
img = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        d = _r.randint(-6, 6)
        c = (70 + d, 64 + d, 78 + d, 255)
        if y in (0, 8) or (x == 0 and y < 8) or (x == 8 and y >= 8):
            c = (45, 40, 52, 255)
        img.putpixel((x, y), c)
img.save('res/tiles/dfloor.png')

# dungeon wall: bricks
img = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        d = _r.randint(-8, 8)
        c = (100 + d, 80 + d, 90 + d, 255)
        row = y // 4
        off = 0 if row % 2 == 0 else 4
        if y % 4 == 3 or (x + off) % 8 == 7:
            c = (35, 28, 38, 255)
        img.putpixel((x, y), c)
img.save('res/tiles/dwall.png')

def stairs(path, bg, down=True):
    img = Image.open(bg).convert('RGBA').copy()
    for i in range(5):
        shade = 30 + i * 25 if down else 200 - i * 25
        for y in range(3 + i * 2, 5 + i * 2):
            for x in range(2 + (i if down else 0), 14 - (i if down else 0)):
                img.putpixel((x, y), (shade, shade - 5, shade + 5, 255))
    for y in range(2, 14):
        img.putpixel((1, y), (0, 0, 0, 255))
        img.putpixel((14, y), (0, 0, 0, 255))
    img.save(path)

stairs('res/tiles/stairs_down.png', 'res/tiles/dfloor.png', True)
stairs('res/tiles/stairs_up.png', 'res/tiles/dfloor.png', False)
stairs('res/tiles/cave.png', 'res/tiles/grass00.png', True)

# ---------- merchant ----------
MER = dict(PAL)
MER['b'] = (120, 40, 140, 255)   # purple robe
MER['B'] = (80, 20, 100, 255)
MER['h'] = (230, 230, 230, 255)  # white beard / hair
MER['p'] = (80, 20, 100, 255)
merchant_top = mirror([
    "........", "....kkkk", "...kBBBB", "..kBBBBB", "..kBssss", "..kseess",
    "..kssssh", "..khhhhh", "...khhhh", "..kbbbbb", ".ksbbbbb", ".ksbbyBb", "..kbbbbb",
])
save(merchant_top + ["..kbbbbbbbbbbk..", "..kbbbbbbbbbbk..", "...kkkk..kkkk..."], "res/npc/merchant_down_1.png", MER)
save(merchant_top + ["..kbbbbbbbbbbk..", "...kbbbbbbbbk...", "...kkkkkkkkkk..."], "res/npc/merchant_down_2.png", MER)

# ---------- lantern ----------
lantern = mirror([
    "........", "......kk", ".....k..", "....kkkk", "....kLLL", "...kyyyy",
    "...kywyy", "...kyyyy", "...kyyyy", "...kyyyy", "....kLLL", "....kkkk",
    "........", "........", "........", "........",
])
save(lantern, "res/objects/lantern.png")

# ---------- Shadow King (final boss) ----------
SK = dict(PAL)
SK['n'] = (60, 40, 90, 255)    # body
SK['N'] = (30, 15, 50, 255)
SK['r'] = (255, 60, 220, 255)  # glowing eyes
SK['l'] = (40, 25, 60, 255)    # cloak
SK['L'] = (20, 10, 30, 255)
SK['y'] = (255, 215, 0, 255)   # crown
king_top = mirror([
    "...y..y.", "...yyyyy", "...kyyyy", "..knnnnn", "..knnrnn", "..knnnnn",
    "..knnkkk", "...knnnn", ".kklllll", "knkllLll", "knklllll", "knklllll",
    ".k.kllll",
])
save(king_top + ["...kllllllllk...", "..kllllllllllk..", ".kLLLLkkkkLLLLk."], "res/monster/king_1.png", SK)
save(king_top + ["...kllllllllk...", "..kLlllllllllk..".replace("Lllllllllll", "lLllllllllL")[:16], ".kLLLkk..kkLLLk."], "res/monster/king_2.png", SK)

# ---------- dark orb (boss projectile) ----------
ORB = dict(PAL)
ORB['r'] = (150, 40, 200, 255)
ORB['y'] = (230, 140, 255, 255)
save(fire1, "res/projectile/orb_1.png", ORB)
save(["................"] + fire1[:15], "res/projectile/orb_2.png", ORB)
print("extra sprites written")

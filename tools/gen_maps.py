"""Builds the interior and dungeon maps (50x50, same format as map2.txt).
Run from the repo root: python3 tools/gen_maps.py"""
VOID, WALL, DFLOOR, DWALL, STAIRS_DOWN, STAIRS_UP, FLOOR, TABLE = 49, 40, 42, 43, 44, 45, 47, 48

def grid(fill):
    return [[fill] * 50 for _ in range(50)]

def rect(g, c0, r0, c1, r1, t):
    for r in range(r0, r1 + 1):
        for c in range(c0, c1 + 1):
            g[r][c] = t

def save(g, path):
    with open(path, 'w') as f:
        f.write('\n'.join(' '.join(str(t) for t in row) for row in g) + '\n')

# ---- map 1: merchant's hut ----
g = grid(VOID)
rect(g, 19, 18, 29, 26, WALL)
rect(g, 20, 19, 28, 25, FLOOR)
g[26][24] = FLOOR          # exit
for c in (21, 22, 26, 27):
    g[21][c] = TABLE
save(g, 'res/maps/interior01.txt')

# ---- map 2: dungeon B1 ----
g = grid(DWALL)
rect(g, 5, 36, 14, 43, DFLOOR)   # A: entrance
g[44][9] = STAIRS_UP
rect(g, 15, 40, 24, 40, DFLOOR)  # A -> B
rect(g, 25, 34, 34, 44, DFLOOR)  # B
rect(g, 30, 22, 30, 33, DFLOOR)  # B -> C
rect(g, 24, 12, 38, 21, DFLOOR)  # C (key chest)
rect(g, 9, 20, 9, 35, DFLOOR)    # A -> D
rect(g, 4, 8, 16, 19, DFLOOR)    # D
rect(g, 17, 12, 17, 12, DFLOOR)  # locked door here
rect(g, 18, 10, 22, 14, DFLOOR)  # E
g[12][21] = STAIRS_DOWN
for c, r in ((8, 11), (12, 11), (8, 16), (12, 16), (28, 16), (34, 16)):
    g[r][c] = DWALL               # pillars
save(g, 'res/maps/dungeon01.txt')

# ---- map 3: dungeon B2, the throne room ----
g = grid(DWALL)
rect(g, 10, 8, 40, 40, DFLOOR)
g[41][25] = STAIRS_UP
rect(g, 25, 41, 25, 41, STAIRS_UP)
for c, r in ((15, 14), (35, 14), (15, 26), (35, 26), (15, 34), (35, 34)):
    rect(g, c, r, c + 1, r + 1, DWALL)
save(g, 'res/maps/dungeon02.txt')
print('maps written')

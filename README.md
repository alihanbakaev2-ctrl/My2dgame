# Gravity Falls (Java 2D game)

A top-down action game in plain Java (Swing), built along the lines of RyiSnow's
"How to Make a 2D Game in Java" series. Survive endless waves of monsters on the island.

## Run it

No build tool is needed:

```
javac -d out $(find src -name '*.java')
cp -r res/* out/
java -cp out main.Main
```

(or open the folder in Eclipse and run `main.Main`).

## Controls

| Action | Key |
| --- | --- |
| Move | W A S D |
| Sprint | Shift |
| Talk (facing an NPC) / attack | Enter |
| Attack | Space or J |
| Fireball (costs 1 mana) | F or K |
| Character screen and inventory | C (Enter equips or uses the selected item) |
| Pause | P |

## How it plays

- Monsters come in waves. Each wave is bigger, and every fifth wave brings the **Orc Chief** boss.
  - **Green Slime**: slow and weak.
  - **Bat** (from wave 2): fast, erratic, flies over trees and water.
  - **Orc** (from wave 3): slow, tough, hits hard.
  - **Orc Chief** (every 5th wave): twice the size, smashes through trees, and winds up before charging at you. The first one drops an Iron Sword.
- Monsters find their way to you around trees and walls (one breadth-first search per frame, shared by all of them).
- Hitting a monster knocks it back. Killing it gives EXP and score, and it may drop a coin, a heart or a mana crystal. Drops drift towards you and vanish after 15 seconds.
- Level up to gain a heart, strength (attack), dexterity (defense) and mana. Attack = strength x weapon, defense = dexterity x shield.
- Clearing a wave heals one heart and gives bonus score.
- Explore between waves: there's a key in the east field, a locked hut in the north-west with a chest (Blue Shield) inside, speed boots in the west, and a potion in the north-east.
- Mana slowly regenerates (1 every 10 seconds).

`tools/gen_sprites.py` regenerates the placeholder pixel art for the player, monsters and items (needs Pillow).

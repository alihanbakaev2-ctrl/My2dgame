package main;

/**
 * Doors between maps and other things that happen when you stand somewhere:
 * the merchant's hut, the cave, the dungeon stairs and the healing pond.
 */
public class EventHandler {
	GamePanel gp;

	// where things are
	public static final int HUT_COL = 20, HUT_ROW = 36;
	public static final int CAVE_COL = 37, CAVE_ROW = 42;

	public EventHandler(GamePanel gp) {
		this.gp = gp;
	}

	boolean at(int map, int col, int row) {
		return gp.currentMap == map && gp.player.getCol() == col && gp.player.getRow() == row;
	}

	public void checkEvent() {
		if (at(0, HUT_COL, HUT_ROW)) {
			teleport(1, 24, 25, "up");
		} else if (at(1, 24, 26)) {
			teleport(0, HUT_COL, HUT_ROW + 1, "down");
		} else if (gp.dungeonUnlocked && at(0, CAVE_COL, CAVE_ROW)) {
			teleport(2, 9, 43, "up");
		} else if (at(2, 9, 44)) {
			teleport(0, CAVE_COL, CAVE_ROW - 1, "up");
		} else if (at(2, 21, 12)) {
			teleport(3, 25, 39, "up");
		} else if (at(3, 25, 41)) {
			teleport(2, 20, 12, "left");
		}
	}

	/** The pond north of the crossroads: stand on the road below it, face it and press Enter. */
	public boolean tryPond() {
		int col = gp.player.getCol();
		int row = gp.player.getRow();
		if (gp.currentMap == 0 && row == 12 && col >= 21 && col <= 25 && gp.player.direction.equals("up")) {
			gp.player.life = gp.player.maxLife;
			gp.player.mana = gp.player.maxMana;
			gp.saveLoad.save();
			gp.ui.currentDialogue = "You drink the pond's clear water.\nYour life and mana are restored.\n(The game has been saved.)";
			gp.gameState = gp.dialogueState;
			gp.playSE(1);
			return true;
		}
		return false;
	}

	void teleport(int map, int col, int row, String facing) {
		gp.startTransition(map, col, row, facing);
	}
}

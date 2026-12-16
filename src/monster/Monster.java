package monster;

import java.util.Random;

import Object.OBJ_Coin;
import Object.OBJ_Heart;
import Object.OBJ_ManaCrystal;
import Object.SuperObject;
import entity.Entity;
import main.GamePanel;

/** Shared behaviour for every monster: chasing the player along the shortest path, and dropping loot. */
public class Monster extends Entity {
	protected Random random = new Random();
	/** 0 = always hunts the player (wave monsters). Otherwise it wanders until the player comes this many tiles close. */
	public int aggroRange = 0;
	public boolean onPath = false;

	public Monster(GamePanel gp) {
		super(gp);
		type = TYPE_MONSTER;
		invincibleDuration = 30;
	}

	/** Makes the monster tougher in later waves. */
	public void scaleToWave(int wave) {
		int bonus = (wave - 1) / 3;
		maxLife += bonus * Math.max(1, maxLife / 3);
		life = maxLife;
		attack += (wave - 1) / 4;
	}

	@Override
	public void setAction() {
		if (wandering()) {
			return;
		}
		followPlayer();
	}

	/** Handles a guard that hasn't noticed the player yet. Returns true while it is still wandering. */
	protected boolean wandering() {
		if (aggroRange == 0 || onPath) {
			return false;
		}
		double dist = Math.hypot(gp.player.centerX() - centerX(), gp.player.centerY() - centerY());
		if (dist < aggroRange * gp.tileSize) {
			onPath = true;
			return false;
		}
		actionLockCounter++;
		if (actionLockCounter >= 120) {
			actionLockCounter = 0;
			String[] dirs = { "up", "down", "left", "right" };
			direction = dirs[random.nextInt(4)];
		}
		return true;
	}

	@Override
	public void damageReaction() {
		onPath = true;
	}

	/** Walks towards the player, around trees and walls, using the map's distance field. */
	protected void followPlayer() {
		if (flying || ignoreTrees) {
			direction = chaseDirection();
			return;
		}
		int ts = gp.tileSize;
		int startCol = (worldX + solidArea.x) / ts;
		int startRow = (worldY + solidArea.y) / ts;
		int pCol = gp.player.getCol();
		int pRow = gp.player.getRow();
		if (Math.abs(startCol - pCol) + Math.abs(startRow - pRow) <= 1) {
			direction = chaseDirection();
			return;
		}
		int[] next = gp.pathFinder.nextStep(startCol, startRow);
		if (next == null) {
			direction = chaseDirection();
			return;
		}

		int nextX = next[0] * ts;
		int nextY = next[1] * ts;
		int enLeftX = worldX + solidArea.x;
		int enRightX = enLeftX + solidArea.width;
		int enTopY = worldY + solidArea.y;
		int enBottomY = enTopY + solidArea.height;

		if (enTopY > nextY && enLeftX >= nextX && enRightX < nextX + ts) {
			direction = "up";
		} else if (enTopY < nextY && enLeftX >= nextX && enRightX < nextX + ts) {
			direction = "down";
		} else if (enTopY >= nextY && enBottomY < nextY + ts) {
			direction = enLeftX > nextX ? "left" : "right";
		} else if (enTopY > nextY && enLeftX > nextX) {
			direction = tileBlocked("up") ? "left" : "up";
		} else if (enTopY > nextY && enLeftX < nextX) {
			direction = tileBlocked("up") ? "right" : "up";
		} else if (enTopY < nextY && enLeftX > nextX) {
			direction = tileBlocked("down") ? "left" : "down";
		} else if (enTopY < nextY && enLeftX < nextX) {
			direction = tileBlocked("down") ? "right" : "down";
		}
	}

	/** Straight at the player; if a tile is in the way, try the other axis. */
	protected String chaseDirection() {
		int dx = gp.player.centerX() - centerX();
		int dy = gp.player.centerY() - centerY();
		String primary, secondary;
		if (Math.abs(dx) > Math.abs(dy)) {
			primary = dx > 0 ? "right" : "left";
			secondary = dy > 0 ? "down" : "up";
		} else {
			primary = dy > 0 ? "down" : "up";
			secondary = dx > 0 ? "right" : "left";
		}
		if (tileBlocked(primary) && !tileBlocked(secondary)) {
			return secondary;
		}
		return primary;
	}

	protected boolean tileBlocked(String dir) {
		String saved = direction;
		boolean savedCollision = collisionOn;
		direction = dir;
		collisionOn = false;
		gp.cChecker.checkTile(this);
		boolean blocked = collisionOn;
		direction = saved;
		collisionOn = savedCollision;
		return blocked;
	}

	@Override
	public void checkDrop() {
		int i = random.nextInt(100) + 1;
		if (i <= 40) {
			dropItem(new OBJ_Coin(gp));
		} else if (i <= 55) {
			dropItem(new OBJ_Heart(gp));
		} else if (i <= 75) {
			dropItem(new OBJ_ManaCrystal(gp));
		}
	}

	public void dropItem(SuperObject item) {
		for (int i = 0; i < gp.obj.length; i++) {
			if (gp.obj[i] == null) {
				item.worldX = centerX() - gp.tileSize / 2 + random.nextInt(17) - 8;
				item.worldY = centerY() - gp.tileSize / 2 + random.nextInt(17) - 8;
				if (item.lifetime < 0) {
					item.lifetime = 900; // 15 seconds
				}
				gp.obj[i] = item;
				return;
			}
		}
	}
}

package main;

import java.awt.Rectangle;

import entity.Entity;

public class CollisionChecker {
	private GamePanel gp;

	public CollisionChecker(GamePanel gp) {
		this.gp = gp;
	}

	/** True if this tile stops the given entity. Tiles outside the world always do. */
	public boolean isBlocked(Entity entity, int col, int row) {
		if (col < 0 || row < 0 || col >= gp.maxWorldCol || row >= gp.maxWorldRow) {
			return true;
		}
		int tileNum = gp.tileM.mapTileNum[col][row];
		if (entity != null && entity.flying) {
			// bats fly over trees and water, but not through dungeon walls
			return tileNum == TileIds.DUNGEON_WALL || tileNum == TileIds.VOID;
		}
		if (gp.tileM.tile[tileNum] == null || !gp.tileM.tile[tileNum].collision) {
			return false;
		}
		if (entity != null && entity.ignoreTrees && tileNum == TileIds.TREE) {
			return false;
		}
		return true;
	}

	public boolean isWalkable(int col, int row) {
		return !isBlocked(null, col, row);
	}

	/**
	 * Checks every tile along the leading edge of the entity's hitbox, so big
	 * entities (wider than a tile) can't slip through a gap in the middle.
	 */
	public void checkTile(Entity entity) {
		int left = entity.worldX + entity.solidArea.x;
		int top = entity.worldY + entity.solidArea.y;
		int right = left + entity.solidArea.width - 1;
		int bottom = top + entity.solidArea.height - 1;
		int ts = gp.tileSize;

		switch (entity.direction) {
		case "up":
			top -= entity.speed;
			if (top < 0 || rowBlocked(entity, top / ts, left / ts, right / ts)) entity.collisionOn = true;
			break;
		case "down":
			bottom += entity.speed;
			if (rowBlocked(entity, bottom / ts, left / ts, right / ts)) entity.collisionOn = true;
			break;
		case "left":
			left -= entity.speed;
			if (left < 0 || colBlocked(entity, left / ts, top / ts, bottom / ts)) entity.collisionOn = true;
			break;
		case "right":
			right += entity.speed;
			if (colBlocked(entity, right / ts, top / ts, bottom / ts)) entity.collisionOn = true;
			break;
		}
	}

	private boolean rowBlocked(Entity e, int row, int fromCol, int toCol) {
		for (int c = fromCol; c <= toCol; c++) {
			if (isBlocked(e, c, row)) return true;
		}
		return false;
	}

	private boolean colBlocked(Entity e, int col, int fromRow, int toRow) {
		for (int r = fromRow; r <= toRow; r++) {
			if (isBlocked(e, col, r)) return true;
		}
		return false;
	}

	/** The entity's hitbox in world coordinates, moved one step in its current direction. */
	private Rectangle movedArea(Entity entity) {
		Rectangle r = new Rectangle(entity.worldX + entity.solidArea.x, entity.worldY + entity.solidArea.y,
				entity.solidArea.width, entity.solidArea.height);
		switch (entity.direction) {
		case "up":
			r.y -= entity.speed;
			break;
		case "down":
			r.y += entity.speed;
			break;
		case "left":
			r.x -= entity.speed;
			break;
		case "right":
			r.x += entity.speed;
			break;
		}
		return r;
	}

	public int checkObject(Entity entity, boolean player) {
		int index = 999;
		Rectangle area = movedArea(entity);
		for (int i = 0; i < gp.obj.length; i++) {
			if (gp.obj[i] != null) {
				Rectangle objArea = new Rectangle(gp.obj[i].worldX + gp.obj[i].solidArea.x,
						gp.obj[i].worldY + gp.obj[i].solidArea.y, gp.obj[i].solidArea.width,
						gp.obj[i].solidArea.height);
				if (area.intersects(objArea)) {
					if (gp.obj[i].collision) {
						entity.collisionOn = true;
					}
					if (player) {
						index = i;
					}
				}
			}
		}
		return index;
	}

	public int checkEntity(Entity entity, Entity[] target) {
		int index = 999;
		Rectangle area = movedArea(entity);
		for (int i = 0; i < target.length; i++) {
			Entity t = target[i];
			if (t != null && t != entity && t.alive && !t.dying) {
				Rectangle targetArea = new Rectangle(t.worldX + t.solidArea.x, t.worldY + t.solidArea.y,
						t.solidArea.width, t.solidArea.height);
				if (area.intersects(targetArea)) {
					entity.collisionOn = true;
					index = i;
				}
			}
		}
		return index;
	}

	/** Like checkEntity, but only reports overlap (no blocking). Used for attacks. */
	public int checkHit(Rectangle area, Entity[] target) {
		for (int i = 0; i < target.length; i++) {
			Entity t = target[i];
			if (t != null && t.alive && !t.dying && !t.invincible) {
				Rectangle targetArea = new Rectangle(t.worldX + t.solidArea.x, t.worldY + t.solidArea.y,
						t.solidArea.width, t.solidArea.height);
				if (area.intersects(targetArea)) {
					return i;
				}
			}
		}
		return 999;
	}

	public boolean checkPlayer(Entity entity) {
		Rectangle area = movedArea(entity);
		Rectangle playerArea = new Rectangle(gp.player.worldX + gp.player.solidArea.x,
				gp.player.worldY + gp.player.solidArea.y, gp.player.solidArea.width, gp.player.solidArea.height);
		if (area.intersects(playerArea)) {
			entity.collisionOn = true;
			return true;
		}
		return false;
	}
}

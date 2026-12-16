package entity;

import java.awt.Rectangle;

import main.GamePanel;

public class Projectile extends Entity {
	Entity user;
	public int useCost;

	public Projectile(GamePanel gp) {
		super(gp);
		type = TYPE_PROJECTILE;
		solidArea = new Rectangle(12, 12, 24, 24);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
	}

	public void set(int worldX, int worldY, String direction, Entity user) {
		this.worldX = worldX;
		this.worldY = worldY;
		this.direction = direction;
		this.user = user;
		this.life = maxLife;
		this.alive = true;
	}

	@Override
	public void update() {
		if (user == gp.player) {
			Rectangle area = new Rectangle(worldX + solidArea.x, worldY + solidArea.y, solidArea.width,
					solidArea.height);
			int monsterIndex = gp.cChecker.checkHit(area, gp.monster);
			if (monsterIndex != 999) {
				gp.player.damageMonster(monsterIndex, direction, attack + gp.player.level / 2, 4);
				alive = false;
				return;
			}
		}

		moveInDirection(direction, speed);
		// fireballs burn out when they hit a tree, a wall or the edge of the world
		int col = Math.floorDiv(centerX(), gp.tileSize);
		int row = Math.floorDiv(centerY(), gp.tileSize);
		if (col < 0 || row < 0 || col >= gp.maxWorldCol || row >= gp.maxWorldRow) {
			alive = false;
			return;
		}
		int tileNum = gp.tileM.mapTileNum[col][row];
		if (tileNum == main.TileIds.TREE || tileNum == main.TileIds.WALL) {
			alive = false;
		}

		life--;
		if (life <= 0) {
			alive = false;
		}
		spriteCounter++;
		if (spriteCounter > 6) {
			spriteNum = (spriteNum == 1) ? 2 : 1;
			spriteCounter = 0;
		}
	}
}

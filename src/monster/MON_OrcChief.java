package monster;

import java.awt.Rectangle;

import Object.OBJ_Coin;
import Object.OBJ_Heart;
import Object.OBJ_Potion_Red;
import Object.OBJ_Sword_Iron;
import main.GamePanel;

/**
 * Boss of every fifth wave. Twice the size, smashes through trees, and every few
 * seconds stops, winds up and charges at the player.
 */
public class MON_OrcChief extends Monster {
	int chargeTimer = 0;
	int windUp = 0;
	int charging = 0;

	public MON_OrcChief(GamePanel gp) {
		super(gp);
		name = "Orc Chief";
		ignoreTrees = true;
		sizeMultiplier = 2;
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 40;
		life = maxLife;
		attack = 6;
		defense = 2;
		exp = 30;
		invincibleDuration = 15;

		solidArea = new Rectangle(12, 18, 72, 72);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		getImage();
	}

	@Override
	public void setAction() {
		if (windUp > 0) {
			// stand still and shake before charging so the player can dodge
			windUp--;
			speed = 0;
			worldX += (windUp % 4 < 2) ? 2 : -2;
			if (windUp == 0) {
				charging = 40;
				direction = chaseDirection();
			}
			return;
		}
		if (charging > 0) {
			charging--;
			speed = 6;
			return;
		}
		speed = defaultSpeed;
		followPlayer();
		chargeTimer++;
		if (chargeTimer > 240) {
			chargeTimer = 0;
			windUp = 40;
		}
	}

	@Override
	public void checkDrop() {
		for (int i = 0; i < 5; i++) {
			dropItem(new OBJ_Coin(gp));
		}
		dropItem(new OBJ_Heart(gp));
		boolean hasIronSword = false;
		for (int i = 0; i < gp.player.inventory.size(); i++) {
			if (gp.player.inventory.get(i).name.equals("Iron Sword")) hasIronSword = true;
		}
		if (hasIronSword) {
			dropItem(new OBJ_Potion_Red(gp));
		} else {
			OBJ_Sword_Iron sword = new OBJ_Sword_Iron(gp);
			dropItem(sword);
			sword.lifetime = -1; // the boss reward never vanishes
		}
	}

	public void getImage() {
		up1 = setup("/monster/boss_1", gp.tileSize * 2, gp.tileSize * 2);
		up2 = setup("/monster/boss_2", gp.tileSize * 2, gp.tileSize * 2);
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}
}

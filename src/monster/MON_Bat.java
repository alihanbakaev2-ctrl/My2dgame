package monster;

import java.awt.Rectangle;

import main.GamePanel;

/** Fast and fragile. Flies over trees and water, and flutters around unpredictably. */
public class MON_Bat extends Monster {
	public MON_Bat(GamePanel gp) {
		super(gp);
		name = "Bat";
		flying = true;
		defaultSpeed = 2;
		speed = defaultSpeed;
		maxLife = 2;
		life = maxLife;
		attack = 2;
		defense = 0;
		exp = 1;

		solidArea = new Rectangle(6, 10, 36, 28);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		getImage();
	}

	@Override
	public void setAction() {
		if (wandering()) {
			return;
		}
		actionLockCounter++;
		if (actionLockCounter >= 25) {
			actionLockCounter = 0;
			if (random.nextInt(100) < 35) {
				String[] dirs = { "up", "down", "left", "right" };
				direction = dirs[random.nextInt(4)];
			} else {
				direction = chaseDirection();
			}
		}
	}

	public void getImage() {
		up1 = setup("/monster/bat_1");
		up2 = setup("/monster/bat_2");
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}
}

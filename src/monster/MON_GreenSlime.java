package monster;

import java.awt.Rectangle;

import main.GamePanel;

public class MON_GreenSlime extends Monster {
	public MON_GreenSlime(GamePanel gp) {
		super(gp);
		name = "Green Slime";
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 3;
		life = maxLife;
		attack = 2;
		defense = 0;
		exp = 2;

		solidArea = new Rectangle(3, 18, 42, 30);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		getImage();
	}

	@Override
	public void scaleToWave(int wave) {
		super.scaleToWave(wave);
		if (wave >= 6) {
			defaultSpeed = 2;
			speed = defaultSpeed;
		}
	}

	public void getImage() {
		up1 = setup("/monster/slime_1");
		up2 = setup("/monster/slime_2");
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}
}

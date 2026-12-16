package monster;

import java.awt.Rectangle;

import main.GamePanel;

/** Slow, tough and hits hard. */
public class MON_Orc extends Monster {
	public MON_Orc(GamePanel gp) {
		super(gp);
		name = "Orc";
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 10;
		life = maxLife;
		attack = 4;
		defense = 1;
		exp = 6;

		solidArea = new Rectangle(6, 6, 36, 40);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		getImage();
	}

	public void getImage() {
		up1 = setup("/monster/orc_1");
		up2 = setup("/monster/orc_2");
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}
}

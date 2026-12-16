package Object;

import entity.Projectile;
import main.GamePanel;

public class OBJ_Fireball extends Projectile {
	public OBJ_Fireball(GamePanel gp) {
		super(gp);
		name = "Fireball";
		speed = 8;
		maxLife = 70;
		life = maxLife;
		attack = 2;
		useCost = 1;
		alive = false;
		up1 = setup("/projectile/fireball_1");
		up2 = setup("/projectile/fireball_2");
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}
}

package Object;

import entity.Projectile;
import main.GamePanel;

/** The Shadow King's magic. */
public class OBJ_DarkOrb extends Projectile {
	public OBJ_DarkOrb(GamePanel gp) {
		super(gp);
		name = "Dark Orb";
		speed = 5;
		maxLife = 120;
		life = maxLife;
		attack = 6;
		alive = false;
		up1 = setup("/projectile/orb_1");
		up2 = setup("/projectile/orb_2");
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}
}

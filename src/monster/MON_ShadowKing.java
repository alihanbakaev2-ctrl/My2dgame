package monster;

import java.awt.Rectangle;

import Object.OBJ_DarkOrb;
import entity.Projectile;
import main.GamePanel;

/**
 * Final boss, waiting on his throne at the bottom of the dungeon. He sleeps
 * until you come close, then chases you, throws dark orbs and summons bats.
 * Below half health he gets angry: faster, and he shoots three orbs at once.
 */
public class MON_ShadowKing extends Monster {
	public boolean awake = false;
	public boolean enraged = false;
	int shotCounter = 0;
	int summonCounter = 0;

	public MON_ShadowKing(GamePanel gp) {
		super(gp);
		name = "Shadow King";
		sizeMultiplier = 2;
		defaultSpeed = 1;
		speed = defaultSpeed;
		maxLife = 120;
		life = maxLife;
		attack = 8;
		defense = 3;
		exp = 100;
		invincibleDuration = 15;

		solidArea = new Rectangle(12, 18, 72, 72);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		up1 = setup("/monster/king_1", gp.tileSize * 2, gp.tileSize * 2);
		up2 = setup("/monster/king_2", gp.tileSize * 2, gp.tileSize * 2);
		down1 = up1;
		down2 = up2;
		left1 = up1;
		left2 = up2;
		right1 = up1;
		right2 = up2;
	}

	@Override
	public void setAction() {
		double dist = Math.hypot(gp.player.centerX() - centerX(), gp.player.centerY() - centerY());
		if (!awake) {
			speed = 0;
			if (dist < gp.tileSize * 7) {
				awake = true;
				gp.ui.currentDialogue = "Shadow King: So you made it this far...\nThe monsters of this island answer to me.\nCome then, and fall like the rest!";
				gp.gameState = gp.dialogueState;
			}
			return;
		}
		if (!enraged && life <= maxLife / 2) {
			enraged = true;
			defaultSpeed = 2;
			gp.ui.addMessage("The Shadow King is enraged!");
			gp.screenShake = 30;
		}
		speed = defaultSpeed;
		direction = chaseDirection();

		shotCounter++;
		if (shotCounter >= (enraged ? 70 : 110)) {
			shotCounter = 0;
			shoot(0);
			if (enraged) {
				shoot(0.35);
				shoot(-0.35);
			}
		}
		summonCounter++;
		if (summonCounter >= 600) {
			summonCounter = 0;
			summonBats(enraged ? 3 : 2);
		}
	}

	void shoot(double angleOffset) {
		Projectile orb = new OBJ_DarkOrb(gp);
		orb.setAimed(centerX() - gp.tileSize / 2, centerY() - gp.tileSize / 2, gp.player.centerX(),
				gp.player.centerY(), angleOffset, this);
		gp.projectileList.add(orb);
	}

	void summonBats(int count) {
		int alive = 0;
		for (int i = 0; i < gp.monster.length; i++) {
			if (gp.monster[i] != null && gp.monster[i].alive && gp.monster[i] != this) alive++;
		}
		for (int i = 0; i < gp.monster.length && count > 0 && alive < 6; i++) {
			if (gp.monster[i] == null) {
				MON_Bat bat = new MON_Bat(gp);
				bat.scaleToWave(6);
				bat.worldX = centerX() - gp.tileSize / 2 + random.nextInt(97) - 48;
				bat.worldY = centerY() - gp.tileSize / 2 + random.nextInt(97) - 48;
				gp.monster[i] = bat;
				count--;
				alive++;
			}
		}
		gp.ui.addMessage("The Shadow King summons bats!");
	}

	@Override
	public void checkDrop() {
	}
}

package entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.UTool;

public class Entity {
	protected GamePanel gp;
	public int worldX, worldY;
	public int speed;
	public int defaultSpeed;
	public int sprintSpeed;

	public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
	public String direction = "down";
	public int spriteCounter = 0;
	public int spriteNum = 1;
	public Rectangle solidArea = new Rectangle(0, 0, 48, 48);
	public int solidAreaDefaultX, solidAreaDefaultY;
	public boolean collisionOn = false;
	public int npcloop = 0;
	public String dialogues[] = new String[20];
	int dialogueInd = 0;

	// TYPE
	public int type;
	public static final int TYPE_PLAYER = 0;
	public static final int TYPE_NPC = 1;
	public static final int TYPE_MONSTER = 2;
	public static final int TYPE_PROJECTILE = 3;
	public String name = "";

	// MOVEMENT FLAGS
	public boolean flying = false; // ignores every tile (bats)
	public boolean ignoreTrees = false; // walks through trees (boss)
	public int sizeMultiplier = 1; // drawn bigger (boss)

	// CHARACTER STATUS
	public int maxLife;
	public int life;
	public int maxMana;
	public int mana;
	public int level;
	public int strength;
	public int dexterity;
	public int attack;
	public int defense;
	public int exp;
	public int nextLevelExp;
	public int coin;

	// STATE
	public boolean alive = true;
	public boolean dying = false;
	int dyingCounter = 0;
	public boolean invincible = false;
	public int invincibleCounter = 0;
	public int invincibleDuration = 40;
	public boolean hpBarOn = false;
	int hpBarCounter = 0;
	public boolean attacking = false;
	public int actionLockCounter = 0;
	public int shotAvailableCounter = 0;

	// KNOCKBACK
	public boolean knockBack = false;
	public String knockBackDirection = "down";
	int knockBackCounter = 0;
	public int knockBackPower = 0;
	int flashCounter = 0;

	public Entity(GamePanel gp) {
		this.gp = gp;
	}

	public int centerX() {
		return worldX + solidArea.x + solidArea.width / 2;
	}

	public int centerY() {
		return worldY + solidArea.y + solidArea.height / 2;
	}

	public int getCol() {
		return Math.max(0, Math.min(gp.maxWorldCol - 1, centerX() / gp.tileSize));
	}

	public int getRow() {
		return Math.max(0, Math.min(gp.maxWorldRow - 1, centerY() / gp.tileSize));
	}

	public void setAction() {}
	public void damageReaction() {}
	public void checkDrop() {}

	public void speak() {
		if (dialogues[dialogueInd] == null) {
			dialogueInd = 0;
		}
		gp.ui.currentDialogue = dialogues[dialogueInd];
		dialogueInd++;
		switch (gp.player.direction) {
		case "up":
			direction = "down";
			break;
		case "down":
			direction = "up";
			break;
		case "left":
			direction = "right";
			break;
		case "right":
			direction = "left";
			break;
		}
	}

	/** Runs every collision check that applies to this entity for its current direction and speed. */
	public void checkCollision() {
		collisionOn = false;
		gp.cChecker.checkTile(this);
		gp.cChecker.checkObject(this, false);
		gp.cChecker.checkEntity(this, gp.npc);
		boolean contactPlayer = gp.cChecker.checkPlayer(this);
		if (type == TYPE_MONSTER && contactPlayer) {
			damagePlayer(attack);
		}
	}

	public void moveInDirection(String dir, int amount) {
		switch (dir) {
		case "up":
			worldY -= amount;
			break;
		case "down":
			worldY += amount;
			break;
		case "left":
			worldX -= amount;
			break;
		case "right":
			worldX += amount;
			break;
		}
	}

	public void update() {
		if (knockBack) {
			String original = direction;
			int originalSpeed = speed;
			direction = knockBackDirection;
			speed = knockBackPower;
			checkCollision();
			if (collisionOn) {
				knockBack = false;
				knockBackCounter = 0;
			} else {
				moveInDirection(direction, speed);
			}
			direction = original;
			speed = originalSpeed;
			knockBackCounter++;
			if (knockBackCounter >= 8) {
				knockBack = false;
				knockBackCounter = 0;
			}
		} else {
			setAction();
			checkCollision();
			if (!collisionOn) {
				moveInDirection(direction, speed);
			}
		}
		clampToWorld();

		spriteCounter++;
		if (spriteCounter > 12) {
			spriteNum = (spriteNum == 1) ? 2 : 1;
			spriteCounter = 0;
		}

		if (invincible) {
			invincibleCounter++;
			if (invincibleCounter > invincibleDuration) {
				invincible = false;
				invincibleCounter = 0;
			}
		}
		if (shotAvailableCounter > 0) {
			shotAvailableCounter--;
		}
	}

	public void clampToWorld() {
		int maxX = gp.worldWidth - solidArea.x - solidArea.width - 1;
		int maxY = gp.worldHeight - solidArea.y - solidArea.height - 1;
		worldX = Math.max(-solidArea.x, Math.min(maxX, worldX));
		worldY = Math.max(-solidArea.y, Math.min(maxY, worldY));
	}

	public void damagePlayer(int attack) {
		Player p = gp.player;
		if (!p.invincible && p.alive) {
			int damage = Math.max(1, attack - p.defense);
			p.life -= damage;
			p.invincible = true;
			gp.ui.addFloatingText("-" + damage, p.centerX(), p.worldY, new Color(255, 80, 80));
			gp.screenShake = 10;
			p.knockBack = true;
			p.knockBackPower = 6;
			p.knockBackDirection = directionTowards(p);
		}
	}

	/** Direction (one of four) from this entity's centre to the target's centre. */
	public String directionTowards(Entity target) {
		int dx = target.centerX() - centerX();
		int dy = target.centerY() - centerY();
		if (Math.abs(dx) > Math.abs(dy)) {
			return dx > 0 ? "right" : "left";
		}
		return dy > 0 ? "down" : "up";
	}

	public BufferedImage currentImage() {
		switch (direction) {
		case "up":
			return spriteNum == 1 ? up1 : up2;
		case "down":
			return spriteNum == 1 ? down1 : down2;
		case "left":
			return spriteNum == 1 ? left1 : left2;
		case "right":
			return spriteNum == 1 ? right1 : right2;
		}
		return down1;
	}

	public boolean isOnScreen() {
		int size = gp.tileSize * sizeMultiplier;
		return worldX + size > gp.player.worldX - gp.player.screenX
				&& worldX - size < gp.player.worldX + gp.player.screenX + gp.tileSize
				&& worldY + size > gp.player.worldY - gp.player.screenY
				&& worldY - size < gp.player.worldY + gp.player.screenY + gp.tileSize;
	}

	public void draw(Graphics2D g2) {
		if (!isOnScreen()) {
			return;
		}
		int screenX = gp.toScreenX(worldX);
		int screenY = gp.toScreenY(worldY);
		int size = gp.tileSize * sizeMultiplier;

		// monster HP bar
		if (type == TYPE_MONSTER && (hpBarOn || sizeMultiplier > 1) && !dying) {
			double oneScale = (double) size / maxLife;
			double hpBarValue = oneScale * Math.max(0, life);
			g2.setColor(new Color(35, 35, 35));
			g2.fillRect(screenX - 1, screenY - 16, size + 2, 12);
			g2.setColor(new Color(255, 0, 30));
			g2.fillRect(screenX, screenY - 15, (int) hpBarValue, 10);
			hpBarCounter++;
			if (hpBarCounter > 600) {
				hpBarCounter = 0;
				hpBarOn = false;
			}
		}

		if (invincible && type != TYPE_PLAYER) {
			hpBarOn = true;
			hpBarCounter = 0;
			changeAlpha(g2, 0.4f);
		}
		if (dying) {
			dyingAnimation(g2);
		}
		g2.drawImage(currentImage(), screenX, screenY, size, size, null);
		changeAlpha(g2, 1f);
	}

	/** Called every frame while the death animation plays. */
	public void updateDying() {
		dyingCounter++;
		if (dyingCounter > 40) {
			alive = false;
		}
	}

	void dyingAnimation(Graphics2D g2) {
		boolean visible = (dyingCounter / 5) % 2 == 1;
		changeAlpha(g2, visible ? 1f : 0f);
	}

	public void changeAlpha(Graphics2D g2, float alpha) {
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
	}

	public BufferedImage setup(String imagePath) {
		return setup(imagePath, gp.tileSize, gp.tileSize);
	}

	public BufferedImage setup(String imagePath, int width, int height) {
		UTool uTool = new UTool();
		BufferedImage image = null;
		try {
			image = ImageIO.read(getClass().getResourceAsStream(imagePath + ".png"));
			image = uTool.scaleImage(image, width, height);
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("Missing image: " + imagePath);
		}
		return image;
	}
}

package entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.util.ArrayList;

import Object.OBJ_Fireball;
import Object.OBJ_Potion_Red;
import Object.OBJ_Shield_Wood;
import Object.OBJ_Sword_Normal;
import Object.SuperObject;
import main.GamePanel;
import main.KeyHandler;

public class Player extends Entity {
	KeyHandler keyH;

	public final int screenX;
	public final int screenY;

	public int baseSpeed;
	public int score;
	public int kills;

	public ArrayList<SuperObject> inventory = new ArrayList<>();
	public final int maxInventorySize = 20;
	public SuperObject currentWeapon;
	public SuperObject currentShield;
	public SuperObject currentLight;
	public Projectile projectile;

	int attackCounter = 0;
	final int attackWindup = 5;
	final int attackDuration = 20;
	int manaRegenCounter = 0;

	public Player(GamePanel gp, KeyHandler keyH) {
		super(gp);
		this.keyH = keyH;
		type = TYPE_PLAYER;
		name = "Player";

		screenX = gp.screenWidth / 2 - gp.tileSize / 2;
		screenY = gp.screenHeight / 2 - gp.tileSize / 2;

		solidArea = new Rectangle();
		solidArea.x = 8;
		solidArea.y = 16;
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		solidArea.width = 32;
		solidArea.height = 32;
		invincibleDuration = 60;

		setDefaultValues();
		getPlayerImage();
	}

	public void setDefaultValues() {
		worldX = gp.tileSize * 23;
		worldY = gp.tileSize * 21;
		baseSpeed = 4;
		speed = baseSpeed;
		sprintSpeed = 6;
		direction = "down";

		// PLAYER STATUS
		level = 1;
		maxLife = 6;
		life = maxLife;
		maxMana = 4;
		mana = maxMana;
		strength = 1; // more strength = more damage
		dexterity = 1; // more dexterity = less damage taken
		exp = 0;
		nextLevelExp = 5;
		coin = 0;
		score = 0;
		kills = 0;
		alive = true;
		dying = false;
		invincible = false;
		invincibleCounter = 0;
		knockBack = false;
		attacking = false;
		attackCounter = 0;
		shotAvailableCounter = 0;

		currentWeapon = new OBJ_Sword_Normal(gp);
		currentShield = new OBJ_Shield_Wood(gp);
		currentLight = null;
		projectile = new OBJ_Fireball(gp);
		attack = getAttack();
		defense = getDefense();

		inventory.clear();
		inventory.add(currentWeapon);
		inventory.add(currentShield);
		inventory.add(new OBJ_Potion_Red(gp));
	}

	public int getAttack() {
		return strength * currentWeapon.attackValue;
	}

	public int getDefense() {
		return dexterity * currentShield.defenseValue;
	}

	public void getPlayerImage() {
		up1 = setup("/player/boy_up_1");
		up2 = setup("/player/boy_up_2");
		down1 = setup("/player/boy_down_1");
		down2 = setup("/player/boy_down_2");
		left1 = setup("/player/boy_left_1");
		left2 = setup("/player/boy_left_2");
		right1 = setup("/player/boy_right_1");
		right2 = setup("/player/boy_right_2");
	}

	@Override
	public void update() {
		if (knockBack) {
			updateKnockBack();
		} else if (attacking) {
			attacking();
		} else {
			if (keyH.enterPressed) {
				// Enter talks to an NPC you're facing, otherwise it swings the sword
				int npcIndex = facingNpc();
				if (gp.eHandler.tryPond()) {
					// drank from the pond
				} else if (npcIndex != 999) {
					gp.gameState = gp.dialogueState;
					gp.npc[npcIndex].speak();
				} else {
					attacking = true;
				}
				keyH.enterPressed = false;
			} else if (keyH.attackPressed) {
				attacking = true;
				keyH.attackPressed = false;
			}

			if (!attacking && (keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed)) {
				speed = keyH.shiftPressed ? sprintSpeed : baseSpeed;
				if (keyH.upPressed) direction = "up";
				if (keyH.downPressed) direction = "down";
				if (keyH.leftPressed) direction = "left";
				if (keyH.rightPressed) direction = "right";

				collisionOn = false;
				gp.cChecker.checkTile(this);
				int objIndex = gp.cChecker.checkObject(this, true);
				touchObject(objIndex);
				gp.cChecker.checkEntity(this, gp.npc);
				int monsterIndex = gp.cChecker.checkEntity(this, gp.monster);
				contactMonster(monsterIndex);

				if (!collisionOn) {
					moveInDirection(direction, speed);
				}

				spriteCounter++;
				if (spriteCounter > 10) {
					spriteNum = (spriteNum == 1) ? 2 : 1;
					spriteCounter = 0;
				}
			}
		}

		if (keyH.shotPressed && !projectile.alive && shotAvailableCounter == 0) {
			if (mana >= projectile.useCost) {
				projectile.set(worldX, worldY, direction, this);
				mana -= projectile.useCost;
				gp.projectileList.add(projectile);
				// a fresh fireball object so several can be on screen at once
				projectile = new OBJ_Fireball(gp);
				shotAvailableCounter = 30;
			} else {
				gp.ui.addMessage("Not enough mana!");
				shotAvailableCounter = 30;
			}
		}

		pickUpNearbyItems();
		clampToWorld();

		manaRegenCounter++;
		if (manaRegenCounter >= 600) {
			manaRegenCounter = 0;
			if (mana < maxMana) mana++;
		}
		if (shotAvailableCounter > 0) {
			shotAvailableCounter--;
		}
		if (invincible) {
			invincibleCounter++;
			if (invincibleCounter > invincibleDuration) {
				invincible = false;
				invincibleCounter = 0;
			}
		}
		if (life > maxLife) life = maxLife;
		if (mana > maxMana) mana = maxMana;
	}

	void updateKnockBack() {
		String original = direction;
		direction = knockBackDirection;
		speed = knockBackPower;
		collisionOn = false;
		gp.cChecker.checkTile(this);
		gp.cChecker.checkObject(this, false);
		gp.cChecker.checkEntity(this, gp.npc);
		if (!collisionOn) {
			moveInDirection(direction, speed);
		}
		direction = original;
		speed = baseSpeed;
		knockBackCounter++;
		if (knockBackCounter >= 8 || collisionOn) {
			knockBack = false;
			knockBackCounter = 0;
		}
	}

	int facingNpc() {
		int savedSpeed = speed;
		speed = gp.tileSize / 2;
		boolean savedCollision = collisionOn;
		int index = gp.cChecker.checkEntity(this, gp.npc);
		collisionOn = savedCollision;
		speed = savedSpeed;
		return index;
	}

	/** The area the sword covers this frame, in world coordinates. */
	public Rectangle getAttackArea() {
		int reach = currentWeapon.value;
		int width = gp.tileSize;
		int left = worldX + solidArea.x;
		int top = worldY + solidArea.y;
		int right = left + solidArea.width;
		int bottom = top + solidArea.height;
		int cx = centerX();
		int cy = centerY();
		switch (direction) {
		case "up":
			return new Rectangle(cx - width / 2, top - reach, width, reach + 8);
		case "down":
			return new Rectangle(cx - width / 2, bottom - 8, width, reach + 8);
		case "left":
			return new Rectangle(left - reach, cy - width / 2, reach + 8, width);
		default:
			return new Rectangle(right - 8, cy - width / 2, reach + 8, width);
		}
	}

	void attacking() {
		attackCounter++;
		if (attackCounter <= attackWindup) {
			spriteNum = 1;
		} else if (attackCounter <= attackDuration) {
			spriteNum = 2;
			// every monster inside the swing gets hit (each one only once, thanks to their invincibility)
			Rectangle area = getAttackArea();
			for (int i = 0; i < gp.monster.length; i++) {
				Entity m = gp.monster[i];
				if (m != null && m.alive && !m.dying && !m.invincible) {
					Rectangle mArea = new Rectangle(m.worldX + m.solidArea.x, m.worldY + m.solidArea.y,
							m.solidArea.width, m.solidArea.height);
					if (area.intersects(mArea)) {
						damageMonster(i, direction, attack, 10);
					}
				}
			}
		} else {
			attacking = false;
			attackCounter = 0;
			spriteNum = 1;
		}
	}

	public void damageMonster(int i, String hitDirection, int attackPower, int knockBackPower) {
		Entity m = gp.monster[i];
		if (m == null || m.invincible || m.dying) {
			return;
		}
		int damage = Math.max(1, attackPower - m.defense);
		m.life -= damage;
		m.invincible = true;
		m.hpBarOn = true;
		m.damageReaction();
		gp.ui.addFloatingText(String.valueOf(damage), m.centerX(), m.worldY, Color.white);
		if (knockBackPower > 0) {
			m.knockBack = true;
			m.knockBackDirection = hitDirection;
			m.knockBackPower = m.sizeMultiplier > 1 ? knockBackPower / 3 : knockBackPower;
		}

		if (m.life <= 0) {
			m.dying = true;
			kills++;
			exp += m.exp;
			score += m.exp * 10;
			gp.ui.addFloatingText("+" + m.exp + " EXP", m.centerX(), m.worldY - 20, new Color(120, 255, 120));
			m.checkDrop();
			gp.waveM.onMonsterKilled(m);
			if (m instanceof monster.MON_OrcChief && !gp.dungeonUnlocked) {
				gp.unlockDungeon(true);
			}
			if (m instanceof monster.MON_ShadowKing) {
				gp.onFinalBossDefeated();
			}
			checkLevelUp();
		}
	}

	public void checkLevelUp() {
		while (exp >= nextLevelExp) {
			exp -= nextLevelExp;
			nextLevelExp = (int) (nextLevelExp * 1.6) + 2;
			level++;
			maxLife += 2;
			life = Math.min(maxLife, life + 2);
			strength++;
			dexterity++;
			maxMana++;
			mana = maxMana;
			attack = getAttack();
			defense = getDefense();
			gp.playSE(1);
			gp.ui.addMessage("Level up! You are level " + level + " now!");
			gp.ui.addFloatingText("LEVEL UP!", centerX(), worldY - 40, new Color(255, 230, 80));
		}
	}

	void contactMonster(int i) {
		if (i != 999) {
			Entity m = gp.monster[i];
			if (!m.dying) {
				m.damagePlayer(m.attack);
			}
		}
	}

	/** Bumping into world objects (door, chest) and items you carry (key, swords...). */
	void touchObject(int i) {
		if (i == 999 || gp.obj[i] == null) {
			return;
		}
		SuperObject o = gp.obj[i];
		if (o.type == SuperObject.TYPE_WORLD) {
			o.interact(gp, this, i);
		}
	}

	/** Coins, hearts, mana and loot get picked up on touch, and drift towards you when you're close. */
	void pickUpNearbyItems() {
		Rectangle me = new Rectangle(worldX + solidArea.x, worldY + solidArea.y, solidArea.width, solidArea.height);
		for (int i = 0; i < gp.obj.length; i++) {
			SuperObject o = gp.obj[i];
			if (o == null || o.type == SuperObject.TYPE_WORLD) {
				continue;
			}
			if (o.lifetime > 0) {
				int dx = centerX() - (o.worldX + gp.tileSize / 2);
				int dy = centerY() - (o.worldY + gp.tileSize / 2);
				double dist = Math.sqrt(dx * dx + dy * dy);
				if (dist < gp.tileSize * 2 && dist > 1) {
					o.worldX += (int) Math.round(dx / dist * 3);
					o.worldY += (int) Math.round(dy / dist * 3);
				}
			}
			Rectangle area = new Rectangle(o.worldX + 8, o.worldY + 8, gp.tileSize - 16, gp.tileSize - 16);
			if (!me.intersects(area)) {
				continue;
			}
			if (o.type == SuperObject.TYPE_PICKUP) {
				o.use(gp, this);
				gp.playSE(1);
				gp.obj[i] = null;
			} else if (canObtain()) {
				inventory.add(o);
				gp.playSE(1);
				gp.ui.addMessage("You got a " + o.name + "!");
				gp.obj[i] = null;
			} else {
				gp.ui.addMessage("Your inventory is full.");
			}
		}
	}

	public boolean canObtain() {
		return inventory.size() < maxInventorySize;
	}

	public boolean isEquipped(SuperObject item) {
		return item == currentWeapon || item == currentShield || item == currentLight;
	}

	public boolean removeItem(String itemName) {
		for (int i = 0; i < inventory.size(); i++) {
			if (inventory.get(i).name.equals(itemName) && !isEquipped(inventory.get(i))) {
				inventory.remove(i);
				return true;
			}
		}
		return false;
	}

	public void selectItem() {
		int itemIndex = gp.ui.getItemIndexOnSlot();
		if (itemIndex >= inventory.size()) {
			return;
		}
		SuperObject item = inventory.get(itemIndex);
		switch (item.type) {
		case SuperObject.TYPE_SWORD:
			currentWeapon = item;
			attack = getAttack();
			gp.ui.addMessage("Equipped the " + item.name + ".");
			break;
		case SuperObject.TYPE_SHIELD:
			currentShield = item;
			defense = getDefense();
			gp.ui.addMessage("Equipped the " + item.name + ".");
			break;
		case SuperObject.TYPE_CONSUMABLE:
			if (item.use(gp, this)) {
				inventory.remove(itemIndex);
			}
			break;
		case SuperObject.TYPE_LIGHT:
			if (currentLight == item) {
				currentLight = null;
				gp.ui.addMessage("You put the " + item.name + " away.");
			} else {
				currentLight = item;
				gp.ui.addMessage("You light the " + item.name + ".");
			}
			break;
		case SuperObject.TYPE_KEY:
			gp.ui.addMessage("Walk into a door to use the key.");
			break;
		}
	}

	@Override
	public void draw(Graphics2D g2) {
		if (invincible && (invincibleCounter / 4) % 2 == 0) {
			changeAlpha(g2, 0.35f);
		}
		if (attacking && spriteNum == 2) {
			drawSwordSwing(g2);
		}
		g2.drawImage(currentImage(), screenX, screenY, gp.tileSize, gp.tileSize, null);
		changeAlpha(g2, 1f);
	}

	/** Draws the sword sweeping through an arc in front of the player. */
	void drawSwordSwing(Graphics2D g2) {
		int cx = screenX + gp.tileSize / 2;
		int cy = screenY + gp.tileSize / 2 + 4;
		int reach = currentWeapon.value + 12;
		double baseAngle;
		switch (direction) {
		case "up":
			baseAngle = 90;
			break;
		case "left":
			baseAngle = 180;
			break;
		case "right":
			baseAngle = 0;
			break;
		default:
			baseAngle = 270;
			break;
		}
		double progress = (attackCounter - attackWindup) / (double) (attackDuration - attackWindup);
		double angle = baseAngle + 60 - 120 * progress;

		// swoosh trail
		g2.setColor(new Color(255, 255, 255, 90));
		g2.setStroke(new BasicStroke(10));
		g2.draw(new Arc2D.Double(cx - reach, cy - reach, reach * 2, reach * 2, angle, 120 * progress, Arc2D.OPEN));

		// blade
		double rad = Math.toRadians(angle);
		int tipX = cx + (int) (Math.cos(rad) * reach);
		int tipY = cy - (int) (Math.sin(rad) * reach);
		int hiltX = cx + (int) (Math.cos(rad) * 12);
		int hiltY = cy - (int) (Math.sin(rad) * 12);
		boolean iron = currentWeapon.attackValue > 1;
		g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(Color.black);
		g2.drawLine(hiltX, hiltY, tipX, tipY);
		g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(iron ? new Color(140, 200, 255) : new Color(210, 210, 220));
		g2.drawLine(hiltX, hiltY, tipX, tipY);
		g2.setColor(new Color(150, 100, 40));
		g2.fillOval(hiltX - 4, hiltY - 4, 8, 8);
		g2.setStroke(new BasicStroke(1));
	}
}

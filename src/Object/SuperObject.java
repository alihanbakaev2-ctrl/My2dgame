package Object;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import entity.Player;
import main.GamePanel;
import main.UTool;

public class SuperObject {
	public BufferedImage image, image2, image3;
	public String name;
	public String description = "";
	public boolean collision = false;
	public int worldX, worldY;
	public Rectangle solidArea = new Rectangle(0, 0, 48, 48);
	UTool uTool = new UTool();
	public int solidAreaDefaultX = 0;
	public int solidAreaDefaultY = 0;

	// ITEM TYPES
	public int type = TYPE_WORLD;
	public static final int TYPE_WORLD = 0; // door, chest: something you bump into
	public static final int TYPE_PICKUP = 1; // coin, heart, mana: used the moment you touch it
	public static final int TYPE_SWORD = 2;
	public static final int TYPE_SHIELD = 3;
	public static final int TYPE_CONSUMABLE = 4;
	public static final int TYPE_KEY = 5;
	public static final int TYPE_LIGHT = 6;

	public int attackValue;
	public int defenseValue;
	public int value;
	/** Coins the merchant asks for it. You get half back when selling. */
	public int price;
	public int lightRadius;

	/** Frames until a dropped item disappears. -1 means it stays forever. */
	public int lifetime = -1;
	int bobCounter = 0;

	protected BufferedImage load(String path, GamePanel gp) {
		try {
			BufferedImage img = ImageIO.read(getClass().getResourceAsStream(path));
			return uTool.scaleImage(img, gp.tileSize, gp.tileSize);
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("Missing image: " + path);
			return null;
		}
	}

	/** Called when the player picks up (TYPE_PICKUP) or uses (TYPE_CONSUMABLE) this item. Returns true if it was used up. */
	public boolean use(GamePanel gp, Player player) {
		return false;
	}

	/** Called when the player walks into a TYPE_WORLD object. */
	public void interact(GamePanel gp, Player player, int index) {
	}

	public void update() {
		bobCounter++;
		if (lifetime > 0) {
			lifetime--;
		}
	}

	public boolean expired() {
		return lifetime == 0;
	}

	public void draw(Graphics g, GamePanel gp) {
		int screenX = gp.toScreenX(worldX);
		int screenY = gp.toScreenY(worldY);
		if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX
				&& worldX - gp.tileSize < gp.player.worldX + gp.player.screenX + gp.tileSize
				&& worldY + gp.tileSize > gp.player.worldY - gp.player.screenY
				&& worldY - gp.tileSize < gp.player.worldY + gp.player.screenY + gp.tileSize) {
			Graphics2D g2 = (Graphics2D) g;
			if (lifetime > 0) {
				// dropped items bob up and down, and blink when about to vanish
				screenY += (int) (Math.sin(bobCounter / 8.0) * 3);
				if (lifetime < 180 && (lifetime / 8) % 2 == 0) {
					g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
				}
			}
			g2.drawImage(image, screenX, screenY, gp.tileSize, gp.tileSize, null);
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
		}
	}
}

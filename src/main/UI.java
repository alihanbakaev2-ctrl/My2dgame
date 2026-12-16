package main;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Object.OBJ_Coin;
import Object.OBJ_Heart;
import Object.OBJ_ManaCrystal;
import Object.SuperObject;

public class UI {
	GamePanel gp;
	Graphics2D g2;
	Font fontan;

	BufferedImage background;
	BufferedImage heart_full, heart_half, heart_blank;
	BufferedImage crystal, coinImage;

	public String currentDialogue = "";
	public int commandNum = 0;
	public int titleScreenState = 0; // 0 = menu, 1 = controls
	public int slotCol = 0;
	public int slotRow = 0;
	public int npcSlotCol = 0;
	public int npcSlotRow = 0;
	public int subState = 0;
	public entity.NPC_Merchant tradeNpc;
	int endingCounter = 0;
	public int highScore = 0;
	boolean newHighScore = false;

	ArrayList<String> messages = new ArrayList<>();
	ArrayList<Integer> messageCounters = new ArrayList<>();
	ArrayList<FloatingText> floatingTexts = new ArrayList<>();

	static class FloatingText {
		String text;
		int worldX, worldY;
		Color color;
		int counter = 0;

		FloatingText(String text, int worldX, int worldY, Color color) {
			this.text = text;
			this.worldX = worldX;
			this.worldY = worldY;
			this.color = color;
		}
	}

	public UI(GamePanel gp) {
		this.gp = gp;
		try {
			background = ImageIO.read(getClass().getResourceAsStream("/tiles/background.png"));
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("Missing title background");
		}
		fontan = new Font("Georgia", Font.PLAIN, 40);

		SuperObject heart = new OBJ_Heart(gp);
		heart_full = heart.image;
		heart_half = heart.image2;
		heart_blank = heart.image3;
		crystal = new OBJ_ManaCrystal(gp).image;
		coinImage = new OBJ_Coin(gp).image;
	}

	public void clear() {
		messages.clear();
		messageCounters.clear();
		floatingTexts.clear();
		slotCol = 0;
		slotRow = 0;
		npcSlotCol = 0;
		npcSlotRow = 0;
		subState = 0;
		endingCounter = 0;
		newHighScore = false;
	}

	public void addMessage(String text) {
		// don't stack the same message ("It's locked...") every frame
		if (!messages.isEmpty() && messages.get(messages.size() - 1).equals(text)) {
			messageCounters.set(messages.size() - 1, 0);
			return;
		}
		messages.add(text);
		messageCounters.add(0);
		if (messages.size() > 6) {
			messages.remove(0);
			messageCounters.remove(0);
		}
	}

	public void addFloatingText(String text, int worldX, int worldY, Color color) {
		floatingTexts.add(new FloatingText(text, worldX, worldY, color));
	}

	public void onGameOver() {
		if (gp.player.score > highScore) {
			highScore = gp.player.score;
			newHighScore = true;
		} else {
			newHighScore = false;
		}
	}

	public void draw(Graphics2D g2) {
		this.g2 = g2;
		g2.setFont(fontan);
		g2.setColor(Color.white);

		if (gp.gameState == gp.titleState) {
			drawTitleScreen();
			return;
		}
		if (gp.gameState == gp.endingState) {
			drawEndingScreen();
			return;
		}
		drawPlayerLife();
		drawHud();
		drawBossBar();
		drawMessages();
		drawWaveBanner();

		if (gp.gameState == gp.transitionState) {
			drawTransition();
		}
		if (gp.gameState == gp.optionsState) {
			drawOptionsScreen();
		}
		if (gp.gameState == gp.tradeState) {
			drawTradeScreen();
		}

		if (gp.gameState == gp.pauseState) {
			drawPausedScreen();
		}
		if (gp.gameState == gp.dialogueState) {
			drawDialogueScreen();
		}
		if (gp.gameState == gp.characterState) {
			drawCharacterScreen();
			drawInventory(gp.player.inventory, true, gp.tileSize * 9, gp.tileSize, true);
		}
		if (gp.gameState == gp.gameOverState) {
			drawGameOverScreen();
		}
	}

	/** Where the hearts and mana end, so messages can start below them. */
	int hudBottom = 0;

	public void drawPlayerLife() {
		// hearts wrap onto a second row after 8, and shrink once you have lots of them
		final int perRow = 8;
		int hearts = gp.player.maxLife / 2;
		int size = hearts > perRow * 2 ? 32 : gp.tileSize;
		int startX = gp.tileSize / 2;
		int startY = gp.tileSize / 2;
		for (int h = 0; h < hearts; h++) {
			int hx = startX + (h % perRow) * size;
			int hy = startY + (h / perRow) * size;
			BufferedImage img = heart_blank;
			if (gp.player.life >= h * 2 + 2) {
				img = heart_full;
			} else if (gp.player.life == h * 2 + 1) {
				img = heart_half;
			}
			g2.drawImage(img, hx, hy, size, size, null);
		}
		int rows = (hearts + perRow - 1) / perRow;
		int x = gp.tileSize / 2 - 5;
		int y = startY + rows * size + 4;
		int i;
		for (i = 0; i < gp.player.maxMana; i++) {
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, i < gp.player.mana ? 1f : 0.25f));
			g2.drawImage(crystal, x, y, 36, 36, null);
			x += 30;
		}
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
		hudBottom = y + 36;
	}

	void drawHud() {
		// right side: wave, score and level
		g2.setFont(fontan.deriveFont(Font.BOLD, 24F));
		int x = gp.screenWidth - gp.tileSize * 4;
		int y = gp.tileSize;
		String waveText;
		if (gp.currentMap == 0) {
			waveText = "Wave " + Math.max(1, gp.waveM.wave);
			if (gp.waveM.waveActive) {
				waveText += "  (" + gp.waveM.remaining + " left)";
			}
		} else {
			String[] names = { "", "Merchant's Hut", "Dungeon B1", "Throne Room" };
			waveText = names[gp.currentMap];
		}
		drawShadowText(waveText, x - 40, y);
		drawShadowText("Score " + gp.player.score, x - 40, y + 30);

		g2.drawImage(coinImage, x - 48, y + 34, 36, 36, null);
		drawShadowText("" + gp.player.coin, x - 8, y + 60);

		// level + exp bar along the bottom
		int barWidth = gp.tileSize * 6;
		int barX = gp.screenWidth / 2 - barWidth / 2;
		int barY = gp.screenHeight - 24;
		g2.setColor(new Color(0, 0, 0, 160));
		g2.fillRoundRect(barX - 2, barY - 2, barWidth + 4, 14, 8, 8);
		g2.setColor(new Color(110, 230, 110));
		int filled = (int) (barWidth * Math.min(1.0, (double) gp.player.exp / gp.player.nextLevelExp));
		g2.fillRoundRect(barX, barY, filled, 10, 6, 6);
		g2.setFont(fontan.deriveFont(Font.BOLD, 18F));
		drawShadowText("Lv " + gp.player.level, barX - 50, barY + 11);

		g2.setFont(fontan.deriveFont(Font.BOLD, 18F));
		if (gp.currentMap == 0) {
			drawShadowText(gp.lighting.timeOfDay(), gp.screenWidth - gp.tileSize * 2, gp.screenHeight - 14);
		}

		// next-wave countdown
		if (gp.currentMap == 0 && !gp.waveM.waveActive && gp.waveM.intermission > 0 && gp.waveM.bannerCounter == 0) {
			g2.setFont(fontan.deriveFont(Font.BOLD, 22F));
			String text = "Next wave in " + (gp.waveM.intermission / 60 + 1) + "...";
			drawShadowText(text, getX(text), gp.tileSize * 2);
		}
	}

	void drawShadowText(String text, int x, int y) {
		g2.setColor(Color.black);
		g2.drawString(text, x + 2, y + 2);
		g2.setColor(Color.white);
		g2.drawString(text, x, y);
	}

	void drawMessages() {
		int x = gp.tileSize / 2;
		int y = Math.max(gp.tileSize * 3, hudBottom + 30);
		g2.setFont(fontan.deriveFont(Font.BOLD, 20F));
		for (int i = 0; i < messages.size(); i++) {
			drawShadowText(messages.get(i), x, y);
			y += 28;
		}
	}

	/** Ages messages and floating texts. Called once per game frame. */
	public void update() {
		for (int i = messages.size() - 1; i >= 0; i--) {
			int counter = messageCounters.get(i) + 1;
			messageCounters.set(i, counter);
			if (counter > 180) {
				messages.remove(i);
				messageCounters.remove(i);
			}
		}
		for (int i = floatingTexts.size() - 1; i >= 0; i--) {
			FloatingText ft = floatingTexts.get(i);
			ft.counter++;
			if (ft.counter >= 60) {
				floatingTexts.remove(i);
			}
		}
	}

	/** Damage numbers and "+EXP" text that float up from where they happened. Drawn in world space. */
	public void drawFloatingTexts(Graphics2D g2) {
		g2.setFont(fontan.deriveFont(Font.BOLD, 22F));
		for (int i = floatingTexts.size() - 1; i >= 0; i--) {
			FloatingText ft = floatingTexts.get(i);
			int screenX = gp.toScreenX(ft.worldX) - g2.getFontMetrics().stringWidth(ft.text) / 2;
			int screenY = gp.toScreenY(ft.worldY) - ft.counter / 2;
			float alpha = Math.max(0f, 1f - ft.counter / 60f);
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			g2.setColor(Color.black);
			g2.drawString(ft.text, screenX + 2, screenY + 2);
			g2.setColor(ft.color);
			g2.drawString(ft.text, screenX, screenY);
		}
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}

	void drawWaveBanner() {
		if (gp.waveM.bannerCounter <= 0) {
			return;
		}
		float alpha = Math.min(1f, gp.waveM.bannerCounter / 30f);
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		g2.setFont(fontan.deriveFont(Font.BOLD, 64F));
		String text = gp.waveM.bannerText;
		int x = getX(text);
		int y = gp.tileSize * 4;
		g2.setColor(Color.black);
		g2.drawString(text, x + 4, y + 4);
		g2.setColor(text.contains("BOSS") ? new Color(255, 80, 60) : new Color(255, 200, 60));
		g2.drawString(text, x, y);
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}

	public void drawTitleScreen() {
		if (background != null) {
			g2.drawImage(background, 0, 0, gp.screenWidth, gp.screenHeight, null);
		}
		g2.setColor(new Color(0, 0, 0, 160));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

		if (titleScreenState == 1) {
			drawControlsScreen();
			return;
		}

		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 96F));
		String text = "Gravity Falls";
		int x = getX(text);
		int y = gp.tileSize * 3;

		g2.setColor(new Color(255, 140, 0));
		g2.drawString(text, x + 5, y + 5);
		g2.setColor(new Color(0, 100, 100));
		g2.drawString(text, x, y);

		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28F));
		String sub = "Survive the monster waves!";
		g2.setColor(Color.white);
		g2.drawString(sub, getX(sub), y + gp.tileSize);

		// MENU
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 36F));
		String[] options = { "NEW GAME", "LOAD GAME", "CONTROLS", "QUIT" };
		int yStart = y + gp.tileSize * 3 + 20;
		for (int i = 0; i < options.length; i++) {
			String option = options[i];
			int xPos = getX(option);
			int yPos = yStart + (i * gp.tileSize);
			g2.setColor(commandNum == i ? Color.white : new Color(100, 100, 100));
			g2.drawString(option, xPos, yPos);
			if (commandNum == i) {
				g2.drawString(">", xPos - gp.tileSize, yPos);
			}
		}
		if (highScore > 0) {
			g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 24F));
			String hs = "High score: " + highScore;
			g2.setColor(new Color(255, 215, 0));
			g2.drawString(hs, getX(hs), gp.screenHeight - gp.tileSize / 2);
		}
	}

	void drawControlsScreen() {
		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.BOLD, 48F));
		String title = "Controls";
		g2.drawString(title, getX(title), gp.tileSize * 2);

		drawControlsList(gp.tileSize * 4, gp.tileSize * 3 + 10, 28F, 44);
		g2.setFont(fontan.deriveFont(Font.ITALIC, 22F));
		String back = "Press Enter to go back";
		g2.drawString(back, getX(back), gp.screenHeight - gp.tileSize);
	}

	static final String[][] CONTROLS = { { "Move", "W A S D" }, { "Sprint", "Shift" },
			{ "Talk / Attack", "Enter" }, { "Attack", "Space or J" }, { "Fireball", "F or K" },
			{ "Character / Items", "C" }, { "Pause", "P" }, { "Options", "Esc" } };

	void drawControlsList(int x, int y, float size, int lineHeight) {
		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, size));
		for (String[] c : CONTROLS) {
			g2.drawString(c[0], x, y);
			g2.drawString(c[1], x + gp.tileSize * 5, y);
			y += lineHeight;
		}
	}

	public void drawPausedScreen() {
		g2.setFont(fontan.deriveFont(Font.BOLD, 64F));
		String text = "PAUSED";
		drawShadowText(text, getX(text), gp.screenHeight / 2);
	}

	public void drawDialogueScreen() {
		int x = gp.tileSize * 2;
		int y = gp.tileSize / 2;
		int width = gp.screenWidth - (gp.tileSize * 4);
		int lines = currentDialogue == null ? 1 : currentDialogue.split("\n").length;
		int height = Math.max(gp.tileSize * 3, lines * 40 + 50);
		drawWindow(x, y, width, height);

		g2.setFont(fontan.deriveFont(Font.PLAIN, 26F));
		g2.setColor(Color.white);
		x += gp.tileSize / 2 + 10;
		y += gp.tileSize;
		if (currentDialogue != null) {
			for (String line : currentDialogue.split("\n")) {
				g2.drawString(line, x, y);
				y += 40;
			}
		}
	}

	void drawCharacterScreen() {
		final int frameX = gp.tileSize;
		final int frameY = gp.tileSize;
		final int frameWidth = gp.tileSize * 5;
		final int frameHeight = gp.tileSize * 10;
		drawWindow(frameX, frameY, frameWidth, frameHeight);

		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 24F));
		int textX = frameX + 20;
		int textY = frameY + gp.tileSize;
		final int lineHeight = 34;
		String[] labels = { "Level", "Life", "Mana", "Strength", "Dexterity", "Attack", "Defense", "Exp",
				"Next Level", "Coin", "Kills", "Weapon", "Shield" };
		for (String label : labels) {
			g2.drawString(label, textX, textY);
			textY += lineHeight;
		}

		int tailX = frameX + frameWidth - 30;
		textY = frameY + gp.tileSize;
		String[] values = { "" + gp.player.level, gp.player.life + "/" + gp.player.maxLife,
				gp.player.mana + "/" + gp.player.maxMana, "" + gp.player.strength, "" + gp.player.dexterity,
				"" + gp.player.attack, "" + gp.player.defense, "" + gp.player.exp, "" + gp.player.nextLevelExp,
				"" + gp.player.coin, "" + gp.player.kills };
		for (String value : values) {
			g2.drawString(value, getXAlignedRight(value, tailX), textY);
			textY += lineHeight;
		}
		g2.drawImage(gp.player.currentWeapon.image, tailX - gp.tileSize + 10, textY - 30, 36, 36, null);
		textY += lineHeight;
		g2.drawImage(gp.player.currentShield.image, tailX - gp.tileSize + 10, textY - 30, 36, 36, null);
	}

	/**
	 * Draws an inventory grid with its cursor and the selected item's description.
	 * Used for the player's items and for the merchant's goods.
	 */
	void drawInventory(java.util.ArrayList<SuperObject> items, boolean cursor, int frameX, int frameY, boolean isPlayer) {
		int frameWidth = gp.tileSize * 6;
		int frameHeight = gp.tileSize * 5;
		drawWindow(frameX, frameY, frameWidth, frameHeight);

		final int slotXstart = frameX + 20;
		final int slotYstart = frameY + 20;
		int slotX = slotXstart;
		int slotY = slotYstart;
		int slotSize = gp.tileSize + 3;

		for (int i = 0; i < items.size(); i++) {
			SuperObject item = items.get(i);
			if (isPlayer && gp.player.isEquipped(item)) {
				g2.setColor(new Color(240, 190, 90));
				g2.fillRoundRect(slotX, slotY, gp.tileSize, gp.tileSize, 10, 10);
			}
			g2.drawImage(item.image, slotX, slotY, gp.tileSize, gp.tileSize, null);
			slotX += slotSize;
			if (i % 5 == 4) {
				slotX = slotXstart;
				slotY += slotSize;
			}
		}
		if (!cursor) {
			return;
		}

		int col = isPlayer ? slotCol : npcSlotCol;
		int row = isPlayer ? slotRow : npcSlotRow;
		int cursorX = slotXstart + slotSize * col;
		int cursorY = slotYstart + slotSize * row;
		g2.setColor(Color.white);
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(cursorX, cursorY, gp.tileSize, gp.tileSize, 10, 10);

		// description
		int dFrameY = frameY + frameHeight;
		int dFrameHeight = gp.tileSize * 3;
		drawWindow(frameX, dFrameY, frameWidth, dFrameHeight);
		int textX = frameX + 20;
		int textY = dFrameY + gp.tileSize;
		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 22F));
		int itemIndex = col + row * 5;
		if (itemIndex < items.size()) {
			String description = items.get(itemIndex).description;
			for (String line : description.split("\n")) {
				g2.drawString(line, textX, textY);
				textY += 30;
			}
		}
		if (gp.gameState == gp.characterState) {
			g2.setFont(fontan.deriveFont(Font.ITALIC, 18F));
			g2.drawString("Enter: equip / use    C: close", textX, dFrameY + dFrameHeight - 16);
		}
	}

	public int getNpcItemIndexOnSlot() {
		return npcSlotCol + (npcSlotRow * 5);
	}

	// ---------------- TRADE ----------------

	void drawTradeScreen() {
		switch (subState) {
		case 0:
			tradeSelect();
			break;
		case 1:
			tradeBuy();
			break;
		case 2:
			tradeSell();
			break;
		}
	}

	void tradeSelect() {
		int x = gp.tileSize * 2;
		int y = gp.screenHeight - gp.tileSize * 4;
		drawWindow(x, y, gp.screenWidth - gp.tileSize * 4, gp.tileSize * 3 + 20);
		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 28F));
		g2.drawString("Merchant: He he, so you found me.", x + 30, y + 45);
		g2.drawString("I have some good stuff. Want to trade?", x + 30, y + 85);

		int wx = gp.tileSize * 11;
		int wy = gp.tileSize * 4;
		drawWindow(wx, wy, gp.tileSize * 3, (int) (gp.tileSize * 3.5));
		String[] options = { "Buy", "Sell", "Leave" };
		g2.setColor(Color.white);
		for (int i = 0; i < options.length; i++) {
			int ty = wy + gp.tileSize + i * gp.tileSize;
			g2.drawString(options[i], wx + gp.tileSize, ty);
			if (commandNum == i) {
				g2.drawString(">", wx + 20, ty);
			}
		}
	}

	void drawCoinWindow(int x, int y) {
		drawWindow(x, y, gp.tileSize * 6, gp.tileSize * 2);
		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 24F));
		g2.drawImage(coinImage, x + 20, y + 24, 40, 40, null);
		g2.drawString("Your coins: " + gp.player.coin, x + 70, y + 54);
		g2.setFont(fontan.deriveFont(Font.ITALIC, 18F));
		g2.drawString("Enter: trade    Esc: back", x + 70, y + 80);
	}

	void drawPriceTag(int price, int frameX, int frameY) {
		int x = frameX + gp.tileSize * 6 - gp.tileSize * 3 - 10;
		int y = frameY + gp.tileSize * 5 - gp.tileSize - 4;
		g2.setColor(new Color(0, 0, 0, 200));
		g2.fillRoundRect(x, y, gp.tileSize * 3 - 10, gp.tileSize - 10, 10, 10);
		g2.drawImage(coinImage, x + 4, y + 2, 34, 34, null);
		g2.setColor(new Color(255, 215, 0));
		g2.setFont(fontan.deriveFont(Font.BOLD, 22F));
		g2.drawString(String.valueOf(price), x + 44, y + 28);
	}

	void tradeBuy() {
		int frameX = gp.tileSize * 2;
		int frameY = gp.tileSize;
		drawInventory(tradeNpc.inventory, true, frameX, frameY, false);
		drawInventory(gp.player.inventory, false, gp.tileSize * 9, gp.tileSize, true);
		drawCoinWindow(gp.tileSize * 9, gp.tileSize * 6);
		int index = getNpcItemIndexOnSlot();
		if (index < tradeNpc.inventory.size()) {
			drawPriceTag(tradeNpc.inventory.get(index).price, frameX, frameY);
		}
	}

	void tradeSell() {
		int frameX = gp.tileSize * 9;
		int frameY = gp.tileSize;
		drawInventory(gp.player.inventory, true, frameX, frameY, true);
		drawCoinWindow(gp.tileSize * 2, gp.tileSize * 6);
		int index = getItemIndexOnSlot();
		if (index < gp.player.inventory.size()) {
			drawPriceTag(gp.player.inventory.get(index).price / 2, frameX, frameY);
		}
	}

	/** Enter on the buy or sell screen. */
	public void trade() {
		if (subState == 1) {
			int index = getNpcItemIndexOnSlot();
			if (index >= tradeNpc.inventory.size()) {
				return;
			}
			SuperObject item = tradeNpc.inventory.get(index);
			if (gp.player.coin < item.price) {
				addMessage("You need " + item.price + " coins for that.");
			} else if (!gp.player.canObtain()) {
				addMessage("Your inventory is full.");
			} else {
				gp.player.coin -= item.price;
				gp.player.inventory.add(gp.eGenerator.getObject(item.name));
				gp.playSE(1);
				addMessage("You bought a " + item.name + ".");
			}
		} else if (subState == 2) {
			int index = getItemIndexOnSlot();
			if (index >= gp.player.inventory.size()) {
				return;
			}
			SuperObject item = gp.player.inventory.get(index);
			if (gp.player.isEquipped(item)) {
				addMessage("You can't sell something you have equipped.");
			} else {
				gp.player.inventory.remove(index);
				gp.player.coin += item.price / 2;
				gp.playSE(1);
				addMessage("You sold the " + item.name + " for " + item.price / 2 + " coins.");
			}
		}
	}

	// ---------------- OPTIONS ----------------

	public static final String[] OPTIONS = { "Music", "Sound effects", "Controls", "Save game", "Quit to title", "Back" };

	void drawOptionsScreen() {
		int frameX = gp.tileSize * 4;
		int frameY = gp.tileSize;
		int frameWidth = gp.tileSize * 8;
		int frameHeight = gp.tileSize * 10;
		drawWindow(frameX, frameY, frameWidth, frameHeight);
		g2.setColor(Color.white);

		if (subState == 1) {
			drawControlsList(frameX + 30, frameY + gp.tileSize + 40, 24F, 40);
			g2.setFont(fontan.deriveFont(Font.BOLD, 32F));
			String t = "Controls";
			g2.drawString(t, getX(t), frameY + gp.tileSize);
			g2.setFont(fontan.deriveFont(Font.ITALIC, 20F));
			g2.drawString("Enter: back", frameX + 30, frameY + frameHeight - 30);
			return;
		}

		g2.setFont(fontan.deriveFont(Font.BOLD, 32F));
		String title = "Options";
		g2.drawString(title, getX(title), frameY + gp.tileSize);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 28F));
		int textX = frameX + gp.tileSize;
		int textY = frameY + gp.tileSize * 2 + 10;
		for (int i = 0; i < OPTIONS.length; i++) {
			g2.drawString(OPTIONS[i], textX, textY);
			if (commandNum == i) {
				g2.drawString(">", textX - 30, textY);
			}
			if (i <= 1) {
				int volume = i == 0 ? gp.getMusic().volumeScale : gp.getSE().volumeScale;
				int barX = frameX + gp.tileSize * 5;
				g2.setStroke(new BasicStroke(3));
				g2.drawRect(barX, textY - 22, 120, 24);
				g2.fillRect(barX, textY - 22, 24 * volume, 24);
			}
			textY += gp.tileSize + 10;
		}
		g2.setFont(fontan.deriveFont(Font.ITALIC, 18F));
		g2.drawString("A / D: change volume    Esc: back", textX, frameY + frameHeight - 24);
	}

	// ---------------- TRANSITION, BOSS BAR, ENDING ----------------

	void drawTransition() {
		int c = gp.transitionCounter;
		float alpha = c < 30 ? c / 30f : (60 - c) / 30f;
		g2.setColor(new Color(0f, 0f, 0f, Math.max(0f, Math.min(1f, alpha))));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
	}

	void drawBossBar() {
		for (entity.Entity m : gp.monster) {
			if (m instanceof monster.MON_ShadowKing && ((monster.MON_ShadowKing) m).awake && !m.dying) {
				int width = gp.tileSize * 8;
				int x = gp.screenWidth / 2 - width / 2;
				int y = gp.screenHeight - gp.tileSize * 2;
				g2.setColor(new Color(35, 35, 35, 220));
				g2.fillRect(x - 2, y - 2, width + 4, 24);
				g2.setColor(new Color(170, 40, 200));
				g2.fillRect(x, y, (int) (width * Math.max(0, m.life) / (double) m.maxLife), 20);
				g2.setFont(fontan.deriveFont(Font.BOLD, 22F));
				drawShadowText("Shadow King", x, y - 8);
			}
		}
	}

	void drawEndingScreen() {
		endingCounter++;
		g2.setColor(Color.black);
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		float alpha = Math.min(1f, endingCounter / 120f);
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

		g2.setFont(fontan.deriveFont(Font.BOLD, 64F));
		String title = "Congratulations!";
		g2.setColor(new Color(255, 200, 60));
		g2.drawString(title, getX(title), gp.tileSize * 2 + 10);

		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 26F));
		String[] lines = { "The Shadow King has fallen.", "The monsters scatter, and the island is at peace again.", "",
				"Level " + gp.player.level + "   Monsters slain: " + gp.player.kills, "Waves survived: " + gp.waveM.wave,
				"Final score: " + gp.player.score + (newHighScore ? "   NEW HIGH SCORE!" : ""), "",
				"Thanks for playing!" };
		int y = gp.tileSize * 4;
		for (String line : lines) {
			g2.drawString(line, getX(line), y);
			y += 40;
		}
		if (endingCounter > 180) {
			g2.setFont(fontan.deriveFont(Font.ITALIC, 22F));
			String hint = "Press Enter to return to the title screen";
			g2.drawString(hint, getX(hint), gp.screenHeight - gp.tileSize / 2);
		}
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}

	public boolean endingReady() {
		return endingCounter > 180;
	}

	public int getItemIndexOnSlot() {
		return slotCol + (slotRow * 5);
	}

	void drawGameOverScreen() {
		g2.setColor(new Color(0, 0, 0, 170));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

		g2.setFont(fontan.deriveFont(Font.BOLD, 96F));
		String text = "GAME OVER";
		int x = getX(text);
		int y = gp.tileSize * 3;
		g2.setColor(Color.black);
		g2.drawString(text, x + 4, y + 4);
		g2.setColor(new Color(220, 40, 40));
		g2.drawString(text, x, y);

		g2.setColor(Color.white);
		g2.setFont(fontan.deriveFont(Font.PLAIN, 28F));
		String[] stats = { "You survived to wave " + gp.waveM.wave, "Monsters slain: " + gp.player.kills,
				"Score: " + gp.player.score + (newHighScore ? "   NEW HIGH SCORE!" : "   (best " + highScore + ")") };
		y += gp.tileSize;
		for (String s : stats) {
			g2.drawString(s, getX(s), y);
			y += 40;
		}

		g2.setFont(fontan.deriveFont(Font.BOLD, 40F));
		String[] options = { "Load last save", "New game", "Quit to title" };
		y += 20;
		for (int i = 0; i < options.length; i++) {
			g2.setColor(commandNum == i ? Color.white : new Color(120, 120, 120));
			int ox = getX(options[i]);
			g2.drawString(options[i], ox, y);
			if (commandNum == i) {
				g2.drawString(">", ox - 40, y);
			}
			y += 50;
		}
	}

	public void drawWindow(int x, int y, int width, int height) {
		g2.setColor(new Color(0, 0, 0, 200));
		g2.fillRoundRect(x, y, width, height, 35, 35);
		g2.setColor(new Color(250, 250, 250));
		g2.setStroke(new BasicStroke(5));
		g2.drawRoundRect(x + 5, y + 5, width - 10, height - 10, 25, 25);
	}

	public int getX(String text) {
		int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
		return gp.screenWidth / 2 - length / 2;
	}

	public int getXAlignedRight(String text, int tailX) {
		int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
		return tailX - length;
	}
}

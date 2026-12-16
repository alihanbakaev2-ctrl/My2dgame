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
		drawPlayerLife();
		drawHud();
		drawMessages();
		drawWaveBanner();

		if (gp.gameState == gp.pauseState) {
			drawPausedScreen();
		}
		if (gp.gameState == gp.dialogueState) {
			drawDialogueScreen();
		}
		if (gp.gameState == gp.characterState) {
			drawCharacterScreen();
			drawInventory();
		}
		if (gp.gameState == gp.gameOverState) {
			drawGameOverScreen();
		}
	}

	public void drawPlayerLife() {
		int x = gp.tileSize / 2;
		int y = gp.tileSize / 2;
		for (int i = 0; i < gp.player.maxLife / 2; i++) {
			g2.drawImage(heart_blank, x, y, null);
			x += gp.tileSize;
		}
		x = gp.tileSize / 2;
		int i = 0;
		while (i < gp.player.life) {
			g2.drawImage(heart_half, x, y, null);
			i++;
			if (i < gp.player.life) {
				g2.drawImage(heart_full, x, y, null);
			}
			i++;
			x += gp.tileSize;
		}

		// mana crystals
		x = gp.tileSize / 2 - 5;
		y = (int) (gp.tileSize * 1.5);
		for (i = 0; i < gp.player.maxMana; i++) {
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, i < gp.player.mana ? 1f : 0.25f));
			g2.drawImage(crystal, x, y, 36, 36, null);
			x += 30;
		}
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
	}

	void drawHud() {
		// right side: wave, score and level
		g2.setFont(fontan.deriveFont(Font.BOLD, 24F));
		int x = gp.screenWidth - gp.tileSize * 4;
		int y = gp.tileSize;
		String waveText = "Wave " + Math.max(1, gp.waveM.wave);
		if (gp.waveM.waveActive) {
			waveText += "  (" + gp.waveM.remaining + " left)";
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

		// next-wave countdown
		if (!gp.waveM.waveActive && gp.waveM.intermission > 0 && gp.waveM.bannerCounter == 0) {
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
		int y = gp.tileSize * 3;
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
		String[] options = { "NEW GAME", "CONTROLS", "QUIT" };
		int yStart = y + gp.tileSize * 4;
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

		String[][] controls = { { "Move", "W A S D" }, { "Sprint", "Shift" }, { "Talk / Attack", "Enter" },
				{ "Attack", "Space or J" }, { "Fireball", "F or K" }, { "Character / Items", "C" },
				{ "Pause", "P" } };
		g2.setFont(fontan.deriveFont(Font.PLAIN, 28F));
		int y = gp.tileSize * 3 + 10;
		for (String[] c : controls) {
			g2.drawString(c[0], gp.tileSize * 4, y);
			g2.drawString(c[1], gp.tileSize * 10, y);
			y += 44;
		}
		g2.setFont(fontan.deriveFont(Font.ITALIC, 22F));
		String back = "Press Enter to go back";
		g2.drawString(back, getX(back), gp.screenHeight - gp.tileSize);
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
		int height = gp.tileSize * 3;
		drawWindow(x, y, width, height);

		g2.setFont(fontan.deriveFont(Font.PLAIN, 32F));
		g2.setColor(Color.white);
		x += gp.tileSize;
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

	void drawInventory() {
		int frameX = gp.tileSize * 9;
		int frameY = gp.tileSize;
		int frameWidth = gp.tileSize * 6;
		int frameHeight = gp.tileSize * 5;
		drawWindow(frameX, frameY, frameWidth, frameHeight);

		final int slotXstart = frameX + 20;
		final int slotYstart = frameY + 20;
		int slotX = slotXstart;
		int slotY = slotYstart;
		int slotSize = gp.tileSize + 3;

		for (int i = 0; i < gp.player.inventory.size(); i++) {
			SuperObject item = gp.player.inventory.get(i);
			if (item == gp.player.currentWeapon || item == gp.player.currentShield) {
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

		// cursor
		int cursorX = slotXstart + slotSize * slotCol;
		int cursorY = slotYstart + slotSize * slotRow;
		g2.setColor(Color.white);
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(cursorX, cursorY, gp.tileSize, gp.tileSize, 10, 10);

		// description
		int dFrameY = frameY + frameHeight;
		int dFrameHeight = gp.tileSize * 3;
		drawWindow(frameX, dFrameY, frameWidth, dFrameHeight);
		int textX = frameX + 20;
		int textY = dFrameY + gp.tileSize;
		g2.setFont(fontan.deriveFont(Font.PLAIN, 22F));
		int itemIndex = getItemIndexOnSlot();
		if (itemIndex < gp.player.inventory.size()) {
			String description = gp.player.inventory.get(itemIndex).description;
			for (String line : description.split("\n")) {
				g2.drawString(line, textX, textY);
				textY += 30;
			}
		}
		g2.setFont(fontan.deriveFont(Font.ITALIC, 18F));
		g2.drawString("Enter: equip / use    C: close", textX, dFrameY + dFrameHeight - 16);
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
		String[] options = { "Retry", "Quit to title" };
		y += gp.tileSize;
		for (int i = 0; i < options.length; i++) {
			g2.setColor(commandNum == i ? Color.white : new Color(120, 120, 120));
			int ox = getX(options[i]);
			g2.drawString(options[i], ox, y);
			if (commandNum == i) {
				g2.drawString(">", ox - 40, y);
			}
			y += 55;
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

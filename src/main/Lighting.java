package main;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;

/**
 * Day and night on the island, and darkness in the dungeon. A black layer with
 * a soft hole around the player is drawn over the world; the lantern makes the
 * hole bigger.
 */
public class Lighting {
	GamePanel gp;
	BufferedImage darknessFilter;
	int filterRadius = -1;

	public int dayCounter = 0;
	public float filterAlpha = 0f;
	public int dayState = DAY;
	public static final int DAY = 0;
	public static final int DUSK = 1;
	public static final int NIGHT = 2;
	public static final int DAWN = 3;

	final int dayLength = 60 * 150; // 2.5 minutes of daylight
	final int nightLength = 60 * 90; // 1.5 minutes of night

	public Lighting(GamePanel gp) {
		this.gp = gp;
	}

	public void reset() {
		dayCounter = 0;
		filterAlpha = 0f;
		dayState = DAY;
	}

	int lightRadius() {
		if (gp.player.currentLight != null) {
			return gp.player.currentLight.lightRadius;
		}
		return gp.currentMap >= 2 ? 110 : 170;
	}

	void buildFilter(int radius) {
		darknessFilter = new BufferedImage(gp.screenWidth, gp.screenHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = (Graphics2D) darknessFilter.getGraphics();
		int centerX = gp.player.screenX + gp.tileSize / 2;
		int centerY = gp.player.screenY + gp.tileSize / 2;
		Color[] color = new Color[6];
		float[] fraction = { 0f, 0.4f, 0.6f, 0.75f, 0.9f, 1f };
		color[0] = new Color(0, 0, 10, 0);
		color[1] = new Color(0, 0, 10, 60);
		color[2] = new Color(0, 0, 10, 130);
		color[3] = new Color(0, 0, 10, 190);
		color[4] = new Color(0, 0, 10, 235);
		color[5] = new Color(0, 0, 10, 250);
		RadialGradientPaint paint = new RadialGradientPaint(centerX, centerY, radius, fraction, color);
		g2.setColor(new Color(0, 0, 10, 250));
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		g2.setComposite(AlphaComposite.Src);
		g2.setPaint(paint);
		g2.fillRect(centerX - radius, centerY - radius, radius * 2, radius * 2);
		g2.dispose();
		filterRadius = radius;
	}

	public void update() {
		if (gp.currentMap != 0) {
			return; // time only passes outside
		}
		switch (dayState) {
		case DAY:
			dayCounter++;
			if (dayCounter > dayLength) {
				dayState = DUSK;
				dayCounter = 0;
				gp.ui.addMessage("The sun is setting...");
			}
			break;
		case DUSK:
			filterAlpha += 0.0015f;
			if (filterAlpha >= 0.92f) {
				filterAlpha = 0.92f;
				dayState = NIGHT;
			}
			break;
		case NIGHT:
			dayCounter++;
			if (dayCounter > nightLength) {
				dayState = DAWN;
				dayCounter = 0;
			}
			break;
		case DAWN:
			filterAlpha -= 0.0015f;
			if (filterAlpha <= 0f) {
				filterAlpha = 0f;
				dayState = DAY;
				gp.ui.addMessage("A new day begins.");
			}
			break;
		}
	}

	/** How dark the current map is right now (0 = full daylight). */
	public float currentAlpha() {
		switch (gp.currentMap) {
		case 0:
			return filterAlpha;
		case 1:
			return 0f;
		default:
			return 0.97f;
		}
	}

	public void draw(Graphics2D g2) {
		float alpha = currentAlpha();
		if (alpha > 0f) {
			int radius = lightRadius();
			if (darknessFilter == null || radius != filterRadius) {
				buildFilter(radius);
			}
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, alpha)));
			g2.drawImage(darknessFilter, 0, 0, null);
			g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
		}
	}

	public String timeOfDay() {
		switch (dayState) {
		case DUSK:
			return "Dusk";
		case NIGHT:
			return "Night";
		case DAWN:
			return "Dawn";
		default:
			return "Day";
		}
	}

}

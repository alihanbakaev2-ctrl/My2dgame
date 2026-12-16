package main;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;

import entity.Entity;
import monster.MON_Bat;
import monster.MON_GreenSlime;
import monster.MON_Orc;
import monster.MON_OrcChief;
import monster.Monster;

/**
 * Sends the monsters in waves. Every wave is bigger than the last, new kinds of
 * monster join from wave 2 and 3, and every fifth wave brings the Orc Chief.
 */
public class WaveManager {
	GamePanel gp;
	Random random = new Random();

	public int wave = 0;
	public boolean waveActive = false;
	public int intermission = 120;
	int toSpawn = 0;
	boolean bossPending = false;
	int spawnCounter = 0;
	public int bannerCounter = 0;
	public String bannerText = "";
	public int remaining = 0;
	final int maxAlive = 25;

	public WaveManager(GamePanel gp) {
		this.gp = gp;
	}

	public void reset() {
		wave = 0;
		waveActive = false;
		intermission = 120;
		toSpawn = 0;
		bossPending = false;
		spawnCounter = 0;
		bannerCounter = 0;
		remaining = 0;
	}

	public void update() {
		if (bannerCounter > 0) {
			bannerCounter--;
		}
		if (!waveActive) {
			intermission--;
			if (intermission <= 0) {
				startWave();
			}
			return;
		}
		if (toSpawn > 0 || bossPending) {
			spawnCounter++;
			int interval = Math.max(20, 80 - wave * 5);
			if (spawnCounter >= interval && aliveCount() < maxAlive) {
				spawnCounter = 0;
				spawnNext();
			}
		} else if (aliveCount() == 0) {
			waveCleared();
		}
	}

	void startWave() {
		wave++;
		waveActive = true;
		bossPending = wave % 5 == 0;
		toSpawn = bossPending ? 2 + wave : 3 + wave * 2;
		remaining = toSpawn + (bossPending ? 1 : 0);
		spawnCounter = 0;
		bannerText = bossPending ? "WAVE " + wave + " - BOSS!" : "WAVE " + wave;
		bannerCounter = 150;
		if (bossPending) {
			gp.ui.addMessage("The ground shakes... the Orc Chief is coming!");
		}
	}

	void waveCleared() {
		waveActive = false;
		intermission = 300;
		int bonus = wave * 50;
		gp.player.score += bonus;
		gp.player.life = Math.min(gp.player.maxLife, gp.player.life + 2);
		bannerText = "WAVE " + wave + " CLEARED!";
		bannerCounter = 150;
		gp.ui.addMessage("Wave " + wave + " cleared! +" + bonus + " score, +1 heart");
		gp.ui.addFloatingText("+1 heart", gp.player.centerX(), gp.player.worldY, new Color(255, 110, 140));
	}

	public void onMonsterKilled(Entity monster) {
		remaining = Math.max(0, remaining - 1);
	}

	int aliveCount() {
		int count = 0;
		for (Entity m : gp.monster) {
			if (m != null && m.alive) count++;
		}
		return count;
	}

	void spawnNext() {
		Monster m;
		if (bossPending) {
			m = new MON_OrcChief(gp);
			bossPending = false;
		} else {
			m = pickMonster();
			toSpawn--;
		}
		m.scaleToWave(wave);
		int[] tile = pickSpawnTile(m);
		if (tile == null) {
			return;
		}
		m.worldX = tile[0] * gp.tileSize;
		m.worldY = tile[1] * gp.tileSize;
		for (int i = 0; i < gp.monster.length; i++) {
			if (gp.monster[i] == null || !gp.monster[i].alive) {
				gp.monster[i] = m;
				return;
			}
		}
	}

	Monster pickMonster() {
		int roll = random.nextInt(100);
		if (wave >= 3 && roll < 15 + wave * 2) {
			return new MON_Orc(gp);
		}
		if (wave >= 2 && roll < 55) {
			return new MON_Bat(gp);
		}
		return new MON_GreenSlime(gp);
	}

	/** A random tile the monster can walk to the player from, just off screen. */
	int[] pickSpawnTile(Monster m) {
		ArrayList<int[]> near = new ArrayList<>();
		ArrayList<int[]> fallback = new ArrayList<>();
		int pCol = gp.player.getCol();
		int pRow = gp.player.getRow();
		for (int c = 0; c < gp.maxWorldCol - m.sizeMultiplier + 1; c++) {
			for (int r = 0; r < gp.maxWorldRow - m.sizeMultiplier + 1; r++) {
				if (!fits(m, c, r)) continue;
				int d = gp.pathFinder.distance(c, r);
				if (d == -1) continue;
				boolean offScreen = Math.abs(c - pCol) > 9 || Math.abs(r - pRow) > 7;
				if (offScreen && d <= 24) {
					near.add(new int[] { c, r });
				} else if (d >= 5) {
					fallback.add(new int[] { c, r });
				}
			}
		}
		ArrayList<int[]> pool = near.isEmpty() ? fallback : near;
		if (pool.isEmpty()) return null;
		return pool.get(random.nextInt(pool.size()));
	}

	boolean fits(Monster m, int col, int row) {
		for (int c = col; c < col + m.sizeMultiplier; c++) {
			for (int r = row; r < row + m.sizeMultiplier; r++) {
				if (m.sizeMultiplier > 1) {
					if (gp.cChecker.isBlocked(m, c, r)) return false;
				} else if (!gp.cChecker.isWalkable(c, r)) {
					return false;
				}
			}
		}
		return true;
	}
}

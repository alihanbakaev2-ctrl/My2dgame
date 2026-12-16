package main;

import java.io.Serializable;
import java.util.ArrayList;

/** Everything written to save.dat. */
public class DataStorage implements Serializable {
	private static final long serialVersionUID = 1L;

	// player
	int level, maxLife, life, maxMana, mana, strength, dexterity, exp, nextLevelExp, coin;
	int score, kills, baseSpeed, sprintSpeed;
	ArrayList<String> itemNames = new ArrayList<>();
	int currentWeaponSlot, currentShieldSlot, currentLightSlot;
	int currentMap, worldX, worldY;
	String direction;

	// progress
	int wavesCleared;
	boolean dungeonUnlocked, finalBossDefeated;
	int dayState, dayCounter;
	float filterAlpha;
	int highScore;

	// objects lying on each map
	String[][] mapObjectNames;
	String[][] mapObjectLoot;
	int[][] mapObjectWorldX;
	int[][] mapObjectWorldY;
}

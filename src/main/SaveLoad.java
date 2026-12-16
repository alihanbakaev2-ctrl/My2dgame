package main;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import Object.OBJ_Chest;
import Object.SuperObject;

/** Saves the game to save.dat (next to where the game runs) and loads it back. */
public class SaveLoad {
	GamePanel gp;
	public static final String FILE = "save.dat";

	public SaveLoad(GamePanel gp) {
		this.gp = gp;
	}

	public boolean hasSave() {
		return new File(FILE).exists();
	}

	public void save() {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
			DataStorage ds = new DataStorage();
			ds.level = gp.player.level;
			ds.maxLife = gp.player.maxLife;
			ds.life = gp.player.life;
			ds.maxMana = gp.player.maxMana;
			ds.mana = gp.player.mana;
			ds.strength = gp.player.strength;
			ds.dexterity = gp.player.dexterity;
			ds.exp = gp.player.exp;
			ds.nextLevelExp = gp.player.nextLevelExp;
			ds.coin = gp.player.coin;
			ds.score = gp.player.score;
			ds.kills = gp.player.kills;
			ds.baseSpeed = gp.player.baseSpeed;
			ds.sprintSpeed = gp.player.sprintSpeed;
			for (SuperObject item : gp.player.inventory) {
				ds.itemNames.add(item.name);
			}
			ds.currentWeaponSlot = gp.player.inventory.indexOf(gp.player.currentWeapon);
			ds.currentShieldSlot = gp.player.inventory.indexOf(gp.player.currentShield);
			ds.currentLightSlot = gp.player.inventory.indexOf(gp.player.currentLight);
			ds.currentMap = gp.currentMap;
			ds.worldX = gp.player.worldX;
			ds.worldY = gp.player.worldY;
			ds.direction = gp.player.direction;

			ds.wavesCleared = gp.waveM.waveActive ? gp.waveM.wave - 1 : gp.waveM.wave;
			ds.dungeonUnlocked = gp.dungeonUnlocked;
			ds.finalBossDefeated = gp.finalBossDefeated;
			ds.dayState = gp.lighting.dayState;
			ds.dayCounter = gp.lighting.dayCounter;
			ds.filterAlpha = gp.lighting.filterAlpha;
			ds.highScore = gp.ui.highScore;

			int n = gp.objMaps[0].length;
			ds.mapObjectNames = new String[gp.maxMap][n];
			ds.mapObjectLoot = new String[gp.maxMap][n];
			ds.mapObjectWorldX = new int[gp.maxMap][n];
			ds.mapObjectWorldY = new int[gp.maxMap][n];
			for (int m = 0; m < gp.maxMap; m++) {
				for (int i = 0; i < n; i++) {
					SuperObject o = gp.objMaps[m][i];
					// dropped coins and hearts are not worth saving
					if (o == null || o.lifetime > 0) {
						continue;
					}
					ds.mapObjectNames[m][i] = o.name;
					ds.mapObjectWorldX[m][i] = o.worldX;
					ds.mapObjectWorldY[m][i] = o.worldY;
					if (o instanceof OBJ_Chest) {
						ds.mapObjectLoot[m][i] = ((OBJ_Chest) o).loot.name;
					}
				}
			}
			oos.writeObject(ds);
		} catch (Exception e) {
			gp.ui.addMessage("Could not save the game.");
			System.err.println("Save failed: " + e);
		}
	}

	/** Loads save.dat over a freshly reset game. Returns false if there is no usable save. */
	public boolean load() {
		if (!hasSave()) {
			return false;
		}
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {
			DataStorage ds = (DataStorage) ois.readObject();
			gp.resetGame();

			gp.player.level = ds.level;
			gp.player.maxLife = ds.maxLife;
			gp.player.life = ds.life;
			gp.player.maxMana = ds.maxMana;
			gp.player.mana = ds.mana;
			gp.player.strength = ds.strength;
			gp.player.dexterity = ds.dexterity;
			gp.player.exp = ds.exp;
			gp.player.nextLevelExp = ds.nextLevelExp;
			gp.player.coin = ds.coin;
			gp.player.score = ds.score;
			gp.player.kills = ds.kills;
			gp.player.baseSpeed = ds.baseSpeed;
			gp.player.sprintSpeed = ds.sprintSpeed;
			gp.player.inventory.clear();
			for (String name : ds.itemNames) {
				SuperObject item = gp.eGenerator.getObject(name);
				if (item != null) {
					gp.player.inventory.add(item);
				}
			}
			if (ds.currentWeaponSlot >= 0 && ds.currentWeaponSlot < gp.player.inventory.size()) {
				gp.player.currentWeapon = gp.player.inventory.get(ds.currentWeaponSlot);
			}
			if (ds.currentShieldSlot >= 0 && ds.currentShieldSlot < gp.player.inventory.size()) {
				gp.player.currentShield = gp.player.inventory.get(ds.currentShieldSlot);
			}
			gp.player.currentLight = null;
			if (ds.currentLightSlot >= 0 && ds.currentLightSlot < gp.player.inventory.size()) {
				gp.player.currentLight = gp.player.inventory.get(ds.currentLightSlot);
			}
			gp.player.attack = gp.player.getAttack();
			gp.player.defense = gp.player.getDefense();

			gp.waveM.wave = ds.wavesCleared;
			gp.dungeonUnlocked = ds.dungeonUnlocked;
			if (gp.dungeonUnlocked) {
				gp.unlockDungeon(false);
			}
			gp.finalBossDefeated = ds.finalBossDefeated;
			gp.lighting.dayState = ds.dayState;
			gp.lighting.dayCounter = ds.dayCounter;
			gp.lighting.filterAlpha = ds.filterAlpha;
			gp.ui.highScore = Math.max(gp.ui.highScore, ds.highScore);

			for (int m = 0; m < gp.maxMap; m++) {
				for (int i = 0; i < gp.objMaps[m].length; i++) {
					gp.objMaps[m][i] = null;
					String name = ds.mapObjectNames[m][i];
					if (name == null) {
						continue;
					}
					SuperObject o;
					if (name.equals("Chest")) {
						o = new OBJ_Chest(gp, gp.eGenerator.getObject(ds.mapObjectLoot[m][i]));
					} else {
						o = gp.eGenerator.getObject(name);
					}
					if (o != null) {
						o.worldX = ds.mapObjectWorldX[m][i];
						o.worldY = ds.mapObjectWorldY[m][i];
						gp.objMaps[m][i] = o;
					}
				}
			}
			if (gp.finalBossDefeated) {
				gp.monsterMaps[3] = new entity.Entity[gp.monsterMaps[3].length];
			}

			gp.changeMap(ds.currentMap, 0, 0);
			gp.player.worldX = ds.worldX;
			gp.player.worldY = ds.worldY;
			gp.player.direction = ds.direction;
			return true;
		} catch (Exception e) {
			System.err.println("Load failed: " + e);
			return false;
		}
	}
}

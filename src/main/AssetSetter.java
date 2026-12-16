package main;

import Object.OBJ_Boots;
import Object.OBJ_Chest;
import Object.OBJ_Door;
import Object.OBJ_Key;
import Object.OBJ_Potion_Red;
import Object.OBJ_Shield_Blue;
import Object.SuperObject;
import entity.NPC_Mable;
import entity.NPC_Merchant;
import monster.MON_Bat;
import monster.MON_GreenSlime;
import monster.MON_Orc;
import monster.MON_ShadowKing;
import monster.Monster;

public class AssetSetter {
	GamePanel gp;

	public AssetSetter(GamePanel gp) {
		this.gp = gp;
	}

	void place(int map, int index, SuperObject o, int col, int row) {
		o.worldX = gp.tileSize * col;
		o.worldY = gp.tileSize * row;
		gp.objMaps[map][index] = o;
	}

	public void setObject() {
		// ISLAND: the hut in the north-west is locked; its key lies in the east field
		place(0, 0, new OBJ_Key(gp), 36, 37);
		place(0, 1, new OBJ_Door(gp), 10, 12);
		place(0, 2, new OBJ_Chest(gp, new OBJ_Shield_Blue(gp)), 10, 9);
		place(0, 3, new OBJ_Boots(gp), 9, 31);
		place(0, 4, new OBJ_Potion_Red(gp), 33, 7);

		// DUNGEON B1: the way down is behind a locked door; the key is in the east hall
		place(2, 0, new OBJ_Door(gp), 17, 12);
		place(2, 1, new OBJ_Chest(gp, new OBJ_Key(gp)), 37, 13);
		place(2, 2, new OBJ_Chest(gp, new OBJ_Potion_Red(gp)), 5, 9);
		place(2, 3, new OBJ_Potion_Red(gp), 33, 43);
	}

	public void setNPC() {
		gp.npcMaps[0][0] = new NPC_Mable(gp);
		gp.npcMaps[0][0].worldX = gp.tileSize * 21;
		gp.npcMaps[0][0].worldY = gp.tileSize * 21;

		gp.npcMaps[1][0] = new NPC_Merchant(gp);
		gp.npcMaps[1][0].worldX = gp.tileSize * 24;
		gp.npcMaps[1][0].worldY = gp.tileSize * 20;
	}

	void placeMonster(int map, int index, Monster m, int col, int row) {
		m.scaleToWave(6);
		m.aggroRange = 7;
		m.worldX = gp.tileSize * col;
		m.worldY = gp.tileSize * row;
		gp.monsterMaps[map][index] = m;
	}

	/** The dungeon's guards. The island's monsters come in waves instead (see WaveManager). */
	public void setMonster() {
		int i = 0;
		// room A
		placeMonster(2, i++, new MON_GreenSlime(gp), 12, 37);
		placeMonster(2, i++, new MON_GreenSlime(gp), 6, 38);
		// room B
		placeMonster(2, i++, new MON_Orc(gp), 28, 36);
		placeMonster(2, i++, new MON_Orc(gp), 32, 42);
		placeMonster(2, i++, new MON_Orc(gp), 33, 37);
		placeMonster(2, i++, new MON_Bat(gp), 27, 41);
		placeMonster(2, i++, new MON_Bat(gp), 31, 39);
		// room C
		placeMonster(2, i++, new MON_Orc(gp), 30, 14);
		placeMonster(2, i++, new MON_Orc(gp), 35, 18);
		placeMonster(2, i++, new MON_GreenSlime(gp), 26, 13);
		placeMonster(2, i++, new MON_GreenSlime(gp), 26, 19);
		placeMonster(2, i++, new MON_GreenSlime(gp), 36, 20);
		// room D
		placeMonster(2, i++, new MON_Orc(gp), 6, 14);
		placeMonster(2, i++, new MON_Orc(gp), 14, 9);
		placeMonster(2, i++, new MON_Bat(gp), 10, 13);
		placeMonster(2, i++, new MON_Bat(gp), 13, 17);

		// THRONE ROOM
		MON_ShadowKing king = new MON_ShadowKing(gp);
		king.worldX = gp.tileSize * 24;
		king.worldY = gp.tileSize * 11;
		gp.monsterMaps[3][0] = king;
	}
}

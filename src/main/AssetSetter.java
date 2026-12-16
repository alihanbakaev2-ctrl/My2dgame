package main;

import Object.OBJ_Boots;
import Object.OBJ_Chest;
import Object.OBJ_Door;
import Object.OBJ_Key;
import Object.OBJ_Potion_Red;
import Object.OBJ_Shield_Blue;
import Object.SuperObject;
import entity.NPC_Mable;

public class AssetSetter {
	GamePanel gp;

	public AssetSetter(GamePanel gp) {
		this.gp = gp;
	}

	void place(int index, SuperObject o, int col, int row) {
		o.worldX = gp.tileSize * col;
		o.worldY = gp.tileSize * row;
		gp.obj[index] = o;
	}

	public void setObject() {
		// the hut in the north-west is locked; its key lies in the east field
		place(0, new OBJ_Key(gp), 36, 37);
		place(1, new OBJ_Door(gp), 10, 12);
		place(2, new OBJ_Chest(gp, new OBJ_Shield_Blue(gp)), 10, 9);
		place(3, new OBJ_Boots(gp), 9, 31);
		place(4, new OBJ_Potion_Red(gp), 33, 7);
	}

	public void setNPC() {
		gp.npc[0] = new NPC_Mable(gp);
		gp.npc[0].worldX = gp.tileSize * 21;
		gp.npc[0].worldY = gp.tileSize * 21;
	}
}

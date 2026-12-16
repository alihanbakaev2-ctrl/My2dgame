package main;

import Object.OBJ_Boots;
import Object.OBJ_Coin;
import Object.OBJ_Door;
import Object.OBJ_Heart;
import Object.OBJ_Key;
import Object.OBJ_Lantern;
import Object.OBJ_ManaCrystal;
import Object.OBJ_Potion_Red;
import Object.OBJ_Shield_Blue;
import Object.OBJ_Shield_Wood;
import Object.OBJ_Sword_Iron;
import Object.OBJ_Sword_Normal;
import Object.SuperObject;

/** Builds an item from its name. Used when loading a save. */
public class EntityGenerator {
	GamePanel gp;

	public EntityGenerator(GamePanel gp) {
		this.gp = gp;
	}

	public SuperObject getObject(String name) {
		switch (name) {
		case "Boots": return new OBJ_Boots(gp);
		case "Coin": return new OBJ_Coin(gp);
		case "Door": return new OBJ_Door(gp);
		case "Heart": return new OBJ_Heart(gp);
		case "Key": return new OBJ_Key(gp);
		case "Lantern": return new OBJ_Lantern(gp);
		case "Mana Crystal": return new OBJ_ManaCrystal(gp);
		case "Red Potion": return new OBJ_Potion_Red(gp);
		case "Blue Shield": return new OBJ_Shield_Blue(gp);
		case "Wood Shield": return new OBJ_Shield_Wood(gp);
		case "Iron Sword": return new OBJ_Sword_Iron(gp);
		case "Normal Sword": return new OBJ_Sword_Normal(gp);
		default: return null;
		}
	}
}

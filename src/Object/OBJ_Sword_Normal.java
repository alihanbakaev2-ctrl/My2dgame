package Object;

import main.GamePanel;

public class OBJ_Sword_Normal extends SuperObject {
	public OBJ_Sword_Normal(GamePanel gp) {
		name = "Normal Sword";
		type = TYPE_SWORD;
		attackValue = 1;
		value = 36; // reach in pixels
		description = "[" + name + "]\nAn old sword.\nAttack " + attackValue;
		price = 5;
		image = load("/objects/sword_normal.png", gp);
	}
}

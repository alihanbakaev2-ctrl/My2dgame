package Object;

import main.GamePanel;

public class OBJ_Sword_Iron extends SuperObject {
	public OBJ_Sword_Iron(GamePanel gp) {
		name = "Iron Sword";
		type = TYPE_SWORD;
		attackValue = 2;
		value = 44; // reach in pixels
		description = "[" + name + "]\nA sharp blade with\nlonger reach. Attack " + attackValue;
		image = load("/objects/sword_iron.png", gp);
	}
}

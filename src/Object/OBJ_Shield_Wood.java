package Object;

import main.GamePanel;

public class OBJ_Shield_Wood extends SuperObject {
	public OBJ_Shield_Wood(GamePanel gp) {
		name = "Wood Shield";
		type = TYPE_SHIELD;
		defenseValue = 1;
		description = "[" + name + "]\nMade of wood.\nDefense " + defenseValue;
		price = 5;
		image = load("/objects/shield_wood.png", gp);
	}
}

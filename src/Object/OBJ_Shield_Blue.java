package Object;

import main.GamePanel;

public class OBJ_Shield_Blue extends SuperObject {
	public OBJ_Shield_Blue(GamePanel gp) {
		name = "Blue Shield";
		type = TYPE_SHIELD;
		defenseValue = 2;
		description = "[" + name + "]\nA shiny blue shield.\nDefense " + defenseValue;
		price = 25;
		image = load("/objects/shield_blue.png", gp);
	}
}

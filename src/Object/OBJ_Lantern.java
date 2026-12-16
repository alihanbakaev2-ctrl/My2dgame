package Object;

import main.GamePanel;

public class OBJ_Lantern extends SuperObject {
	public OBJ_Lantern(GamePanel gp) {
		name = "Lantern";
		type = TYPE_LIGHT;
		lightRadius = 300;
		price = 15;
		description = "[" + name + "]\nLights up the night\nand the dungeon.";
		image = load("/objects/lantern.png", gp);
	}
}

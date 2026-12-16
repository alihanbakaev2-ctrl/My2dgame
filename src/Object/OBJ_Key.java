package Object;

import main.GamePanel;

public class OBJ_Key extends SuperObject {
	public OBJ_Key(GamePanel gp) {
		name = "Key";
		type = TYPE_KEY;
		description = "[Key]\nIt opens a door.";
		price = 10;
		image = load("/objects/key.png", gp);
	}
}

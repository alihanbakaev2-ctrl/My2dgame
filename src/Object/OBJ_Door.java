package Object;

import entity.Player;
import main.GamePanel;

public class OBJ_Door extends SuperObject {
	public OBJ_Door(GamePanel gp) {
		name = "Door";
		collision = true;
		image = load("/objects/door.png", gp);
	}

	@Override
	public void interact(GamePanel gp, Player player, int index) {
		if (player.removeItem("Key")) {
			gp.playSE(2);
			gp.obj[index] = null;
			gp.ui.addMessage("You opened the door!");
		} else {
			gp.ui.addMessage("It's locked. You need a key.");
		}
	}
}

package Object;

import java.awt.Color;

import entity.Player;
import main.GamePanel;

public class OBJ_Boots extends SuperObject {
	public OBJ_Boots(GamePanel gp) {
		name = "Boots";
		type = TYPE_PICKUP;
		image = load("/objects/boots.png", gp);
	}

	@Override
	public boolean use(GamePanel gp, Player player) {
		player.baseSpeed += 1;
		player.sprintSpeed += 1;
		gp.ui.addMessage("Speed boots! You move faster now.");
		gp.ui.addFloatingText("Speed up!", player.centerX(), player.worldY, Color.white);
		return true;
	}
}

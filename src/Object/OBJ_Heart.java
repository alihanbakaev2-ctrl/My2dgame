package Object;

import java.awt.Color;

import entity.Player;
import main.GamePanel;

public class OBJ_Heart extends SuperObject {
	public OBJ_Heart(GamePanel gp) {
		name = "Heart";
		type = TYPE_PICKUP;
		value = 2;
		image = load("/objects/heart_full.png", gp);
		image2 = load("/objects/heart_half.png", gp);
		image3 = load("/objects/heart_blank.png", gp);
	}

	@Override
	public boolean use(GamePanel gp, Player player) {
		player.life = Math.min(player.maxLife, player.life + value);
		gp.ui.addFloatingText("+1 heart", player.centerX(), player.worldY, new Color(255, 110, 140));
		return true;
	}
}

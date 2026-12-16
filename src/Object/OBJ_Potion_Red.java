package Object;

import java.awt.Color;

import entity.Player;
import main.GamePanel;

public class OBJ_Potion_Red extends SuperObject {
	public OBJ_Potion_Red(GamePanel gp) {
		name = "Red Potion";
		type = TYPE_CONSUMABLE;
		value = 4;
		description = "[" + name + "]\nHeals 2 hearts.";
		price = 8;
		image = load("/objects/potion_red.png", gp);
	}

	@Override
	public boolean use(GamePanel gp, Player player) {
		if (player.life >= player.maxLife) {
			gp.ui.addMessage("You are already at full health.");
			return false;
		}
		player.life = Math.min(player.maxLife, player.life + value);
		gp.ui.addMessage("You drank the " + name + "!");
		gp.ui.addFloatingText("+2 hearts", player.centerX(), player.worldY, new Color(255, 110, 140));
		return true;
	}
}

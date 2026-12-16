package Object;

import java.awt.Color;

import entity.Player;
import main.GamePanel;

public class OBJ_ManaCrystal extends SuperObject {
	public OBJ_ManaCrystal(GamePanel gp) {
		name = "Mana Crystal";
		type = TYPE_PICKUP;
		value = 1;
		image = load("/objects/gem.png", gp);
	}

	@Override
	public boolean use(GamePanel gp, Player player) {
		player.mana = Math.min(player.maxMana, player.mana + value);
		gp.ui.addFloatingText("+1 mana", player.centerX(), player.worldY, new Color(90, 200, 250));
		return true;
	}
}

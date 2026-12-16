package Object;

import java.awt.Color;

import entity.Player;
import main.GamePanel;

public class OBJ_Coin extends SuperObject {
	public OBJ_Coin(GamePanel gp) {
		name = "Coin";
		type = TYPE_PICKUP;
		value = 1;
		image = load("/objects/coin.png", gp);
	}

	@Override
	public boolean use(GamePanel gp, Player player) {
		player.coin += value;
		player.score += 10 * value;
		gp.ui.addFloatingText("+" + value + " coin", player.centerX(), player.worldY, new Color(255, 215, 0));
		return true;
	}
}

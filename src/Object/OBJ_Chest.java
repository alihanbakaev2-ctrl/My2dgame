package Object;

import entity.Player;
import main.GamePanel;

public class OBJ_Chest extends SuperObject {
	public SuperObject loot;
	boolean opened = false;

	public OBJ_Chest(GamePanel gp, SuperObject loot) {
		name = "Chest";
		collision = true;
		this.loot = loot;
		image = load("/objects/chest.png", gp);
	}

	@Override
	public void interact(GamePanel gp, Player player, int index) {
		if (opened) {
			return;
		}
		if (player.canObtain()) {
			opened = true;
			player.inventory.add(loot);
			gp.playSE(1);
			gp.ui.addMessage("You found a " + loot.name + " in the chest!");
			gp.ui.addMessage("Press C to equip it.");
			gp.obj[index] = null;
		} else {
			gp.ui.addMessage("Your inventory is full.");
		}
	}
}

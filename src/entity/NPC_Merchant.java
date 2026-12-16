package entity;

import java.awt.Rectangle;
import java.util.ArrayList;

import Object.OBJ_Key;
import Object.OBJ_Lantern;
import Object.OBJ_Potion_Red;
import Object.OBJ_Shield_Blue;
import Object.OBJ_Sword_Iron;
import Object.SuperObject;
import main.GamePanel;

/** Lives in the hut on the south field. Talk to him to buy and sell. */
public class NPC_Merchant extends Entity {
	public ArrayList<SuperObject> inventory = new ArrayList<>();

	public NPC_Merchant(GamePanel gp) {
		super(gp);
		type = TYPE_NPC;
		name = "Merchant";
		direction = "down";
		speed = 0;
		solidArea = new Rectangle(4, 4, 40, 44);
		solidAreaDefaultX = solidArea.x;
		solidAreaDefaultY = solidArea.y;
		getImage();
		setItems();
	}

	public void getImage() {
		down1 = setup("/npc/merchant_down_1");
		down2 = setup("/npc/merchant_down_2");
		up1 = down1;
		up2 = down2;
		left1 = down1;
		left2 = down2;
		right1 = down1;
		right2 = down2;
	}

	public void setItems() {
		inventory.add(new OBJ_Potion_Red(gp));
		inventory.add(new OBJ_Lantern(gp));
		inventory.add(new OBJ_Key(gp));
		inventory.add(new OBJ_Shield_Blue(gp));
		inventory.add(new OBJ_Sword_Iron(gp));
	}

	@Override
	public void setAction() {
		direction = "down";
	}

	@Override
	public void speak() {
		gp.gameState = gp.tradeState;
		gp.ui.tradeNpc = this;
		gp.ui.subState = 0;
		gp.ui.commandNum = 0;
	}
}

package entity;


import java.util.Random;

import main.GamePanel;


public class NPC_Mable extends Entity{
	public NPC_Mable(GamePanel gp) {
		super(gp);
		type = TYPE_NPC;
		name = "Mable";
		
		direction = "down";
		speed = 1;
		getImage();
		setDialogue();
	}	
	
		
		
    public void getImage() {
		up1 = setup("/npc/mable_up_1");
		up2 = setup("/npc/mable_up_2");
		down1 = setup("/npc/mable_down_1");
		down2 = setup("/npc/mable_down_2");
		left1 = setup("/npc/mable_left_1");
		left2 = setup("/npc/mable_left_2");
		right1 = setup("/npc/mable_right_1");
		right2 = setup("/npc/mable_right_2");
			
    }
    public void setDialogue() {
    	dialogues[0] = "Dear Mr. Ameen Khan";
    	dialogues[1] = "We have worked really hard";
    	dialogues[2] = "Please grade us well";
    	dialogues[3] = "^_^";
    }
    public void setAction() {
    	npcloop ++;
    	Random random = new Random();
    	int i = random.nextInt(100) + 1;
    	if(npcloop == 130) {
    	    if (i <= 25) {
    		    direction = "up";
    		
    	    }
    	    if(i > 25 && i <= 50) {
    		    direction = "down";
    	    }
    	    if(i > 50 && i <= 75) {
    		    direction = "left";
    	    }
    	    if(i > 75) {
    		    direction = "right";
    	    }
    	npcloop = 0;
    }
   }
    	
		

    public void speak() {
    	super.speak();
   }
}
 


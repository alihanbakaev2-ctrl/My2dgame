package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener{
	GamePanel gp;

	public boolean upPressed;
	public boolean downPressed;
	public boolean leftPressed;
	public boolean rightPressed;
	public boolean shiftPressed;
	public boolean enterPressed = false;
	
	public KeyHandler(GamePanel gp) {
		this.gp = gp;
	}

	@Override
	public void keyTyped(KeyEvent e) {
		
		
	}

	@Override
	public void keyPressed(KeyEvent e) {
		int code = e.getKeyCode();
		
		if(gp.gameState == gp.titleState) {
			if (code == KeyEvent.VK_W) {
	            gp.ui.titleButton --;
	            if(gp.ui.titleButton < 0) {
	               gp.ui.titleButton = 2;
	            	
	            }
			
		    }
            if (code == KeyEvent.VK_S) {
        	   gp.ui.titleButton ++;
        	   if(gp.ui.titleButton > 2) {
	               gp.ui.titleButton = 0;
	            	
	            }
			
		    }
            if (code == KeyEvent.VK_ENTER) {
            	if (gp.ui.titleButton == 0){
            		gp.gameState = gp.playState;
            		gp.playMusic(0);
            	}
            	else if(gp.ui.titleButton == 2) {
            		System.exit(0);
            	}
            }
            
			
		}
		
		
		
		if (gp.gameState == gp.playState) {
		    if (code == KeyEvent.VK_W) {
	            upPressed = true;
			
		    }
            if (code == KeyEvent.VK_S) {
        	    downPressed = true;
			
		    }
            if (code == KeyEvent.VK_A) {
        	    leftPressed = true;
        	
			
		    }
            if (code == KeyEvent.VK_D) {
        	    rightPressed = true;
			
		    }
            if (code == KeyEvent.VK_SHIFT) {
        	    shiftPressed = true;
            }
            if(code == KeyEvent.VK_P) {
				gp.gameState = gp.pauseState;
            }
		    if(code == KeyEvent.VK_ENTER) {
				enterPressed = true;
		    }


        }
		else if(gp.gameState == gp.pauseState) {
			if(code == KeyEvent.VK_P) {
				gp.gameState = gp.playState;
			}
		}
		else if(gp.gameState == gp.dialogueState) {
		if(code == KeyEvent.VK_ENTER ) {
				gp.gameState = gp.playState;
			}
			
		}}
        
		
	

	@Override
	public void keyReleased(KeyEvent e) {
		int code = e.getKeyCode();
		if (code == KeyEvent.VK_W) {
	        upPressed = false;
			
		}
        if (code == KeyEvent.VK_S) {
        	downPressed = false;
			
		}
        if (code == KeyEvent.VK_A) {
        	leftPressed = false;
        	
			
		}
        if (code == KeyEvent.VK_D) {
        	rightPressed = false;
			
		}
        if (code == KeyEvent.VK_SHIFT) {
        	shiftPressed = false;
        }
		
	}

}

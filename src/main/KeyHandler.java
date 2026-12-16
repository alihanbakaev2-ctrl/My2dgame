package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {
	GamePanel gp;

	public boolean upPressed;
	public boolean downPressed;
	public boolean leftPressed;
	public boolean rightPressed;
	public boolean shiftPressed;
	public boolean enterPressed = false;
	public boolean attackPressed = false;
	public boolean shotPressed = false;

	public KeyHandler(GamePanel gp) {
		this.gp = gp;
	}

	public void releaseAll() {
		upPressed = downPressed = leftPressed = rightPressed = false;
		shiftPressed = enterPressed = attackPressed = shotPressed = false;
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}

	@Override
	public void keyPressed(KeyEvent e) {
		int code = e.getKeyCode();
		synchronized (gp) {
			if (gp.gameState == gp.titleState) {
				titleState(code);
			} else if (gp.gameState == gp.playState) {
				playState(code);
			} else if (gp.gameState == gp.pauseState) {
				if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
					gp.gameState = gp.playState;
				}
			} else if (gp.gameState == gp.dialogueState) {
				if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
					gp.gameState = gp.playState;
				}
			} else if (gp.gameState == gp.characterState) {
				characterState(code);
			} else if (gp.gameState == gp.gameOverState) {
				gameOverState(code);
			}
		}
	}

	void titleState(int code) {
		if (gp.ui.titleScreenState == 1) {
			// controls screen: any of these goes back
			if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_ESCAPE) {
				gp.ui.titleScreenState = 0;
			}
			return;
		}
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
			gp.ui.commandNum--;
			if (gp.ui.commandNum < 0) {
				gp.ui.commandNum = 2;
			}
		}
		if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			gp.ui.commandNum++;
			if (gp.ui.commandNum > 2) {
				gp.ui.commandNum = 0;
			}
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0) {
				gp.resetGame();
				gp.gameState = gp.playState;
				gp.playMusic(0);
			} else if (gp.ui.commandNum == 1) {
				gp.ui.titleScreenState = 1;
			} else if (gp.ui.commandNum == 2) {
				System.exit(0);
			}
		}
	}

	void playState(int code) {
		if (code == KeyEvent.VK_W) upPressed = true;
		if (code == KeyEvent.VK_S) downPressed = true;
		if (code == KeyEvent.VK_A) leftPressed = true;
		if (code == KeyEvent.VK_D) rightPressed = true;
		if (code == KeyEvent.VK_SHIFT) shiftPressed = true;
		if (code == KeyEvent.VK_ENTER) enterPressed = true;
		if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_J) attackPressed = true;
		if (code == KeyEvent.VK_F || code == KeyEvent.VK_K) shotPressed = true;
		if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.pauseState;
		}
		if (code == KeyEvent.VK_C) {
			gp.gameState = gp.characterState;
		}
	}

	void characterState(int code) {
		if (code == KeyEvent.VK_C || code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.playState;
		}
		if (code == KeyEvent.VK_W && gp.ui.slotRow > 0) gp.ui.slotRow--;
		if (code == KeyEvent.VK_S && gp.ui.slotRow < 3) gp.ui.slotRow++;
		if (code == KeyEvent.VK_A && gp.ui.slotCol > 0) gp.ui.slotCol--;
		if (code == KeyEvent.VK_D && gp.ui.slotCol < 4) gp.ui.slotCol++;
		if (code == KeyEvent.VK_ENTER) {
			gp.player.selectItem();
		}
	}

	void gameOverState(int code) {
		if (code == KeyEvent.VK_W || code == KeyEvent.VK_S) {
			gp.ui.commandNum = gp.ui.commandNum == 0 ? 1 : 0;
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0) {
				gp.resetGame();
				gp.gameState = gp.playState;
				gp.playMusic(0);
			} else {
				gp.resetGame();
				gp.ui.commandNum = 0;
				gp.gameState = gp.titleState;
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		int code = e.getKeyCode();
		if (code == KeyEvent.VK_W) upPressed = false;
		if (code == KeyEvent.VK_S) downPressed = false;
		if (code == KeyEvent.VK_A) leftPressed = false;
		if (code == KeyEvent.VK_D) rightPressed = false;
		if (code == KeyEvent.VK_SHIFT) shiftPressed = false;
		if (code == KeyEvent.VK_F || code == KeyEvent.VK_K) shotPressed = false;
	}
}

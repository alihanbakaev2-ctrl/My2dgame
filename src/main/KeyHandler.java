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
			} else if (gp.gameState == gp.optionsState) {
				optionsState(code);
			} else if (gp.gameState == gp.tradeState) {
				tradeState(code);
			} else if (gp.gameState == gp.endingState) {
				if (code == KeyEvent.VK_ENTER && gp.ui.endingReady()) {
					gp.resetGame();
					gp.ui.commandNum = 0;
					gp.gameState = gp.titleState;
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
				gp.ui.commandNum = 3;
			}
		}
		if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
			gp.ui.commandNum++;
			if (gp.ui.commandNum > 3) {
				gp.ui.commandNum = 0;
			}
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0) {
				gp.resetGame();
				gp.gameState = gp.playState;
				gp.playMusic(0);
			} else if (gp.ui.commandNum == 1) {
				if (gp.saveLoad.load()) {
					gp.gameState = gp.playState;
					gp.playMusic(0);
					gp.ui.addMessage("Game loaded.");
				} else {
					gp.ui.commandNum = 0;
				}
			} else if (gp.ui.commandNum == 2) {
				gp.ui.titleScreenState = 1;
			} else if (gp.ui.commandNum == 3) {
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
		if (code == KeyEvent.VK_P) {
			gp.gameState = gp.pauseState;
		}
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.optionsState;
			gp.ui.subState = 0;
			gp.ui.commandNum = 0;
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
		if (code == KeyEvent.VK_W) {
			gp.ui.commandNum = (gp.ui.commandNum + 2) % 3;
		}
		if (code == KeyEvent.VK_S) {
			gp.ui.commandNum = (gp.ui.commandNum + 1) % 3;
		}
		if (code == KeyEvent.VK_ENTER) {
			if (gp.ui.commandNum == 0) {
				if (gp.saveLoad.load()) {
					gp.gameState = gp.playState;
					gp.playMusic(0);
				} else {
					gp.ui.addMessage("No save yet. Drink from the pond to save.");
				}
			} else if (gp.ui.commandNum == 1) {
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

	void optionsState(int code) {
		if (gp.ui.subState == 1) {
			if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_ESCAPE) {
				gp.ui.subState = 0;
			}
			return;
		}
		int max = UI.OPTIONS.length - 1;
		if (code == KeyEvent.VK_ESCAPE) {
			gp.gameState = gp.playState;
			gp.config.save();
		}
		if (code == KeyEvent.VK_W) {
			gp.ui.commandNum = gp.ui.commandNum == 0 ? max : gp.ui.commandNum - 1;
		}
		if (code == KeyEvent.VK_S) {
			gp.ui.commandNum = gp.ui.commandNum == max ? 0 : gp.ui.commandNum + 1;
		}
		if (code == KeyEvent.VK_A || code == KeyEvent.VK_D) {
			int delta = code == KeyEvent.VK_A ? -1 : 1;
			if (gp.ui.commandNum == 0) {
				gp.getMusic().volumeScale = Math.max(0, Math.min(5, gp.getMusic().volumeScale + delta));
				gp.getMusic().checkVolume();
			} else if (gp.ui.commandNum == 1) {
				gp.getSE().volumeScale = Math.max(0, Math.min(5, gp.getSE().volumeScale + delta));
				gp.playSE(1);
			}
		}
		if (code == KeyEvent.VK_ENTER) {
			switch (gp.ui.commandNum) {
			case 2:
				gp.ui.subState = 1;
				break;
			case 3:
				if (gp.currentMap == 0 && gp.waveM.waveActive) {
					gp.ui.addMessage("Saved. (The current wave will restart when you load.)");
				} else {
					gp.ui.addMessage("Game saved.");
				}
				gp.saveLoad.save();
				gp.gameState = gp.playState;
				break;
			case 4:
				gp.config.save();
				gp.stopMusic();
				gp.resetGame();
				gp.ui.commandNum = 0;
				gp.gameState = gp.titleState;
				break;
			case 5:
				gp.config.save();
				gp.gameState = gp.playState;
				break;
			}
		}
	}

	void tradeState(int code) {
		if (gp.ui.subState == 0) {
			if (code == KeyEvent.VK_W) gp.ui.commandNum = (gp.ui.commandNum + 2) % 3;
			if (code == KeyEvent.VK_S) gp.ui.commandNum = (gp.ui.commandNum + 1) % 3;
			if (code == KeyEvent.VK_ESCAPE) gp.gameState = gp.playState;
			if (code == KeyEvent.VK_ENTER) {
				if (gp.ui.commandNum == 2) {
					gp.gameState = gp.playState;
				} else {
					gp.ui.subState = gp.ui.commandNum + 1;
				}
			}
			return;
		}
		if (code == KeyEvent.VK_ESCAPE) {
			gp.ui.subState = 0;
			return;
		}
		boolean buying = gp.ui.subState == 1;
		if (code == KeyEvent.VK_W) {
			if (buying && gp.ui.npcSlotRow > 0) gp.ui.npcSlotRow--;
			if (!buying && gp.ui.slotRow > 0) gp.ui.slotRow--;
		}
		if (code == KeyEvent.VK_S) {
			if (buying && gp.ui.npcSlotRow < 3) gp.ui.npcSlotRow++;
			if (!buying && gp.ui.slotRow < 3) gp.ui.slotRow++;
		}
		if (code == KeyEvent.VK_A) {
			if (buying && gp.ui.npcSlotCol > 0) gp.ui.npcSlotCol--;
			if (!buying && gp.ui.slotCol > 0) gp.ui.slotCol--;
		}
		if (code == KeyEvent.VK_D) {
			if (buying && gp.ui.npcSlotCol < 4) gp.ui.npcSlotCol++;
			if (!buying && gp.ui.slotCol < 4) gp.ui.slotCol++;
		}
		if (code == KeyEvent.VK_ENTER) {
			gp.ui.trade();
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

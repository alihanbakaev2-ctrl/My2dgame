package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JPanel;

import Object.SuperObject;
import entity.Entity;
import entity.Player;
import tile.TileManager;

public class GamePanel extends JPanel implements Runnable {

	// SCREEN SETTINGS
	final int originalTileSize = 16; // 16x16 tile
	final int scale = 3;

	public final int tileSize = originalTileSize * scale; // 48x48 tile
	public final int maxScreenCol = 16;
	public final int maxScreenRow = 12;
	public final int screenWidth = tileSize * maxScreenCol;
	public final int screenHeight = tileSize * maxScreenRow;

	// WORLD SETTINGS
	public final int maxWorldCol = 50;
	public final int maxWorldRow = 50;
	public final int worldWidth = tileSize * maxWorldCol;
	public final int worldHeight = tileSize * maxWorldRow;

	// MAPS: 0 island, 1 merchant's hut, 2 dungeon B1, 3 dungeon B2 (throne room)
	public final int maxMap = 4;
	public int currentMap = 0;

	int FPS = 60;
	public TileManager tileM = new TileManager(this);
	public KeyHandler keyH = new KeyHandler(this);
	Sound music = new Sound();
	Sound se = new Sound();
	Thread gameThread;
	public CollisionChecker cChecker = new CollisionChecker(this);
	public EventHandler eHandler = new EventHandler(this);
	public Lighting lighting = new Lighting(this);
	public SaveLoad saveLoad = new SaveLoad(this);
	public EntityGenerator eGenerator = new EntityGenerator(this);
	public Config config = new Config(this);
	public AssetSetter aSetter = new AssetSetter(this);
	public UI ui = new UI(this);
	public PathFinder pathFinder = new PathFinder(this);
	public WaveManager waveM = new WaveManager(this);

	public Player player = new Player(this, keyH);
	// every map keeps its own objects, NPCs and monsters; obj/npc/monster point at the current map's
	public SuperObject objMaps[][] = new SuperObject[maxMap][100];
	public Entity npcMaps[][] = new Entity[maxMap][10];
	public Entity monsterMaps[][] = new Entity[maxMap][60];
	public SuperObject obj[] = objMaps[0];
	public Entity npc[] = npcMaps[0];
	public Entity monster[] = monsterMaps[0];

	// STORY PROGRESS
	public boolean dungeonUnlocked = false;
	public boolean finalBossDefeated = false;
	int endingCounter = 0;

	// MAP TRANSITION
	public int transitionCounter = 0;
	int nextMap, nextCol, nextRow;
	String nextDirection;
	public ArrayList<Entity> projectileList = new ArrayList<>();

	public int screenShake = 0;
	int shakeX = 0, shakeY = 0;
	Random random = new Random();

	public int gameState;
	public final int titleState = 0;
	public final int playState = 1;
	public final int pauseState = 2;
	public final int dialogueState = 3;
	public final int characterState = 4;
	public final int gameOverState = 5;
	public final int optionsState = 6;
	public final int transitionState = 7;
	public final int tradeState = 8;
	public final int endingState = 9;

	public GamePanel() {
		this.setPreferredSize(new Dimension(screenWidth, screenHeight));
		this.setBackground(Color.black);
		this.setDoubleBuffered(true);
		this.addKeyListener(keyH);
		this.setFocusable(true);
	}

	public void setupGame() {
		config.load();
		resetGame();
		gameState = titleState;
	}

	/** Puts everything back to the start for a fresh run. */
	public synchronized void resetGame() {
		player.setDefaultValues();
		for (int m = 0; m < maxMap; m++) {
			objMaps[m] = new SuperObject[objMaps[m].length];
			npcMaps[m] = new Entity[npcMaps[m].length];
			monsterMaps[m] = new Entity[monsterMaps[m].length];
		}
		projectileList.clear();
		tileM.loadMap("/maps/map2.txt", 0);
		tileM.maps[0][EventHandler.HUT_COL][EventHandler.HUT_ROW] = 46;
		aSetter.setObject();
		aSetter.setNPC();
		aSetter.setMonster();
		dungeonUnlocked = false;
		finalBossDefeated = false;
		endingCounter = 0;
		waveM.reset();
		lighting.reset();
		ui.clear();
		keyH.releaseAll();
		screenShake = 0;
		changeMap(0, 23, 21);
		player.direction = "down";
	}

	/** Switches the world over to another map and puts the player at (col, row). */
	public void changeMap(int map, int col, int row) {
		currentMap = map;
		obj = objMaps[map];
		npc = npcMaps[map];
		monster = monsterMaps[map];
		tileM.mapTileNum = tileM.maps[map];
		player.worldX = col * tileSize;
		player.worldY = row * tileSize;
		player.knockBack = false;
		projectileList.clear();
		pathFinder.reset();
	}

	/** Fades to black, changes map, fades back in. */
	public void startTransition(int map, int col, int row, String direction) {
		nextMap = map;
		nextCol = col;
		nextRow = row;
		nextDirection = direction;
		transitionCounter = 0;
		gameState = transitionState;
	}

	/** The Orc Chief has fallen: the cave in the south-east opens. */
	public void unlockDungeon(boolean announce) {
		dungeonUnlocked = true;
		tileM.maps[0][EventHandler.CAVE_COL][EventHandler.CAVE_ROW] = TileIds.CAVE;
		if (announce) {
			ui.addMessage("A cave has opened in the south-east of the island!");
			ui.addMessage("Something powerful waits deep inside...");
		}
	}

	public void onFinalBossDefeated() {
		finalBossDefeated = true;
		endingCounter = 1;
		ui.addMessage("The Shadow King has been defeated!");
		screenShake = 40;
	}

	public void startGameThread() {
		gameThread = new Thread(this);
		gameThread.start();
	}

	@Override
	public void run() {
		double drawInterval = 1000000000.0 / FPS;
		double delta = 0;
		long lastTime = System.nanoTime();
		long currentTime;

		while (gameThread != null) {
			currentTime = System.nanoTime();
			delta += (currentTime - lastTime) / drawInterval;
			lastTime = currentTime;
			if (delta >= 1) {
				update();
				repaint();
				delta--;
			} else {
				try {
					Thread.sleep(1);
				} catch (InterruptedException e) {
					return;
				}
			}
		}
	}

	public synchronized void update() {
		if (gameState == transitionState) {
			transitionCounter++;
			if (transitionCounter == 30) {
				changeMap(nextMap, nextCol, nextRow);
				player.direction = nextDirection;
			}
			if (transitionCounter >= 60) {
				transitionCounter = 0;
				gameState = playState;
			}
			return;
		}
		if (gameState == playState) {
			player.update();
			if (gameState == playState) {
				eHandler.checkEvent();
			}
			ui.update();
			pathFinder.update();
			if (currentMap == 0) {
				waveM.update();
			}
			lighting.update();
			if (endingCounter > 0) {
				endingCounter++;
				if (endingCounter > 180) {
					endingCounter = 0;
					gameState = endingState;
					ui.onGameOver();
					stopMusic();
					return;
				}
			}

			for (int i = 0; i < npc.length; i++) {
				if (npc[i] != null) {
					npc[i].update();
				}
			}
			for (int i = 0; i < monster.length; i++) {
				if (monster[i] != null) {
					if (monster[i].dying) {
						monster[i].updateDying();
					} else if (monster[i].alive) {
						monster[i].update();
					}
					if (!monster[i].alive) {
						monster[i] = null;
					}
				}
			}
			for (int i = projectileList.size() - 1; i >= 0; i--) {
				Entity p = projectileList.get(i);
				if (p.alive) {
					p.update();
				}
				if (!p.alive) {
					projectileList.remove(i);
				}
			}
			for (int i = 0; i < obj.length; i++) {
				if (obj[i] != null) {
					obj[i].update();
					if (obj[i].expired()) {
						obj[i] = null;
					}
				}
			}
			if (screenShake > 0) {
				screenShake--;
				shakeX = random.nextInt(9) - 4;
				shakeY = random.nextInt(9) - 4;
			} else {
				shakeX = 0;
				shakeY = 0;
			}

			if (player.life <= 0) {
				player.life = 0;
				gameState = gameOverState;
				ui.commandNum = 0;
				ui.onGameOver();
				stopMusic();
			}
		}
	}

	public int toScreenX(int worldX) {
		return worldX - player.worldX + player.screenX;
	}

	public int toScreenY(int worldY) {
		return worldY - player.worldY + player.screenY;
	}

	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;

		synchronized (this) {
			if (gameState == titleState) {
				ui.draw(g2);
				return;
			}

			g2.translate(shakeX, shakeY);
			tileM.draw(g2);
			for (int i = 0; i < obj.length; i++) {
				if (obj[i] != null) {
					obj[i].draw(g2, this);
				}
			}

			// draw everything sorted by height so things further down overlap things above them
			ArrayList<Entity> entityList = new ArrayList<>();
			entityList.add(player);
			for (Entity e : npc) {
				if (e != null) entityList.add(e);
			}
			for (Entity e : monster) {
				if (e != null) entityList.add(e);
			}
			entityList.addAll(projectileList);
			entityList.sort((a, b) -> Integer.compare(a.worldY + a.solidArea.y + a.solidArea.height,
					b.worldY + b.solidArea.y + b.solidArea.height));
			for (Entity e : entityList) {
				e.draw(g2);
			}
			ui.drawFloatingTexts(g2);
			g2.translate(-shakeX, -shakeY);
			lighting.draw(g2);

			ui.draw(g2);
		}
	}

	public void playMusic(int i) {
		music.setFile(i);
		music.play();
		music.loop();
	}

	public Sound getMusic() {
		return music;
	}

	public Sound getSE() {
		return se;
	}

	public void stopMusic() {
		music.stop();
	}

	public void playSE(int i) {
		se.setFile(i);
		se.play();
	}
}

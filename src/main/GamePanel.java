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

	int FPS = 60;
	public TileManager tileM = new TileManager(this);
	public KeyHandler keyH = new KeyHandler(this);
	Sound music = new Sound();
	Sound se = new Sound();
	Thread gameThread;
	public CollisionChecker cChecker = new CollisionChecker(this);
	public AssetSetter aSetter = new AssetSetter(this);
	public UI ui = new UI(this);
	public PathFinder pathFinder = new PathFinder(this);
	public WaveManager waveM = new WaveManager(this);

	public Player player = new Player(this, keyH);
	public SuperObject obj[] = new SuperObject[100];
	public Entity npc[] = new Entity[10];
	public Entity monster[] = new Entity[60];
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

	public GamePanel() {
		this.setPreferredSize(new Dimension(screenWidth, screenHeight));
		this.setBackground(Color.black);
		this.setDoubleBuffered(true);
		this.addKeyListener(keyH);
		this.setFocusable(true);
	}

	public void setupGame() {
		aSetter.setObject();
		aSetter.setNPC();
		gameState = titleState;
	}

	/** Puts everything back to the start for a fresh run. */
	public synchronized void resetGame() {
		player.setDefaultValues();
		for (int i = 0; i < monster.length; i++) monster[i] = null;
		for (int i = 0; i < obj.length; i++) obj[i] = null;
		for (int i = 0; i < npc.length; i++) npc[i] = null;
		projectileList.clear();
		aSetter.setObject();
		aSetter.setNPC();
		waveM.reset();
		pathFinder.reset();
		ui.clear();
		keyH.releaseAll();
		screenShake = 0;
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
		if (gameState == playState) {
			player.update();
			ui.update();
			pathFinder.update();
			waveM.update();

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

			ui.draw(g2);
		}
	}

	public void playMusic(int i) {
		music.setFile(i);
		music.play();
		music.loop();
	}

	public void stopMusic() {
		music.stop();
	}

	public void playSE(int i) {
		se.setFile(i);
		se.play();
	}
}

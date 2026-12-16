package tile;

import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.UTool;

public class TileManager {
	GamePanel gp;
	public Tile[] tile;
	/** Tile numbers of every map: maps[map][col][row]. */
	public int[][][] maps;
	/** The map being played right now (one of maps). */
	public int mapTileNum[][];

	public TileManager(GamePanel gp) {
		this.gp = gp;

		tile = new Tile[60];
		maps = new int[gp.maxMap][gp.maxWorldCol][gp.maxWorldRow];

		getTileImage();
		loadMap("/maps/map2.txt", 0);
		loadMap("/maps/interior01.txt", 1);
		loadMap("/maps/dungeon01.txt", 2);
		loadMap("/maps/dungeon02.txt", 3);
		mapTileNum = maps[0];
	}

	public void getTileImage() {
		for (int i = 0; i <= 10; i++) {
			setup(i, "grass00", false);
		}
		setup(11, "grass01", false);
		setup(12, "water00", true);
		setup(13, "water01", true);
		setup(14, "water02", true);
		setup(15, "water03", true);
		setup(16, "water04", true);
		setup(17, "water05", true);
		setup(18, "water06", true);
		setup(19, "water07", true);
		setup(20, "water08", true);
		setup(21, "water09", true);
		setup(22, "water10", true);
		setup(23, "water11", true);
		setup(24, "water12", true);
		setup(25, "water13", true);
		setup(26, "road00", false);
		setup(27, "road01", false);
		setup(28, "road02", false);
		setup(29, "road03", false);
		setup(30, "road04", false);
		setup(31, "road05", false);
		setup(32, "road06", false);
		setup(33, "road07", false);
		setup(34, "road08", false);
		setup(35, "road09", false);
		setup(36, "road10", false);
		setup(37, "road11", false);
		setup(38, "road12", false);
		setup(39, "earth", false);
		setup(40, "wall", true);
		setup(41, "tree", true);
		setup(42, "dfloor", false);
		setup(43, "dwall", true);
		setup(44, "stairs_down", false);
		setup(45, "stairs_up", false);
		setup(46, "hut", false);
		setup(47, "floor01", false);
		setup(48, "table01", true);
		setup(49, "black", true);
		setup(50, "cave", false);
	}

	public void setup(int index, String imagePath, boolean collision) {
		UTool uTool = new UTool();
		try {
			tile[index] = new Tile();
			tile[index].image = ImageIO.read(getClass().getResourceAsStream("/tiles/" + imagePath + ".png"));
			tile[index].image = uTool.scaleImage(tile[index].image, gp.tileSize, gp.tileSize);
			tile[index].collision = collision;
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("Missing tile image: " + imagePath);
		}
	}

	public void loadMap(String filePath, int map) {
		try (InputStream is = getClass().getResourceAsStream(filePath);
				BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
			for (int row = 0; row < gp.maxWorldRow; row++) {
				String line = br.readLine();
				if (line == null) {
					break;
				}
				String numbers[] = line.trim().split("\\s+");
				for (int col = 0; col < gp.maxWorldCol && col < numbers.length; col++) {
					maps[map][col][row] = Integer.parseInt(numbers[col]);
				}
			}
		} catch (Exception e) {
			System.err.println("Could not load map " + filePath + ": " + e);
		}
	}

	public void draw(Graphics2D g2) {
		for (int worldRow = 0; worldRow < gp.maxWorldRow; worldRow++) {
			for (int worldCol = 0; worldCol < gp.maxWorldCol; worldCol++) {
				int tileNum = mapTileNum[worldCol][worldRow];
				int worldX = worldCol * gp.tileSize;
				int worldY = worldRow * gp.tileSize;
				int screenX = gp.toScreenX(worldX);
				int screenY = gp.toScreenY(worldY);
				if (screenX + gp.tileSize > 0 && screenX < gp.screenWidth && screenY + gp.tileSize > 0
						&& screenY < gp.screenHeight && tile[tileNum] != null) {
					g2.drawImage(tile[tileNum].image, screenX, screenY, null);
				}
			}
		}
	}
}

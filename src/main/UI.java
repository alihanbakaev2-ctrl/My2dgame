package main;

import java.awt.BasicStroke;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.DecimalFormat;

import javax.imageio.ImageIO;

import Object.OBJ_Heart;
import Object.OBJ_Key;
import entity.Entity;
import Object.SuperObject;

public class UI {
	GamePanel gp;
	Graphics2D g2;
	Font fontan;
	
	BufferedImage background;
	BufferedImage heart_full, heart_half, heart_blank;
	
	public String message = "";
	public boolean messageOn = false;
	public boolean gameFinished = false;
	public String currentDialogue = "dipper shut up";
	double playTime;
	DecimalFormat DF = new DecimalFormat("#0.00");
	int messageTimer = 0;
	public int titleButton = 0;
	public UI(GamePanel gp) {
		try {
		    background = ImageIO.read(getClass().getResourceAsStream("/tiles/background.png"));
		   
		} catch (IOException e) {
		    e.printStackTrace();
		}
		this.gp = gp;
		fontan = new Font("Georgia", Font.PLAIN, 40);
		
		
		SuperObject heart = new OBJ_Heart(gp);
		heart_full = heart.image;
		heart_half = heart.image2;
		heart_blank = heart.image3;
		
		
		
		
	}
	public void showMessage(String text) {
		message = text;
		messageOn = true;
	}
	public void draw(Graphics2D g2) {
		this.g2 = g2;
		
		g2.setFont(fontan);
		g2.setColor(Color.white);
		
		if(gp.gameState == gp.titleState) {
			drawTitleScreen();
		}
		if(gp.gameState == gp.playState) {
			drawPlayerHealth();
			
			
		}
		if(gp.gameState == gp.pauseState) {
			drawPlayerHealth();
			drawPausedScreen();
		}
		if (gp.gameState == gp.dialogueState) {
			drawPlayerHealth();
			drawDialogueScreen();
			
		}
		
	}
	public void drawPlayerHealth() {
		gp.player.life = 6;
		int x = gp.tileSize/2;
		int y = gp.tileSize/2;
		int i = 0;
		while(i < gp.player.maxLife/2) {
			g2.drawImage(heart_blank, x, y, null);
			i++;
			x += gp.tileSize;
		}
	    x = gp.tileSize/2;
		y = gp.tileSize/2;
		i = 0;
		while(i < gp.player.life) {
			g2.drawImage(heart_half, x, y, null);
			i++;
			if(i < gp.player.life) {
				g2.drawImage(heart_full, x, y, null);
			}
			i++;
			x += gp.tileSize;
		}
	}
	public void drawTitleScreen() {
		g2.drawImage(background, 0, 0, gp.screenWidth, gp.screenHeight, null);
		
		g2.setColor(new Color(0, 0, 0, 160)); 
		g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
		
		
		g2.setColor(new Color(0, 100, 100));
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 96F));
		String text = "Gravity Falls";
		int x = getX(text);
		int y = gp.tileSize*3;
		
		g2.setColor(new Color(255, 140, 0));
		g2.drawString(text, x+5, y+5);
		
		g2.setColor(new Color(0, 100, 100));
		g2.drawString(text, x, y);
		
		//MENU
		g2.setFont(g2.getFont().deriveFont(Font.BOLD, 36F));

		String[] options = {"NEW GAME", "LOAD GAME", "QUIT"};

		int yStart = y + gp.tileSize * 4;

		for (int i = 0; i < options.length; i++) {

		    String text1 = options[i];
		    int xPos = getX(text1);
		    int yPos = yStart + (i * gp.tileSize);
		    Color color = new Color(100, 100, 100);
		    if (titleButton == i) {
		        color = new Color(255, 255, 255); 
		        
		    }

		    g2.setColor(color);
		    g2.drawString(text1, xPos, yPos);
		}
		
		
		
	}
	public void drawPausedScreen() {
		String text = "PAUSED";
		int x = getX(text);
		int y = gp.screenHeight/2;
		g2.drawString(text, x, y);
	}
	
	public void drawDialogueScreen() {
		int x = gp.tileSize *2;
		int y = gp.tileSize / 2;
		int width = gp.screenWidth - (gp.tileSize*4);
		int height = gp.tileSize * 3;
		drawWindow(x, y, width, height);
		
		x += gp.tileSize;
		y += gp.tileSize;
		if (currentDialogue != null) {
		    g2.drawString(currentDialogue,x, y);
		}
		
		
			
		
		
		
	}
	
		
	
	public void drawWindow(int x, int y, int width, int height) {
		Color c = new Color(0,0,0, 200);
		g2.setColor(c);
		g2.fillRoundRect(x, y, width, height, 35, 35);
		
		c = new Color(250, 250, 250);
		g2.setColor(c);
		g2.setStroke(new BasicStroke(5));
		g2.drawRoundRect(x + 5, y + 5, width - 10, height - 5, 25, 25);
		
	}
	public int getX(String text) {
		int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
		int x = gp.screenWidth/2 - length/2;
		return x;
		
	}

}

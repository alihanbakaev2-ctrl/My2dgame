package main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;

/** Remembers the volume settings in config.txt. */
public class Config {
	GamePanel gp;

	public Config(GamePanel gp) {
		this.gp = gp;
	}

	public void save() {
		try (BufferedWriter bw = new BufferedWriter(new FileWriter("config.txt"))) {
			bw.write(String.valueOf(gp.getMusic().volumeScale));
			bw.newLine();
			bw.write(String.valueOf(gp.getSE().volumeScale));
			bw.newLine();
		} catch (Exception e) {
			System.err.println("Could not save config: " + e);
		}
	}

	public void load() {
		try (BufferedReader br = new BufferedReader(new FileReader("config.txt"))) {
			gp.getMusic().volumeScale = Integer.parseInt(br.readLine().trim());
			gp.getSE().volumeScale = Integer.parseInt(br.readLine().trim());
		} catch (Exception e) {
			// no config yet: keep the defaults
		}
	}
}

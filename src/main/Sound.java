package main;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Sound {
	Clip clip;
	URL[] soundURL = new URL[30];

	public Sound() {
		soundURL[0] = getClass().getResource("/audio/IntroSong.wav");
		soundURL[1] = getClass().getResource("/audio/coin.wav");
		soundURL[2] = getClass().getResource("/audio/dooropen.wav");
	}

	public void setFile(int i) {
		try {
			if (clip != null) {
				clip.close();
			}
			clip = null;
			AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
			clip = AudioSystem.getClip();
			clip.open(ais);
		} catch (Exception e) {
			// no sound device (or missing file): keep playing silently
			clip = null;
		}
	}

	public void play() {
		if (clip != null) clip.start();
	}

	public void loop() {
		if (clip != null) clip.loop(Clip.LOOP_CONTINUOUSLY);
	}

	public void stop() {
		if (clip != null) clip.stop();
	}
}

package main;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public class Sound {
	Clip clip;
	URL[] soundURL = new URL[30];
	FloatControl fc;
	/** 0 (mute) to 5 (loudest). */
	public int volumeScale = 3;
	float volume;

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
			fc = null;
			AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
			clip = AudioSystem.getClip();
			clip.open(ais);
			if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
				fc = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
			}
			checkVolume();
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

	public void checkVolume() {
		switch (volumeScale) {
		case 0: volume = -80f; break;
		case 1: volume = -20f; break;
		case 2: volume = -12f; break;
		case 3: volume = -5f; break;
		case 4: volume = 1f; break;
		default: volume = 6f; break;
		}
		if (fc != null) {
			fc.setValue(Math.max(fc.getMinimum(), Math.min(fc.getMaximum(), volume)));
		}
	}
}

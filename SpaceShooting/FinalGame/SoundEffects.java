package FinalGame;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class SoundEffects {
	
	// Play a synthesized retro frequency sweep in a background thread 
	private static void playSweep(double startFreq, double endFreq, int durationMs, double volume, boolean squareWave) {
		new Thread(() -> {
			try {
				float sampleRate = 44100f;
				int numSamples = (int) ((durationMs / 1000.0) *  sampleRate);
				byte[] buffer = new byte[numSamples];
				
				double phase = 0.0;
				for( int i = 0; i < numSamples; i++) {
					double progress = (double ) i / numSamples;
					double currentFreq = startFreq + (endFreq - startFreq) * progress;
					phase += (2.0 * Math.PI * currentFreq) / sampleRate;
					
					double wave = squareWave ? (Math.sin(phase) >= 0 ? 1.0 : -1.0) : Math.sin(phase);
					double fade = 1.0 - progress; // Smooth fade-out so there is no clicking
					buffer[i] = (byte) (wave * 127.0 * volume * fade);
				}
				
				AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
				SourceDataLine line = AudioSystem.getSourceDataLine(format);
				line.open(format);
				line.start();
				line.write(buffer, 0, buffer.length);
				line.drain();
				line.close();
			} catch (Exception e) {
				// Ignore if system audio device is busy
			}
		}).start();
	}
	
	// 1. Pew-pew laser sound
	public static void playLaser() {
		playSweep(950, 260, 85, 0.25, true);
	}
	
	// 2. Crunchy explosion when an alien is destroyed or player takes a hit
	public static void playExplosion() {
		new Thread(() -> {
			try {
				float sampleRate = 44100f;
				int numSamples = (int) (0.22 * sampleRate);
				byte[] buffer = new byte[numSamples];
				
				for (int i = 0; i < numSamples; i++) {
					double progress = (double) i / numSamples;
					double noise = (Math.random() * 2.0 - 1.0);
					double fade = Math.pow(1.0 - progress, 1.5);
					buffer[i] = (byte) (noise * 127.0 * 0.45 * fade);
				}
				
				AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
				SourceDataLine line = AudioSystem.getSourceDataLine(format);
				line.open(format);
				line.start();
				line.write(buffer, 0, buffer.length);
				line.drain();
				line.close();
			} catch (Exception e) {
				
			}
		}).start();
	}
	// 2.5 Explosion when player takes hit from alien
	public static void playRocketHit() {
		new Thread(() -> {
			try {
				float sampleRate = 44100f;
				int durationMs = 320;
				int numSamples = (int) ((durationMs / 1000.0) * sampleRate);
				byte[] buffer = new byte[numSamples];
				
				double phase1 = 0.0;
				double phase2 = 0.0;
				for (int i = 0; i < numSamples; i++) {
					double progress = (double) i / numSamples;
					double freq1 = 320.0 * Math.pow(1.0 - progress, 1.8) + 45.0;
					double freq2 = 215.0 * Math.pow(1.0 - progress, 1.5) + 35.0;
					phase1 += (2.0 * Math.PI * freq1) / sampleRate;
					phase2 += (2.0 * Math.PI * freq2) / sampleRate;
					
					double hullImpact = (Math.sin(phase1) + Math.sin(phase2)) * 0.35;
					double crunch = (Math.random() * 2.0 - 1.0) * 0.45;
					double fade = Math.pow(1.0 - progress, 1.6);
					buffer[i] = (byte) ((hullImpact + crunch) * 127.0 * 0.6 * fade);
				}
				
				AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
				SourceDataLine line = AudioSystem.getSourceDataLine(format);
				line.open(format);
				line.start();
				line.write(buffer, 0, buffer.length);
				line.drain();
				line.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}).start();
	}
	
	// 3. Rising chime when collection a golden power up token
	public static void playPowerUp() {
		playSweep(440, 1180, 180, 0.35, false);
	}
	
	// 4. Victory fanfare when clearing a level
	public static void playLevelComplete() {
		new Thread(() -> {
			try {
				playSweep(523.25, 523.25, 110, 0.35, false); // C5
				Thread.sleep(115);
				playSweep(659.25, 659.25, 110, 0.35, false); //E5
				Thread.sleep(115);
				playSweep(783.99, 783.99, 110, 0.35, false); // G5
				Thread.sleep(115);
				playSweep(1046.50, 1046.50, 260, 0.40, false); // C6
			} catch (Exception e) {
			
			}
		}).start();
	}
	
	// 5. Descending tone on Game Over
	public static void playGameOver() {
		playSweep(380, 95, 450, 0.40, true);
	}
	
	private static volatile boolean isPlayingBg = false;
	
	// 6. Looping retro sci-fi background pulse
	public static void startBackgroundSound() {
		if (isPlayingBg) return;
		isPlayingBg = true;
		
		new Thread(() -> {
			try {
				float sampleRate = 44100f;
				AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
				SourceDataLine line = AudioSystem.getSourceDataLine(format);
				line.open(format);
				line.start();
				
				// Fast 8-note minor arcade arpeggio 
				double[] notes = {110.0, 130.81, 164.81, 220.0, 196.0, 164.81, 130.81, 164.81};
				int noteDurationMs = 140;
				int samplesPerNote = (int) ((noteDurationMs / 1000.0) * sampleRate);
				byte[] buffer = new byte[samplesPerNote];
				
				int noteIndex = 0;
				double phase = 0.0;
				
				
				while (isPlayingBg) {
					double freq = notes[noteIndex];
					for (int i = 0; i < samplesPerNote; i++) {
						phase += (2.0 * Math.PI * freq) / sampleRate;
						
						double wave = (Math.sin(phase) >= 0 ? 1.0 : -1.0);
						double fade = 1.0 - ((double) i / samplesPerNote) * 0.6;
						buffer[i] = (byte) (wave * 127.0 * 0.08 * fade);
					}
					line.write(buffer, 0, buffer.length);
					noteIndex = (noteIndex + 1) % notes.length;
				}
				line.drain();
				line.close();
			} catch (Exception e) {
				// Ignore is system audio device is busy
			}
		}).start();
	}
	
	public static void stopBackgroundSound() {
		isPlayingBg = false;
	}
}

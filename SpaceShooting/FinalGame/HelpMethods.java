package FinalGame;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class HelpMethods {

	public static final int GAME_WIDTH = 400;
	public static final int GAME_HEIGHT = 800;

	public static final String BACKGROUND = "background.png";
	public static final String BACKGROUND_PLAYING = "background_playing.png";
	public static final String GALAXY_ATTACK = "galaxy_attack.png";
	public static final String TAP_TO_PLAY = "tap_to_play.png";
	public static final String BACKBUTTON = "backbutton.png";
	public static final String FRAME = "frame.png";
	public static final String NAV_DASH = "nav_dash.png";
	public static final String PLANET_MOON = "planet_moon.png";
	public static final String SCORE_BOX = "level_box.png";
	public static final String PIXEL_FONT = "VT323-Regular.ttf";
	public static final String FIGHTER = "fighter.png";
	public static final String ENEMY = "enemy.png";
	public static final String FRAME_PLAYING = "frame_playing.png";
	public static final String FRAME_PLAYING_LEVEL = "frame_playing_level.png";
	public static final String FRAME_PLAYING_LIVES = "frame_playing_lives-sheet.png";
	public static final String FRAME_PLAYING_POWER = "frame_playing_power.png";

	public static BufferedImage GetSpriteAtlas(String fileName) {
		BufferedImage img = null;
		try {
			img = ImageIO.read(new java.io.File("image/" + fileName));
		} catch (IOException e) {
			System.out.println("Could not find image/" + fileName);
			e.printStackTrace();
			}
			return img;
		}

	public static BufferedImage Scale(BufferedImage img, float factor) {
		int w = (int) (img.getWidth() * factor);
		int h = (int) (img.getHeight() * factor);
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		java.awt.Graphics2D g = out.createGraphics();
		g.drawImage(img, 0, 0, w, h, null);
		g.dispose();
		return out;
	}

	public static BufferedImage[] GetFrames(String fileName, int w, int h, int row, int count) {
		BufferedImage sheet = GetSpriteAtlas(fileName);
		BufferedImage[] frames = new BufferedImage[count];
		for (int i = 0; i < count; i++) {
			frames[i] = sheet.getSubimage(i * w, row * h, w, h);
		}
		return frames;
	}

	public static Font LoadFont(String fileName, float size) {
		try (InputStream is = new java.io.FileInputStream("image/" + fileName)) {
			return Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(size);
		} catch (Exception e) {
			System.out.println("Could not load font: " + fileName);
			return new Font("Arial", Font.BOLD, (int) size);
		}
	}

	public static BufferedImage[] GetScaledFrames(String fileName, int w, int h, int row, int count, float factor) {
		BufferedImage[] frames = GetFrames(fileName, w, h, row, count);
		for (int i = 0; i < frames.length; i++) {
			frames[i] = Scale(frames[i], factor);
		}
		return frames;
	}
}

package FinalGame;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class StartScreen extends JPanel {
	private static final long serialVersionUID = 2002830237432588230L;
	private JFrame frame;
	private BufferedImage playerImg;
	private BufferedImage titleImg;
	private BufferedImage level_box;

	private BufferedImage background;
	private int bgY = 0;

	private Timer animTimer;
	private BufferedImage[] tapFrames;
	private float tapScale = 2.5f;
	private float pulseSpeed = 0.02f;
	private boolean hovering = false;
	private boolean pressing = false;
	private Rectangle tapBounds = new Rectangle(); // the button's hit box
	private Font pixelFont;

	public StartScreen(JFrame frame) {
		this.frame = frame; 
		setPreferredSize(new Dimension(400, HelpMethods.GAME_HEIGHT));
		setBackground(Color.BLACK);
		background = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.BACKGROUND_PLAYING), 10f);
		titleImg = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.GALAXY_ATTACK), 2.5f);
		tapFrames = HelpMethods.GetFrames(HelpMethods.TAP_TO_PLAY, 102, 14, 0, 3);
		level_box = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.SCORE_BOX), 2.5f);
		pixelFont = HelpMethods.LoadFont(HelpMethods.PIXEL_FONT, 24f);
		playerImg = HelpMethods.GetSpriteAtlas(HelpMethods.FIGHTER);

		// Load existing fighter ship image
		try {
			playerImg = ImageIO.read(new File("image/fighter.png"));
		} catch (Exception e) {
			System.out.println("Could not load preview ship image.");
		}
		
		// Switch to SpaceShooter when clicked
		tapFrames = HelpMethods.GetFrames(HelpMethods.TAP_TO_PLAY, 102, 14, 0, 3);
		
		MouseAdapter mouse = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				hovering = tapBounds.contains(e.getPoint());
			}

			@Override
			public void mousePressed(MouseEvent e) {
				pressing = tapBounds.contains(e.getPoint());
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if (pressing && tapBounds.contains(e.getPoint())) {
					startGame();
				}
				pressing = false;
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hovering = false;
				pressing = false;
			}
		};
		addMouseListener(mouse); // clicks
		addMouseMotionListener(mouse); // movement (needed for hover)

		animTimer = new Timer(30, e -> {
			bgY += 2;
			if (bgY >= background.getHeight())
				bgY = 0;

			if (!hovering)
				tapScale += pulseSpeed;

			if (!hovering) { // stop pulsing while hovered so it's easy to click
				tapScale += pulseSpeed;
				if (tapScale >= 2.7f || tapScale <= 2.3f) {
					pulseSpeed = -pulseSpeed;
				}
			}
			repaint();
		});
		animTimer.start();
	}

	private void startGame() {
		if (animTimer != null) {
			animTimer.stop();
		}
	
		LevelSelect mapPanel = new LevelSelect(frame);
		frame.getContentPane().removeAll();
		frame.add(mapPanel);
		frame.revalidate();
		frame.repaint();
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		// drawing galaxy attack and scaling it to fir the screen

				g.drawImage(background, 0, bgY, null);
				g.drawImage(background, 0, bgY - background.getHeight(), null);
				g.drawImage(titleImg, 22, 45, null);

				int boxY = HelpMethods.GAME_HEIGHT - 190; // top of the level box
				g.drawImage(level_box, (400 - level_box.getWidth()) / 2, boxY, null);

				// Center Fighter Preview
				if (playerImg != null) {
					g.drawImage(playerImg, 150, 320, 100, 100, null); // was 230
				}

				// Tap To Play button
				int frame;
				if (pressing) {
					frame = 2;
				} else if (hovering) {
					frame = 1;
				} else {
					frame = 0;
				}

				int w = (int) (102 * tapScale);
				int h = (int) (14 * tapScale);
				int x = (400 - w) / 2;
				int y = HelpMethods.GAME_HEIGHT - 80 - h / 2; // centered 80 px from the bottom

				tapBounds.setBounds(x, y, w, h);
				g.drawImage(tapFrames[frame], x, y, w, h, null);

				// Level Badge
				g.setColor(Color.WHITE);
				g.setFont(pixelFont);
				g.drawString("Lv 1", 185, boxY + 45);

			}
	
}

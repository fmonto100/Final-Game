package FinalGame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class LevelSelect extends JPanel {
	private static final long serialVersionUID = 1L;
	private JFrame frame;
	public static int unlockedLevel = 1;
	public static int coins = 302;
	
	
	//Animation variables
	private Timer animTimer;
	private double planetAngle = 0;
	private double pulsePhase = 0;
	
	// Fixed starfield positions
	private int[] starX = new int[55];
	private int[] starY = new int[55];
	
	// background && planet
		private BufferedImage background;
		private BufferedImage[] planetFrames;

		// top bar
		private BufferedImage frameImg;
		private BufferedImage[] backFrames;
		private Font pixelFont;
		private int tick = 0;
		private boolean backHover = false;
		private boolean backPress = false;
		private Rectangle backBounds = new Rectangle(325, 20, 50, 40);

		// navigation man
		private BufferedImage[] navIdle, navGlitch, navBoot;
		private BufferedImage navHold;
		private boolean navHover = false;
		private boolean navPress = false;
		private int navTick = 0; // counts up while hovering or pressing
		private Rectangle navBounds = new Rectangle(30, 30, 40, 30);

	
	// Coordinates for the 4 zigzag level 
		private Point[] levelNodes = { new Point(245, HelpMethods.GAME_HEIGHT - 140), // Level 1 (660)
				new Point(110, HelpMethods.GAME_HEIGHT - 260), // Level 2 (540)
				new Point(200, HelpMethods.GAME_HEIGHT - 380), // Level 3 (420)
				new Point(270, HelpMethods.GAME_HEIGHT - 500), // Level 4 (300)
				new Point(150, HelpMethods.GAME_HEIGHT - 615) // Level 5 (185)

	};
	
	public LevelSelect(JFrame frame) {
		this.frame = frame;
		setPreferredSize(new Dimension(400, HelpMethods.GAME_HEIGHT));
		setBackground(new Color(14, 5, 28));

		frameImg = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.FRAME), 10f);
		navIdle = HelpMethods.GetFrames(HelpMethods.NAV_DASH, 40, 30, 0, 10);
		navGlitch = HelpMethods.GetFrames(HelpMethods.NAV_DASH, 40, 30, 1, 3);
		navBoot = HelpMethods.GetFrames(HelpMethods.NAV_DASH, 40, 30, 2, 4);
		navHold = HelpMethods.GetFrames(HelpMethods.NAV_DASH, 40, 30, 3, 1)[0];
		backFrames = HelpMethods.GetFrames(HelpMethods.BACKBUTTON, 50, 40, 0, 3);
		pixelFont = HelpMethods.LoadFont(HelpMethods.PIXEL_FONT, 24f);
		background = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.BACKGROUND_PLAYING), 10f);
		planetFrames = HelpMethods.GetFrames(HelpMethods.PLANET_MOON, 120, 64, 0, 20);
		for (int i = 0; i < planetFrames.length; i++) {
			planetFrames[i] = HelpMethods.Scale(planetFrames[i], 5f);
		}

		// Start 30ms animation loop for planet rotation and node glow
		animTimer = new Timer(30, e -> {
			planetAngle += .015;
			pulsePhase += .1;
			tick++;

			if (navHover || navPress)
				navTick++;

			repaint();
		});
		animTimer.start();

		MouseAdapter mouse = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				backHover = backBounds.contains(e.getPoint());

				boolean wasHovering = navHover;
				navHover = navBounds.contains(e.getPoint());
				if (navHover && !wasHovering) {
					navTick = 0; // just entered: restart the animation
				}
			}

			@Override
			public void mousePressed(MouseEvent e) {
				Point click = e.getPoint();

				// checking if nav is interacted with
				if (navBounds.contains(click)) {
					navPress = true;
					navTick = 0;
					return;
				}

				// 1. Back button
				if (backBounds.contains(click)) {
					backPress = true;
					return;
				}

				// 2. Check if user clicked an unlocked level node
				for (int i = 0; i < levelNodes.length; i++) {
					int levelNum = i + 1;
					if (levelNum <= unlockedLevel && click.distance(levelNodes[i]) <= 34) {
						launchLevel(levelNum);
						break;
					}
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if (backPress && backBounds.contains(e.getPoint())) {
					goBackToStart();
				}
				backPress = false;
				if (navPress) {
					navPress = false;
					navTick = 0;
					// TODO: whatever clicking NAV should actually do
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				backHover = false;
				backPress = false;
				navHover = false;
				navPress = false;
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
	}
	
	private void goBackToStart() {
		if (animTimer != null) animTimer.stop();
		StartScreen start = new StartScreen(frame);
		frame.getContentPane().removeAll();
		frame.add(start);
		frame.revalidate();
		frame.repaint();
	}
	
	private void launchLevel (int level) {
		if (animTimer != null) animTimer.stop();
		SpaceShooter gamePanel = new SpaceShooter(level);
		frame.getContentPane().removeAll();
		frame.add(gamePanel);
		frame.revalidate();
		frame.repaint();
		gamePanel.requestFocusInWindow();
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		try {
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint (RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
	// 1. Nebula, Stars, Red Moon & Rotating Planet
		drawSpaceBackground(g2);
		
	// 2. Multi-Layered Glowing Cyan Path
		drawGlowingPath(g2);
		
		
		// 3. Draw Each level Node
		for (int i = 0; i < levelNodes.length; i++) {
			drawNode(g2, levelNodes[i].x, levelNodes[i].y, i + 1);
		}
		
		// 4. Draw Top HUD Bar (Score pill + Back Button)
		drawTopBar(g2);
		} catch (Exception ex) {
			System.out.println("Crash: " + ex);
			ex.printStackTrace();
		}
	}
	
	private void drawSpaceBackground(Graphics2D g2) {
		// Star background (same as the start screen)
				g2.drawImage(background, 0, 0, null);

				// Planet with orbiting moon, drawn at 3x (360 x 192) is position
				int p = (tick / 5) % planetFrames.length;
				g2.drawImage(planetFrames[p], 65, 370, null);

		}
	
	private void drawGlowingPath(Graphics2D g2) {
		for (int i = 0; i < levelNodes.length - 1; i++) {
			int x1 = levelNodes[i].x, y1 = levelNodes[i].y;
			int x2 = levelNodes[i + 1].x, y2 = levelNodes[i + 1].y;
			
			// Outer soft cyan aura
			g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(new Color(0, 220, 255, 55));
			g2.drawLine(x1, y1, x2, y2);
			
			// Mid cyan glow
			g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(new Color(40, 245, 255, 140));
			g2.drawLine(x1, y1, x2, y2);
			
			// Bright white-cyan core
			g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(new Color(220, 255, 255));
			g2.drawLine(x1, y1, x2, y2);
		}
	}
	
	private void drawNode(Graphics2D g2, int cx, int cy, int level) {
		boolean isUnlocked = level <= unlockedLevel;
		boolean isCurrent = (level == unlockedLevel);
		boolean isBoss = (level == 4);
		
		// Pulsing gold halo on the active/current
		if (isCurrent) {
			float pulse = (float) (Math.sin(pulsePhase) * 4.0);
			int haloR = (int) (34 + pulse);
			g2.setColor(new Color(255, 210, 40, 65));
			g2.fillOval(cx - haloR, cy - haloR, haloR * 2, haloR * 2);
			
			g2.setColor(new Color(255, 220, 60, 220));
			g2.setStroke(new BasicStroke(2.5f));
			g2.drawOval(cx - haloR, cy - haloR, haloR * 2, haloR * 2);
		}
		
		// Theme colors per node type
		Color coreColor = isUnlocked ? new Color(35, 165, 45) 
						: (isBoss ? new Color(120, 35, 165) : new Color(20, 95, 195));
		Color glowColor = isUnlocked ? new Color(110, 255, 110) 
						: (isBoss ? new Color(215, 120, 255) : new Color(70, 210, 255));
		
		// Soft outer glow behind the circle
		g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 75));
		g2.fillOval(cx - 28, cy - 28, 56, 56);
		
		// Inner filled circle
		g2.setColor(coreColor);
		g2.fillOval(cx - 21, cy - 21, 42, 42);
		
		// Segment 4-arc sci-fi tech border
		g2.setColor(glowColor);
		g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (int a = 0; a < 4; a++) {
			g2.drawArc(cx - 23, cy - 23, 46, 46, a * 90 + 12, 66);
		}
		
		// Center icon or number
		g2.setColor(Color.WHITE);
		if (isUnlocked) {
			g2.setFont(new Font("Arial", Font.BOLD, 20));
			String num = String.valueOf(level);
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(num, cx - fm.stringWidth(num) / 2, cy + 7);
		} else if (isBoss) {
			// Boss skull + lock icon for Level 4
			g2.fillOval(cx - 8, cy - 14, 16, 12);
			g2.fillRect(cx -5, cy - 4, 10, 5);
			g2.setColor(coreColor);
			g2.fillOval(cx - 5, cy - 10, 3, 3);
			g2.fillOval(cx + 2, cy - 10, 3, 3);
			g2.setColor(Color.WHITE);
			g2.fillRoundRect(cx - 7, cy + 2, 14, 11, 3, 3);
		} else {
			// Padlock icon for locked Levels
			g2.fillRoundRect(cx - 8, cy - 2, 16, 13, 4, 4);
			g2.setStroke(new BasicStroke(2.5f));
			g2.drawArc(cx - 5, cy - 10, 10, 12, 0, 180);
		}
	}
	
	private void drawTopBar(Graphics2D g2) {
		g2.drawImage(frameImg, 0, 0, null);

		// Left box: nav screen
		BufferedImage nav;
		int f = navTick / 4; // 4 ticks per frame
		if (navPress) {
			nav = navGlitch[Math.min(f, navGlitch.length - 1)]; // play glitch
		} else if (navHover) {
			if (f < navBoot.length) {
				nav = navBoot[f]; // play the NAV boot-up
			} else {
				nav = navHold; // then stay on
			}
		} else {
			nav = navIdle[(tick / 6) % navIdle.length]; // idle smiley loop
		}
		g2.drawImage(nav, 30, 30, null);

		// Center slot: coins
		g2.setFont(pixelFont);
		g2.setColor(Color.WHITE);
		String c = String.valueOf(coins);
		int cx = 160 + (90 - g2.getFontMetrics().stringWidth(c)) / 2;
		g2.drawString(c, cx, 43);

		// Right box: back button
		int b;
		if (backPress) {
			b = 2;
		} else if (backHover) {
			b = 1;
		} else {
			b = 0;
		}
		g2.drawImage(backFrames[b], backBounds.x, backBounds.y, backBounds.width, backBounds.height, null);

	}	
}

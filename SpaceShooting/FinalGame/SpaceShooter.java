package FinalGame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SpaceShooter extends JPanel implements ActionListener, KeyListener {
	private static final long serialVersionUID = 1L;
	private int playerX = 180;
	private ArrayList<double[]> lasers = new ArrayList<>();
	private ArrayList<Point> enemies = new ArrayList<>();
	private ArrayList<Point> enemyLasers = new ArrayList<>();
	private ArrayList<Integer> enemyHP = new ArrayList<>();
	private ArrayList<Point> powerUps = new ArrayList<>();
	private boolean isShooting = false;
	private int shootCooldown;
	private Timer timer;
	private int enemySpeed = 2;
	private int enemyShootCooldown = 0;
	private int advanceTimer = 0; //Counts down when a level is cleared
	private Image playerImg;
	
	private Image enemyImg;
	private int enemyTop = 100; // y of the top of every formation


	private JFrame frame;
	private BufferedImage background;
	private int bgY = 0;
	
	private int shipY = HelpMethods.GAME_HEIGHT - 145; // ship sits just above the bottom bar

	private BufferedImage hudFrame;
	private BufferedImage[] hudLevel, hudLives, hudPower;
	private BufferedImage hudTop, hudBottom;
	private Font pixelFont;

	private int level = 1;
	private int powerLevel = 1;
	private int lives = 3;
	private int wave = 1;
	private int score = 0;

	private boolean leftHeld = false;
	private boolean rightHeld = false;
	private int shipSpeed = 5;

	
	public SpaceShooter() {
		this(null, 1);
	}
		
		public SpaceShooter(int level) {
			this(null, level);
		}
		
		public SpaceShooter(JFrame frame, int level) {
			this.frame = frame;
			this.level = level;
			this.enemySpeed = 1 + level;	
			
			setPreferredSize(new Dimension(400, 600));
			setBackground(Color. BLACK);
			setFocusable(true);
			addKeyListener(this);
			loadImage();
			background = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.BACKGROUND_PLAYING), 10f);
			hudFrame = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.FRAME_PLAYING), 10f);
			hudFrame = HelpMethods.Scale(HelpMethods.GetSpriteAtlas(HelpMethods.FRAME_PLAYING), 10f);
			hudTop = hudFrame.getSubimage(0, 0, 400, 50); // ← add: top bar only
			hudBottom = hudFrame.getSubimage(0, 520, 400, 80); // ← add: bottom bar only
			hudLevel = HelpMethods.GetScaledFrames(HelpMethods.FRAME_PLAYING_LEVEL, 40, 60, 0, 5, 10f);
			hudLives = HelpMethods.GetScaledFrames(HelpMethods.FRAME_PLAYING_LIVES, 40, 60, 0, 4, 10f);
			hudPower = HelpMethods.GetScaledFrames(HelpMethods.FRAME_PLAYING_POWER, 40, 60, 0, 5, 10f);
			pixelFont = HelpMethods.LoadFont(HelpMethods.PIXEL_FONT, 24f);

			spawnWave(); // Spawn your pyramid and initializes enemyHP
		
			//Run game loop at 60
			timer = new Timer(16, this);
			timer.start();
		}
		
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(background, 0, bgY, null);
		g.drawImage(background, 0, bgY - background.getHeight(), null);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		// Draw player Ship
		if (playerImg != null) {
			g.drawImage(playerImg, playerX - 25, shipY, 50,50, this);
		} else {
			g.setColor(Color.CYAN);
			int[] xPoints = {playerX, playerX - 15, playerX + 15};
			int[] yPoints = {520, 550, 550};
			g.fillPolygon(xPoints, yPoints, 3);
			}
		
		// Draw Falling Golden Power-up Token
		for (int i = 0; i < powerUps.size(); i++) {
			if (i >= powerUps.size()) break;
			Point p = powerUps.get(i);
			if (p != null) {
				drawPowerToken(g2, p.x, p.y);
			}
		}
		
		
		// Draw Glowing Blue Lasers
		for (int i = 0; i < lasers.size(); i++) {
			if (i >= lasers.size()) break;
			double[] b = lasers.get(i);
			if (b == null) continue;
			int bx = (int) b[0];
			int by = (int) b[1];
			
			// Outer blue glow
			g.setColor(new Color(0, 140, 255, 160));
			g.fillOval(bx - 5, by, 10, 22);
			
			// Bright cyan/white core
			g.setColor(new Color(180, 245, 255));
			g.fillOval(bx - 2, by + 3, 4, 15);
			
		}
		
		// Draw Enemies
		long time = System.currentTimeMillis();
		for (int i = 0; i < enemies.size(); i++) {
			if (i >= enemies.size()) break;
			Point enemy = enemies.get(i); 
			
			double wavePhase = (time / 180.0) + (enemy.x * 0.05) + i;
			int hoverOffset = (int) (Math.sin(wavePhase) * 4);
			int drawY = enemy.y + hoverOffset;
			double tiltAngle = Math.cos(wavePhase) * 0.08;
			
			int flameLen = 6 + (int) (Math.random() * 7);
			int centerX = enemy.x + 20;
			int bottomY = drawY + 36;
			
			g.setColor(new Color(0, 180, 255, 190));
			g.fillPolygon(
				new int[] {centerX - 6, centerX + 6, centerX},
				new int[] {bottomY, bottomY, bottomY + flameLen},
				3
			);
			g.setColor(Color.WHITE);
			g.fillPolygon(
				new int[] {centerX - 2, centerX + 2, centerX},
				new int[] {bottomY, bottomY, bottomY + (flameLen / 2)},
				3
			);
			
			Graphics2D g2d = (Graphics2D) g.create();
			g2d.rotate(tiltAngle, enemy.x + 20, drawY + 20);
			if (enemyImg != null) {
				g2d.drawImage(enemyImg, enemy.x, drawY, 40, 40, this);
			} else {
				g2d.setColor(Color.GREEN);
				g2d.fillRect(enemy.x, enemy.y, 30, 30);
			}
			g2d.dispose();
		}
		
		// Draw Enemy Rocket
		for (int i = 0; i < enemyLasers.size(); i++) {
			if (i >= enemyLasers.size()) break;
			Point el = enemyLasers.get(i);
			if ( el != null) {
				drawEnemyRocket(g2, el.x, el.y);
			}
		}
		g.setColor(Color.MAGENTA);
		for (Point el : enemyLasers) {
			g.fillRect(el.x - 3, el.y, 6, 14);
		}
		
		if (advanceTimer > 0) {
			g.setColor(new Color(0, 0, 0, 160));
			g.fillRect(0, 240, 400, 90);
			
			g.setColor(Color.YELLOW);
			Font titleFont = new Font("Arial", Font.BOLD, 24);
			g.setFont(titleFont);
			String msg1 = "LEVEL " + level + " COMPLETE!";
			FontMetrics fm1 = g.getFontMetrics(titleFont);
			g.drawString(msg1, (400 - fm1.stringWidth(msg1)) / 2, 278);
			
			g.setColor(Color.CYAN);
			Font subFont = new Font("Arial", Font.BOLD, 18);
			g.setFont(subFont);
			String msg2 = "ADVANCING TO NEXT LEVEL!" + "......";
			FontMetrics fm2 = g.getFontMetrics(subFont);
			g.drawString(msg2, (400 - fm2.stringWidth(msg2)) / 2, 310);
		}
		
		int shift = HelpMethods.GAME_HEIGHT - 600;

		g.drawImage(hudTop, 0, 0, null);
		g.drawImage(hudBottom, 0, HelpMethods.GAME_HEIGHT - 80, null);
		g.drawImage(hudLevel[Math.min(level, 5) - 1], 0, 0, null);
		g.drawImage(hudLives[3 - Math.max(0, Math.min(lives, 3))], 0, 0, null);
		g.drawImage(hudPower[powerLevel - 1], 0, shift, null);

		g.setFont(pixelFont);
		g.setColor(Color.WHITE);

		// Score in the bottom center slot
		String s = String.valueOf(score);
		int sx = 120 + (160 - g.getFontMetrics().stringWidth(s)) / 2;
		g.drawString(s, sx, 574 + shift);

		// Level in the top center slot
		String lv = "LEVEL " + level;
		int lvX = 120 + (160 - g.getFontMetrics().stringWidth(lv)) / 2;
		g.drawString(lv, lvX, 28);

		// Power in the bottom left box
		String pw = "P" + powerLevel;
		int pwX = 30 + (40 - g.getFontMetrics().stringWidth(pw)) / 2;
		g.drawString(pw, pwX, 563 + shift);

	}
	
	public void spawnWave() {
		enemies.clear();
		enemyHP.clear();
		int shape = wave % 4;
		
		
		if (shape == 1) {
			// SHAPE 1: Centered Inverted Pyramid 
			int rows = 5;
			int spacingX = 55;
			int spacingY = 42;
			
			for (int row = 0; row < rows; row++) {
				int enemiesInRow = rows - row;
				int rowWidth =(enemiesInRow - 1) * spacingX + 30;
				int startX = (400 - rowWidth) / 2;
				for (int col = 0; col < enemiesInRow; col++) {
					enemies.add(new Point(startX + col * spacingX, enemyTop + row * spacingY));
					enemyHP.add(level);
				}
			}
		} else if (shape == 2) {
			// SHAPE 2 : Diamond Formation
			int[] rowCounts = {1, 3, 5, 3, 1};
			int spacingX = 55;
			int spacingY = 42;
			for (int row = 0; row < rowCounts.length; row++) {
				int count = rowCounts[row];
				int rowWidth =(count - 1) * spacingX + 30;
				int startX = (400 - rowWidth) / 2;
				for (int col = 0; col < count; col++) {
					enemies.add(new Point(startX + col * spacingX, 45 + row * spacingY));
					enemyHP.add(level);
				}
			}
			
		} else if (shape == 3) {
			// SHAPE 3 : Circle / Ring Formation
			int centerX = 185;
			int centerY = 160;
			int radius = 105;
			int totalAliens = 12;
			for (int row = 0; row < totalAliens; row++) {
				double angle = 2 * Math.PI * row / totalAliens;
				int x = (int) (centerX + Math.cos(angle) * radius);
				int y = (int) (centerY + Math.sin(angle) * radius);
				enemies.add(new Point(x, y));
				enemyHP.add(level);
			}
		} else {
			// SHAPE 4 : "X" Cross Formation
			int[] offsets = {-110, -55, 0, 55, 110};
			int centerX = 185;
			int centerY = 155;
			for (int off : offsets) {
				enemies.add(new Point(centerX + off, centerY + off));
				enemyHP.add(level);
				if (off != 0) {
					enemies.add(new Point(centerX + off, centerY - off));
					enemyHP.add(level);
				}
			}	
		}
	}
			
	@Override
	public void actionPerformed(ActionEvent e) {
		try {
			// scrolling the background
			bgY += 1;
			if (bgY >= background.getHeight()) { // 2400
					bgY = 0;
			}

			// 1. If the "Level Complete" banner is showing, count down and switch levels
			if (advanceTimer > 0) {
				advanceTimer--;
				if (advanceTimer == 0) {
					completeLevel();
				}
				repaint();
				return;
			}
	
			// 2. Move player ship left/right
			if (leftHeld && playerX > 20) {
					playerX -= shipSpeed;
			}
			if (rightHeld && playerX < 380) {
				playerX += shipSpeed;
			}

			if (shootCooldown > 0) {
				shootCooldown--;
			}
			if (isShooting && shootCooldown <= 0) {
				SoundEffects.playLaser();
				if (powerLevel == 1) {
					// POWER 1: Fast single twin-core stream
					lasers.add(new double[] {playerX, 515, 0, -12, 1});
				} else if (powerLevel == 2) {
					// POWER 2: Parallel double stream
					lasers.add(new double[] {playerX - 10, 518, 0, -12, 2});
					lasers.add(new double[] {playerX + 10, 518, 0, -12, 2});
				} else if (powerLevel == 3) {
					// POWER 3: 3-way spread shot
					lasers.add(new double[] {playerX - 12, 520, -1.2, -12, 3});
					lasers.add(new double[] {playerX, 512, 0, -13, 3});
					lasers.add(new double[] {playerX + 12, 520, 1.2, -12, 3});
				} else if (powerLevel == 4) {
					// POWER 4: 4-way spread shot
					lasers.add(new double[] {playerX - 18, 520,-1.5, -12}); // Far left angled
					lasers.add(new double[] {playerX - 7, 515, -0.4, -12}); // Inner left
					lasers.add(new double[] {playerX + 7, 515, 0.4, -12}); // Inner right
					lasers.add(new double[] {playerX + 18, 520, 1.5, -12}); // Far right angled
				} else {
					// POWER 5: (MAX)
					lasers.add(new double[] {playerX - 18, 522, -2.0, -12, 4});
					lasers.add(new double[] {playerX - 8, 516, -0.7, -13, 4});
					lasers.add(new double[] {playerX, 512, 0, -14, 4});
					lasers.add(new double[] {playerX + 8, 516, 0.7, -13, 4});
					lasers.add(new double[] {playerX + 18, 522, 2.0, -12, 4});
				}
				shootCooldown = 3; //Lower = faster stream ( try 3 to 5)
			}
		
			// 3. Move player lasers & safely remove off-screen lasers (reverse loop)
			int laserCount;
			for (laserCount = lasers.size() - 1; laserCount >= 0; laserCount--) {
				double[] b = lasers.get(laserCount);
				b[0] += b[2];
				b[1] += b[3];
				if (b[1] < 0 || b[0] < 0 || b[0] > 400) {
					lasers.remove(laserCount);
				}
			}
		
			// 4. Enemies fire downward faster on higher level
			enemyShootCooldown++;
			int fireInterval = Math.max(20, 75 - (level * 15));
			if (!enemies.isEmpty() && enemyShootCooldown >=  fireInterval) {
				enemyShootCooldown = 0;
				Point shooter = enemies.get((int) (Math.random() * enemies.size()));
				enemyLasers.add(new Point(shooter.x + 15, shooter.y + 30));
			}
			// 5. Move enemy lasers downward & check if they hit your ship
			int bulletSpeed = 4 + level;
			Rectangle playerRect = new Rectangle(playerX - 15, 520, 30, 30);
		
			for (int i = enemyLasers.size() - 1; i >= 0; i--) {
				Point el = enemyLasers.get(i);
				el.y += bulletSpeed;
			
				if (el.y > 600) {
					enemyLasers.remove(i);
				} else if (playerRect.intersects(new Rectangle(el.x - 4, el.y, 8, 20))) {
					SoundEffects.playRocketHit();
					// Player got hit! Reset the current level 
					enemyLasers.remove(i);
					lives--;
					if (lives <= 0) {
						SoundEffects.playGameOver();
						triggerGameOver();
						return;
					}
				} 
			}
			// Move falling Power-Up tokens & check player collection
			for (int i = powerUps.size() - 1; i >= 0; i--) {
				Point p = powerUps.get(i);
				p.y += 3; // Falls gently downward
				
				if (p.y > 600) {
					powerUps.remove(i);
				} else if (playerRect.intersects(new Rectangle(p.x - 14, p.y - 14, 28, 28))) {
					SoundEffects.playPowerUp();
					powerUps.remove(i);
					if (powerLevel < 5) {
						powerLevel++; // Increases POWER: 1 -> 2 -> 3 -> 4
					}
				}
				
			}
		
			// 6. Check for collisions between lasers and enemies
			int del;
			for (del = lasers.size() - 1; del >= 0; del--) {
				double[] l = lasers.get(del);
				Rectangle laserRect = new Rectangle ((int) l[0] - 2, (int) l[1], 4, 15);
			
				int col;
				for (col = enemies.size() - 1; col >= 0; col--) {
					Point enemy = enemies.get(col);
					Rectangle enemyRect = new Rectangle(enemy.x, enemy.y, 30, 30);
				
					if (laserRect.intersects(enemyRect) ) {
						lasers.remove(del);
						if (col < enemyHP.size()) {
							int hp = enemyHP.get(col) - 1;
							if (hp <= 0) {
								SoundEffects.playExplosion();
								if (Math.random() < 0.25) {
									powerUps.add(new Point(enemy.x + 15, enemy.y + 15));
								}
								enemies.remove(col);
								enemyHP.remove(col);
							} else {
								enemyHP.set(col, hp);
							}
						} else {
							enemies.remove(col);
						}
						break;
					}
				}
			}
			// 7. Advance to next wave or complete the level
			int totalWaves = 3 + level;  //Lv1: 3 waves, Lv2: 4 waves, Lv3: 5 waves, Lv4: 6 waves
			if (enemies.isEmpty()) {
				if (wave < totalWaves) {
					wave++;
					lasers.clear();
					enemyLasers.clear();
					spawnWave();
				} else {
					lasers.clear();
					enemyLasers.clear();
					advanceTimer = 90; // Show message for ~1.5 seconds
				}
			}
		
			repaint();
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
		
	private void completeLevel() {
		SoundEffects.playLevelComplete();
		if (timer != null) {
			timer.stop();
		}
		if (LevelSelect.unlockedLevel <= level) {
			LevelSelect.unlockedLevel = level + 1;
		}
		LevelSelect.coins += 100;
		
		JFrame topFrame = (this.frame != null) ? this.frame : (JFrame) SwingUtilities.getWindowAncestor(this);
		
		if (topFrame != null) {
			SpaceShooter nextLevel = new SpaceShooter(topFrame, level + 1);
			topFrame.getContentPane().removeAll();
			topFrame.add(nextLevel);
			topFrame.revalidate();
			topFrame.repaint();
			nextLevel.requestFocusInWindow();
		}
		
	}
	
	public void loadImage() {
		playerImg = HelpMethods.GetSpriteAtlas(HelpMethods.FIGHTER);
		enemyImg = HelpMethods.GetSpriteAtlas(HelpMethods.ENEMY);
	}
	@Override
	public void addNotify() {
		super.addNotify();
		requestFocusInWindow();
	}


	@Override
	public void keyPressed(KeyEvent e) {
			if (e.getKeyCode() == KeyEvent.VK_LEFT)
				leftHeld = true;
			if (e.getKeyCode() == KeyEvent.VK_RIGHT)
				rightHeld = true;
			if (e.getKeyCode() == KeyEvent.VK_SPACE)
				isShooting = true;
		}

	@Override 
	public void keyReleased(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_LEFT)
			leftHeld = false;
		if (e.getKeyCode() == KeyEvent.VK_RIGHT)
			rightHeld = false;
		if (e.getKeyCode() == KeyEvent.VK_SPACE)
			isShooting = false;

		}
	
	@Override public void keyTyped(KeyEvent e) {}
	
	public static void main(String[] args) {
		JFrame frame = new JFrame("Alien Shooter");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(new StartScreen(frame));
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		SoundEffects.startBackgroundSound();
	}
	
	private void triggerGameOver() {
		if (timer != null) {
			timer.stop();
		}
		SoundEffects.stopBackgroundSound();
		
		JFrame topFrame = (this.frame != null) ? this.frame : (JFrame) SwingUtilities.getWindowAncestor(this);
		
		if (topFrame != null) {
			GameOverScreen gameOver = new GameOverScreen(topFrame, level);
			topFrame.getContentPane().removeAll();
			topFrame.add(gameOver);
			topFrame.revalidate();
			topFrame.repaint();
		}
	}
	
	private void drawEnemyRocket(Graphics2D g2, int x, int y) {
		// 1. Flickering exhaust flame at the top
		int flameHeight = 6 + (int) (Math.random() * 6);
		g2.setColor(new Color(255, 110, 0));
		int[] outerFlameX = {x - 4, x, x + 4};
		int[] outerFlameY = {y, y - flameHeight, y};
		g2.fillPolygon(outerFlameX, outerFlameY, 3);
		
		g2.setColor(Color.YELLOW);
		int[] innerFlameX = {x - 2, x, x + 2};
		int[] innerFlameY = {y, y - (flameHeight - 2), y};
		g2.fillPolygon(innerFlameX, innerFlameY, 3);
		
		// 2. Red side stabilizer fins
		g2.setColor(new Color(210, 35, 35));
		int[] leftFinX = {x - 4, x - 8, x - 4};
		int[] leftFinY = {y + 2, y + 8, y + 9};
		g2.fillPolygon(leftFinX, leftFinY, 3);
		
		int[] rightFinX = {x + 4, x + 8, x + 4};
		int[] rightFinY = {y + 2, y + 8, y + 9};
		g2.fillPolygon(rightFinX, rightFinY, 3);
		
		// 3. Silver/whiter rocket body
		g2.setColor(new Color(230, 235, 245));
		g2.fillRect(x - 4, y, 8, 13);
		
		// Dark stripe detail
		g2.setColor(new Color(70, 80, 95));
		g2.fillRect(x - 4, y + 4, 8, 3);
		
		// 4. Pointed red warhead nose cone at the bottom
		g2.setColor(new Color(235, 45, 45));
		int[] noseX = {x - 4, x + 4, x};
		int[] noseY = {y + 13, y + 13, y + 21};
		g2.fillPolygon(noseX, noseY, 3);
	}
	
	private void drawPowerToken(Graphics2D g2, int cx, int cy) {
		// Golden starburst aura
		g2.setColor(new Color(255, 210, 30, 140));
		g2.fillOval(cx - 16, cy - 16, 32, 32);
		
		// 8-point bright gold star burst
		g2.setColor(new Color(255, 230, 60));
		int[] starX = new int[16];
		int[] starY = new int[16];
		for (int i = 0; i < 16; i++) {
			double r = (i % 2 == 0) ? 16 : 9;
			double ang = i * Math.PI / 8.0;
			starX[i] = (int) (cx + Math.cos(ang) * r);
			starY[i] = (int) (cy + Math.sin(ang) * r);
		}
		g2.fillPolygon(starX, starY, 16);
		
		
		// Blue hexagon/shield badge center
		g2.setColor(new Color(20, 110, 220));
		g2.fillOval(cx - 8, cy - 8, 16, 16);
		g2.setColor(new Color(120, 230, 255));
		g2.setStroke(new BasicStroke(2f));
		g2.drawOval(cx - 8, cy - 8, 16, 16);
		
		// White upward chevron arrows inside badge
		g2.setColor(Color.WHITE);
		g2.drawLine(cx - 4, cy + 1, cx, cy - 3);
		g2.drawLine(cx, cy - 3, cx + 4, cy + 1);
		g2.drawLine(cx - 4, cy + 5, cx, cy + 1);
		g2.drawLine(cx, cy + 1, cx + 4, cy + 5);
	}
}

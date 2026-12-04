package FinalGame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GameOverScreen extends JPanel {
	private JFrame frame;
	private int failedLevel;
	private double textScale = 2.5;
	private Timer zoomTimer;
	
	// Button hitboxes
	private Rectangle retryBtn = new Rectangle(115, 295, 170, 44);
	private Rectangle homeBtn = new Rectangle(125, 355, 150, 38);
	
	// Background stars
	private int[]  starX = new int[60];
	private int[] starY = new int[60];
	
	public GameOverScreen(JFrame frame, int failedLevel) {
		this.frame = frame;
		this.failedLevel = failedLevel;
		
		setPreferredSize(new Dimension(400, 600));
		setBackground(new Color(18, 6, 36));
		
		
		zoomTimer = new Timer(16, e -> {
			if (textScale > 1.0) {
				textScale -= 0.08;
				if (textScale <= 1.0) {
					textScale = 1.0;
					zoomTimer.stop();
				}
				repaint();
			}
		});
		zoomTimer.start();
		
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				Point click = e.getPoint();
				
				if (retryBtn.contains(click)) {
					retryLevel();
				} else if (homeBtn.contains(click)) {
					goHome();
				}
			}
		});
	}
	
	private void retryLevel() {
		SpaceShooter retryGame = new SpaceShooter(frame, failedLevel);
		frame.getContentPane().removeAll();
		frame.add(retryGame);
		frame.revalidate();
		frame.repaint();
		retryGame.requestFocusInWindow();
	}
	
	private void goHome() {
		LevelSelect mapPanel = new LevelSelect(frame);
		frame.getContentPane().removeAll();
		frame.add(mapPanel);
		frame.revalidate();
		frame.repaint();
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		// 1. Dark Red-Purple Nebula Background
		GradientPaint bg = new GradientPaint(50, 80, new Color(95, 15, 45), 350, 550, new Color(15, 5, 25));
		g2.setPaint(bg);
		g2.fillRect(0, 0, 400, HelpMethods.GAME_HEIGHT);
		
		g2.setColor(new Color(255, 255, 255, 160));
		for (int i = 0; i < starX.length; i++) {
			g2.fillOval(starX[i], starY[i], 2, 2);
		}
		
		// 2. "GAME OVER" Banner
		g2.setColor(new Color(255, 75, 75));
		g2.setFont(new Font("Arial", Font.BOLD, 34));
		drawCenteredText(g2, "GAME OVER", 185);
		
		// 3. Level Reached Subtitle
		g2.setColor(Color.LIGHT_GRAY);
		g2.setFont(new Font("Arial", Font.BOLD, 16));
		drawCenteredText(g2, "Defeated on Level " + failedLevel, 255);
		
		// 4. "RETRY" Button
		drawSciFiButton(g2, retryBtn, "RETRY", 20);
		
		// 5. "HOME" Button
		drawSciFiButton(g2, homeBtn, "HOME", 16);
		
		// 6. Draw "GAME OVER" with zoom-out animation
		Graphics2D g2d = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		int centerX = getWidth() / 2;
		int titleY = 180;
		
		g2d.translate(centerX, titleY);
		g2d.scale(textScale, textScale);
		
		g2d.setFont(new Font("Arial", Font.BOLD, 36));
		g2d.setColor(Color.WHITE);
		
		FontMetrics fm = g2d.getFontMetrics();
		String title = "GAME OVER";
		int textWidth = fm.stringWidth(title);
		g2d.drawString(title, -textWidth / 2, 0);
		
		g2d.dispose();
		
	}
	
	private void drawSciFiButton(Graphics2D g2, Rectangle rect, String label, int fontSize) {
		GradientPaint btnGrad = new GradientPaint(rect.x, rect.y, new Color(220, 50, 70),
												  rect.x, rect.y + rect.height, new Color(130, 20, 40));
		g2.setPaint(btnGrad);
		g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 14, 14);
		
		g2.setColor(new Color(255, 140, 150));
		g2.setStroke(new BasicStroke(2.5f));
		g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 14, 14);
		
		g2.setColor(Color.WHITE);
		Font f = new Font("Arial", Font.BOLD, fontSize);
		g2.setFont(f);
		FontMetrics fm = g2.getFontMetrics(f);
		int tx = rect.x + (rect.width - fm.stringWidth(label)) / 2;
		int ty = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();
		g2.drawString(label, tx, ty);
	}
	
	private void drawCenteredText(Graphics2D g2, String text, int y) {
		FontMetrics fm = g2.getFontMetrics();
		int x = (400 - fm.stringWidth(text)) / 2;
		g2.drawString(text, x, y);
	}

}

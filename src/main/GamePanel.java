package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import scene.Scene;


// GamePanel class is responsible for everything that happens on the screen.
public class GamePanel extends JPanel implements Runnable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	// Things
	public Scene owner;
	
	// GAME SETTINGS
	public final int originalTileSize = 16;
	public final int scale = 3;
	public final int tileSize = originalTileSize * scale;
	
	public final int maxScreenCol = 16;
	public final int maxScreenRow = 12;
	public final int screenWidth = tileSize * maxScreenCol;
	public final int screenHeight = tileSize * maxScreenRow;
	
	public final float gravity = 0.3f;
	public final float terminalVelocity = 15.0f;
	
	// CLOCK SETTINGS
	private boolean run = false;
	public final int targetFPS = 60;
	final long optimalTime = 1000000000 / targetFPS; // 1000000000 is 1 seccond in nano-secconds, optimalTime is the optimal duration of a frame in nano-secconds
	long lastLoopTime = System.nanoTime();
	public int tick = 0;
	
	// SENSORS
	public KeyHandler keyHandler = new KeyHandler();
	public MouseHandler mouseHandler = new MouseHandler(); 
	
	
	// Constructor
	public GamePanel() {
		
		this.owner = null;
		this.setPreferredSize(new Dimension(screenWidth, screenHeight)); 
		this.setBackground(Color.decode("#dce7fc"));
		this.setDoubleBuffered(true); 
		this.setFocusable(true);
		this.addKeyListener(keyHandler);
		this.addMouseMotionListener(mouseHandler);
		this.addMouseListener(mouseHandler);
		this.addMouseWheelListener(mouseHandler);
		
		System.out.println("sceen size "+maxScreenCol*originalTileSize+" "+maxScreenRow*originalTileSize);
	}
	
	// Change level
	public void changeOwner(Scene newScene) {owner = newScene;}
		
	// Loop controls
	public void startGameThread() {run = true; run();}
	public void stopGameThread() {run = false;}
	
	// Game loop
	public void run() {
		
		while (run) { 
			
			long now = System.nanoTime();
			long updateLength = now - lastLoopTime;
			lastLoopTime = now;
			double delta = updateLength / ((double) optimalTime);
			
			if (owner != null) {
				// Update
				update(delta);
				// Draw
				draw();
			}
			
			// CLOCK: Sleep to maintain 60FPS
			try {
				long sleepTime = (lastLoopTime - System.nanoTime() + optimalTime) / 1000000;
				if (sleepTime > 0) {
					Thread.sleep(sleepTime);
				}
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			
			tick++;
		}
	}
	
	// Update method
	public void update(double delta) {
		// Update owner's objects 
		owner.update(delta);
	}
	
	// Draw method
	public void draw() {
		repaint();
		// Yes i am entirely aware of how retarded this code is but in my defence, java is more retarded.
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D)g;
		
		// Draw objects 
		owner.draw(g2);
		
		g2.dispose();
	}
}

	






































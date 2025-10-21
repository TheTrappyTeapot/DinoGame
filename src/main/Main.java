package main;

import javax.swing.JFrame;

public class Main {
	
	public static JFrame window;
	
	public static void main(String[] args) {
		
		System.out.println("Program activated");
		
		// Window configuration 
		window = new JFrame();
		
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setResizable(true);
		window.setTitle("Platformer");
		
		GamePanel gamePanel = new GamePanel();
		SceneManager sceneManager = new SceneManager(gamePanel);

		window.add(gamePanel);
		
		window.pack(); // Sets window to the preferred size 
		window.setLocationRelativeTo(null); // Sets window in centre of screen
		window.setVisible(true); // Makes the window visible
		
		gamePanel.startGameThread(); 
	}
} 

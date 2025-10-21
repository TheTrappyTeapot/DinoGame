package scene;

import java.awt.Graphics2D;

import component.Sprite;
import main.GamePanel;
import main.SceneManager;

public class MainMenu extends Scene {
	
	private Sprite background;
	
	public MainMenu(SceneManager sceneManager) {
		super(sceneManager);
		
		// BACKGROUND
		background = new Sprite(gp, "/main_menu_background.png");
	}
	
	public void update(double delta) {
		
		if (gp.keyHandler.SpacebarPressed) {
			
			sceneManager.swap("lvl1");
		}
		
		if (gp.keyHandler.Epressed) {
			
			System.out.println("hmm");
			sceneManager.swap("LevelEditor");
		}
	}
	
	public void draw(Graphics2D g2) {
		
		background.draw(g2);
	}
}

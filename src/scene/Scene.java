package scene;

import java.awt.Graphics2D;

import main.GamePanel;
import main.SceneManager;

public class Scene {
	
	SceneManager sceneManager;
	public GamePanel gp;
	
	public Scene(SceneManager sceneManager) {
		
		this.sceneManager = sceneManager;
		gp = sceneManager.gp;
		gp.changeOwner(this);
	}
	
	public void update(double delta) {}
	public void draw(Graphics2D g2) {}
}

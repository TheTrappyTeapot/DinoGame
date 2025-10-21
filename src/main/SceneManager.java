package main;

import scene.MainMenu;
import scene.Scene;
import scene.Level;
import scene.LevelEditor;

public class SceneManager {
	
	public GamePanel gp;
	public Scene currentScene;
	
	public SceneManager(GamePanel gp) {
		this.gp = gp;
		this.currentScene = new MainMenu(this);
	}
	
	public void swap(String sceneName) {
		if (sceneName == "MainMenu") {
			currentScene = new MainMenu(this);
		} else if (sceneName.startsWith("lvl")) {
			currentScene = new Level(this, sceneName);
		}
		if (sceneName == "LevelEditor") {
			currentScene = new LevelEditor(this, "lvl1");
		}
	}
}
